package com.jrs.zaragozabusnav.data

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import com.jrs.zaragozabusnav.data.local.AgencyEntity
import com.jrs.zaragozabusnav.data.local.AppDatabase
import com.jrs.zaragozabusnav.data.local.RouteEntity
import com.jrs.zaragozabusnav.data.local.ShapeEntity
import com.jrs.zaragozabusnav.data.local.StopEntity
import com.jrs.zaragozabusnav.data.local.StopTimeEntity
import com.jrs.zaragozabusnav.data.local.TripEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStream
import java.util.zip.ZipFile

class GTFSImporter(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val busDao = db.busDao()
    private val syncManager = SyncManager(context)

    // Optimizador y Filtro de Autobuses: Guardamos qué routeIds son de autobús
    private val validRouteIds = mutableSetOf<String>()
    private val keptTripIds = mutableSetOf<String>()
    private val keptShapeIds = mutableSetOf<String>()
    private val tripKeysProcessed = mutableSetOf<String>() // Clave: routeId_directionId

    companion object {
        private val importMutex = Mutex()
        private val client = OkHttpClient()
    }

    private fun resetOptimizationState() {
        validRouteIds.clear()
        keptTripIds.clear()
        keptShapeIds.clear()
        tripKeysProcessed.clear()
    }

    suspend fun hasData(): Boolean = withContext(Dispatchers.IO) {
        busDao.getRouteCount() > 0
    }

    suspend fun seedIfNeeded() = withContext(Dispatchers.IO) {
        importMutex.withLock {
            // Verificamos si ya hay rutas. Si no hay, cargamos desde assets.
            if (busDao.getRouteCount() == 0) {
                Log.d("GTFSImporter", "Base de datos vacía. Sembrando desde assets...")
                try {
                    resetOptimizationState()
                    importFromAssets()
                    Log.d("GTFSImporter", "Sembrado desde assets completado.")
                } catch (e: Exception) {
                    Log.e("GTFSImporter", "Error al sembrar desde assets: ${e.message}")
                }
            }
        }
    }

    private suspend fun importFromAssets() = db.withTransaction {
        // El orden es CRÍTICO: routes -> trips (para elegir cuáles filtrar) -> el resto
        val assets = listOf(
            "agency.txt",
            "routes.txt",
            "trips.txt",
            "stops.txt",
            "stop_times.txt",
            "shapes.txt",
        )
        for (file in assets) {
            try {
                context.assets.open(file).bufferedReader().use { reader ->
                    when (file) {
                        "agency.txt" -> importAgencies(reader)
                        "routes.txt" -> importRoutes(reader)
                        "trips.txt" -> importTrips(reader)
                        "stops.txt" -> importStops(reader)
                        "stop_times.txt" -> importStopTimes(reader)
                        "shapes.txt" -> importShapes(reader)
                    }
                }
            } catch (e: Exception) {
                Log.w("GTFSImporter", "No se pudo cargar el asset $file: ${e.message}")
                // Si falla un archivo crítico, lanzamos excepción para abortar la transacción
                if (file == "routes.txt" || file == "trips.txt") throw e
            }
        }
    }

    suspend fun importIfNeeded() = withContext(Dispatchers.IO) {
        if (importMutex.isLocked) {
            Log.d("GTFSImporter", "Importación en curso. Omitiendo actualización remota por ahora.")
            return@withContext
        }

        importMutex.withLock {
            try {
                // Consultar la API de NAP v2 para el fichero 1176 (Transporte urbano de Zaragoza)
                val apiRequest = Request.Builder()
                    .url("https://nap.transportes.gob.es/api/v2/fichero/1176/descarga")
                    .header("apikey", "3eaeea0c-3aa7-46f2-89e6-90e10d56f157")
                    .build()

                client.newCall(apiRequest).execute().use { apiResponse ->
                    if (!apiResponse.isSuccessful) {
                        throw Exception("Error al consultar API NAP v2: ${apiResponse.code}")
                    }
                    val jsonStr = apiResponse.body?.string() ?: throw Exception("Respuesta vacía de NAP API")
                    val jsonObj = JSONObject(jsonStr)
                    val downloadUrl = jsonObj.getJSONObject("data").getString("enlaceDescarga")

                    val downloadRequest = Request.Builder().url(downloadUrl).build()
                    client.newCall(downloadRequest).execute().use { response ->
                        if (!response.isSuccessful) {
                            throw Exception("Error al descargar ZIP desde S3: ${response.code}")
                        }

                        Log.d("GTFSImporter", "Nueva versión detectada en NAP (Solo Autobús). Iniciando importación...")

                        db.withTransaction {
                            resetOptimizationState()
                            clearAllData()
                            processZipStreamGranular(
                                response.body?.byteStream() ?: return@withTransaction
                            )
                        }

                        Log.d("GTFSImporter", "Importación remota desde NAP completada con éxito.")

                        val routeCount = busDao.getRouteCount()
                        Log.d("GTFSImporter", "--- ESTADÍSTICAS DE OPTIMIZACIÓN ---")
                        Log.d("GTFSImporter", "Rutas de autobús guardadas: $routeCount")
                        Log.d("GTFSImporter", "Viajes guardados (1 por dir): ${keptTripIds.size}")
                        Log.d("GTFSImporter", "------------------------------------")
                    }
                }
            } catch (e: Exception) {
                Log.e("GTFSImporter", "Error en la sincronización remota con NAP: ${e.message}")
                e.printStackTrace()
            }
        }
    }

    private suspend fun processZipStreamGranular(inputStream: InputStream) {
        val tempFile = withContext(Dispatchers.IO) {
            File.createTempFile("gtfs", ".zip", context.cacheDir)
        }
        try {
            withContext(Dispatchers.IO) {
                inputStream.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }

            val zipFile = withContext(Dispatchers.IO) { ZipFile(tempFile) }
            // El orden es CRÍTICO para que validRouteIds y keptTripIds se rellenen antes
            val order = listOf(
                "agency.txt",
                "routes.txt",
                "trips.txt",
                "stops.txt",
                "stop_times.txt",
                "shapes.txt"
            )

            for (fileName in order) {
                zipFile.getEntry(fileName)?.let { entry ->
                    zipFile.getInputStream(entry).bufferedReader().use { reader ->
                        when (fileName) {
                            "agency.txt" -> importAgencies(reader)
                            "routes.txt" -> importRoutes(reader)
                            "trips.txt" -> importTrips(reader)
                            "stops.txt" -> importStops(reader)
                            "stop_times.txt" -> importStopTimes(reader)
                            "shapes.txt" -> importShapes(reader)
                        }
                    }
                }
            }
            zipFile.close()
        } catch (e: Exception) {
            Log.e("GTFSImporter", "Error procesando ZIP: ${e.message}")
            throw e
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }

    private suspend fun clearAllData() = db.withTransaction {
        Log.d("GTFSImporter", "Limpiando base de datos para actualización...")
        busDao.clearStopTimes()
        busDao.clearTrips()
        busDao.clearRoutes()
        busDao.clearAgencies()
        busDao.clearStops()
        busDao.clearShapes()
    }

    private suspend fun importRoutes(reader: BufferedReader) {
        val list = mutableListOf<RouteEntity>()
        processCsv(reader) { tokens, header ->
            val id = get(tokens, header, "route_id") ?: return@processCsv
            val agencyId = get(tokens, header, "agency_id") ?: ""
            val routeType = get(tokens, header, "route_type") ?: "3"
            val shortName = get(tokens, header, "route_short_name") ?: ""

            // FILTRO ESTRICTO: Solo líneas de autobús (Excluyendo Tranvía: route_type == 0, agency_id == 11, shortName == TRA)
            if (routeType != "0" && agencyId != "11" && shortName != "TRA") {
                validRouteIds.add(id)
                list.add(
                    RouteEntity(
                        id,
                        agencyId,
                        shortName,
                        get(tokens, header, "route_long_name") ?: "",
                        get(tokens, header, "route_color")
                    )
                )
            }

            if (list.size >= 500) {
                busDao.insertRoutes(list.toList()); list.clear()
            }
        }
        if (list.isNotEmpty()) busDao.insertRoutes(list)
    }

    private suspend fun importAgencies(reader: BufferedReader) {
        val list = mutableListOf<AgencyEntity>()
        processCsv(reader) { tokens, header ->
            val id = get(tokens, header, "agency_id") ?: return@processCsv
            val name = get(tokens, header, "agency_name") ?: ""
            list.add(AgencyEntity(id, name))
            if (list.size >= 100) {
                busDao.insertAgencies(list.toList()); list.clear()
            }
        }
        if (list.isNotEmpty()) busDao.insertAgencies(list)
    }

    private suspend fun importStops(reader: BufferedReader) {
        val list = mutableListOf<StopEntity>()
        processCsv(reader) { tokens, header ->
            val id = get(tokens, header, "stop_id") ?: return@processCsv
            list.add(
                StopEntity(
                    id,
                    get(tokens, header, "stop_name") ?: "",
                    get(tokens, header, "stop_lat")?.toDoubleOrNull() ?: 0.0,
                    get(tokens, header, "stop_lon")?.toDoubleOrNull() ?: 0.0
                )
            )
            if (list.size >= 500) {
                busDao.insertStops(list.toList()); list.clear()
            }
        }
        if (list.isNotEmpty()) busDao.insertStops(list)
    }

    private suspend fun importTrips(reader: BufferedReader) {
        val list = mutableListOf<TripEntity>()
        processCsv(reader) { tokens, header ->
            val routeId = get(tokens, header, "route_id") ?: return@processCsv
            // Ignorar viajes que no pertenezcan a rutas de autobús válidas
            if (!validRouteIds.contains(routeId)) return@processCsv

            val directionId = get(tokens, header, "direction_id") ?: "0"
            val tripId = get(tokens, header, "trip_id") ?: return@processCsv
            val shapeId = get(tokens, header, "shape_id")

            // OPTIMIZACIÓN PROFESIONAL: Solo guardamos EL PRIMER VIAJE que encontremos 
            // para cada combinación de (Ruta + Dirección). 
            val key = "${routeId}_$directionId"
            if (!tripKeysProcessed.contains(key)) {
                tripKeysProcessed.add(key)
                keptTripIds.add(tripId)
                shapeId?.let { keptShapeIds.add(it) }

                list.add(
                    TripEntity(
                        tripId,
                        routeId,
                        shapeId,
                        directionId.toIntOrNull() ?: 0,
                        get(tokens, header, "trip_headsign")
                    )
                )
            }

            if (list.size >= 500) {
                busDao.insertTrips(list.toList()); list.clear()
            }
        }
        if (list.isNotEmpty()) busDao.insertTrips(list)
        Log.d("GTFSImporter", "Trips optimizados (Solo Bus): Guardados ${keptTripIds.size} de miles.")
    }

    private suspend fun importStopTimes(reader: BufferedReader) {
        val list = mutableListOf<StopTimeEntity>()
        processCsv(reader) { tokens, header ->
            val tripId = get(tokens, header, "trip_id") ?: return@processCsv

            // Solo guardamos las paradas de los viajes que hemos decidido conservar
            if (keptTripIds.contains(tripId)) {
                val stopId = get(tokens, header, "stop_id") ?: return@processCsv
                val seq = get(tokens, header, "stop_sequence")?.toIntOrNull() ?: return@processCsv
                list.add(StopTimeEntity(tripId, stopId, seq))
            }

            if (list.size >= 5000) {
                busDao.insertStopTimes(list.toList()); list.clear()
            }
        }
        if (list.isNotEmpty()) busDao.insertStopTimes(list)
    }

    private suspend fun importShapes(reader: BufferedReader) {
        val list = mutableListOf<ShapeEntity>()
        processCsv(reader) { tokens, header ->
            val id = get(tokens, header, "shape_id") ?: return@processCsv

            // Solo guardamos los puntos de recorrido de las líneas activas
            if (keptShapeIds.contains(id)) {
                val seq =
                    get(tokens, header, "shape_pt_sequence")?.toIntOrNull() ?: return@processCsv
                list.add(
                    ShapeEntity(
                        id,
                        get(tokens, header, "shape_pt_lat")?.toDoubleOrNull() ?: 0.0,
                        get(tokens, header, "shape_pt_lon")?.toDoubleOrNull() ?: 0.0,
                        seq
                    )
                )
            }

            if (list.size >= 5000) {
                busDao.insertShapes(list.toList()); list.clear()
            }
        }
        if (list.isNotEmpty()) busDao.insertShapes(list)
    }

    private fun get(tokens: Array<String>, header: Map<String, Int>, key: String): String? {
        return header[key]?.let { tokens.getOrNull(it) }
    }

    private suspend fun processCsv(
        reader: BufferedReader,
        action: suspend (Array<String>, Map<String, Int>) -> Unit
    ) = withContext(Dispatchers.IO) {
        val headerLine = reader.readLine() ?: return@withContext
        val header = headerLine.split(",").asSequence()
            .map { it.trim().removeSurrounding("\"") }
            .withIndex()
            .associateBy({ it.value }) { it.index }

        var line = reader.readLine()
        while (line != null) {
            if (line.isNotBlank()) {
                action(parseCsvLine(line), header)
            }
            line = reader.readLine()
        }
    }

    private fun parseCsvLine(line: String): Array<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        for (char in line) {
            when (char) {
                '\"' -> inQuotes = !inQuotes
                ',' -> if (!inQuotes) {
                    result.add(current.toString().trim().removeSurrounding("\""))
                    current.setLength(0)
                } else {
                    current.append(char)
                }

                else -> current.append(char)
            }
        }
        result.add(current.toString().trim().removeSurrounding("\""))
        return result.toTypedArray()
    }
}
