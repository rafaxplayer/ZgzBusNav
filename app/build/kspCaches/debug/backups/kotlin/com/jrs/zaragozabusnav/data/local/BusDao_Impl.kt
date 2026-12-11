package com.jrs.zaragozabusnav.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Double
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class BusDao_Impl(
  __db: RoomDatabase,
) : BusDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfRouteEntity: EntityInsertAdapter<RouteEntity>

  private val __insertAdapterOfAgencyEntity: EntityInsertAdapter<AgencyEntity>

  private val __insertAdapterOfStopEntity: EntityInsertAdapter<StopEntity>

  private val __insertAdapterOfTripEntity: EntityInsertAdapter<TripEntity>

  private val __insertAdapterOfStopTimeEntity: EntityInsertAdapter<StopTimeEntity>

  private val __insertAdapterOfShapeEntity: EntityInsertAdapter<ShapeEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfRouteEntity = object : EntityInsertAdapter<RouteEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `routes` (`route_id`,`agency_id`,`route_short_name`,`route_long_name`,`route_color`) VALUES (?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: RouteEntity) {
        statement.bindText(1, entity.routeId)
        statement.bindText(2, entity.agencyId)
        statement.bindText(3, entity.routeShortName)
        statement.bindText(4, entity.routeLongName)
        val _tmpRouteColor: String? = entity.routeColor
        if (_tmpRouteColor == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpRouteColor)
        }
      }
    }
    this.__insertAdapterOfAgencyEntity = object : EntityInsertAdapter<AgencyEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `agencies` (`agency_id`,`agency_name`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: AgencyEntity) {
        statement.bindText(1, entity.agencyId)
        statement.bindText(2, entity.agencyName)
      }
    }
    this.__insertAdapterOfStopEntity = object : EntityInsertAdapter<StopEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `stops` (`stop_id`,`stop_name`,`stop_lat`,`stop_lon`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: StopEntity) {
        statement.bindText(1, entity.stopId)
        statement.bindText(2, entity.stopName)
        statement.bindDouble(3, entity.stopLat)
        statement.bindDouble(4, entity.stopLon)
      }
    }
    this.__insertAdapterOfTripEntity = object : EntityInsertAdapter<TripEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `trips` (`trip_id`,`route_id`,`shape_id`,`direction_id`,`trip_headsign`) VALUES (?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TripEntity) {
        statement.bindText(1, entity.tripId)
        statement.bindText(2, entity.routeId)
        val _tmpShapeId: String? = entity.shapeId
        if (_tmpShapeId == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpShapeId)
        }
        statement.bindLong(4, entity.directionId.toLong())
        val _tmpTripHeadsign: String? = entity.tripHeadsign
        if (_tmpTripHeadsign == null) {
          statement.bindNull(5)
        } else {
          statement.bindText(5, _tmpTripHeadsign)
        }
      }
    }
    this.__insertAdapterOfStopTimeEntity = object : EntityInsertAdapter<StopTimeEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `stop_times` (`trip_id`,`stop_id`,`stop_sequence`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: StopTimeEntity) {
        statement.bindText(1, entity.tripId)
        statement.bindText(2, entity.stopId)
        statement.bindLong(3, entity.stopSequence.toLong())
      }
    }
    this.__insertAdapterOfShapeEntity = object : EntityInsertAdapter<ShapeEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `shapes` (`shape_id`,`shape_pt_lat`,`shape_pt_lon`,`shape_pt_sequence`) VALUES (?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ShapeEntity) {
        statement.bindText(1, entity.shapeId)
        statement.bindDouble(2, entity.shapePtLat)
        statement.bindDouble(3, entity.shapePtLon)
        statement.bindLong(4, entity.shapePtSequence.toLong())
      }
    }
  }

  public override suspend fun insertRoutes(routes: List<RouteEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfRouteEntity.insert(_connection, routes)
  }

  public override suspend fun insertAgencies(agencies: List<AgencyEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfAgencyEntity.insert(_connection, agencies)
  }

  public override suspend fun insertStops(stops: List<StopEntity>): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfStopEntity.insert(_connection, stops)
  }

  public override suspend fun insertTrips(trips: List<TripEntity>): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfTripEntity.insert(_connection, trips)
  }

  public override suspend fun insertStopTimes(stopTimes: List<StopTimeEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfStopTimeEntity.insert(_connection, stopTimes)
  }

  public override suspend fun insertShapes(shapes: List<ShapeEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfShapeEntity.insert(_connection, shapes)
  }

  public override suspend fun getRouteCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM routes"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllRoutes(): Flow<List<RouteEntity>> {
    val _sql: String = "SELECT * FROM routes ORDER BY route_short_name ASC"
    return createFlow(__db, false, arrayOf("routes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfRouteId: Int = getColumnIndexOrThrow(_stmt, "route_id")
        val _cursorIndexOfAgencyId: Int = getColumnIndexOrThrow(_stmt, "agency_id")
        val _cursorIndexOfRouteShortName: Int = getColumnIndexOrThrow(_stmt, "route_short_name")
        val _cursorIndexOfRouteLongName: Int = getColumnIndexOrThrow(_stmt, "route_long_name")
        val _cursorIndexOfRouteColor: Int = getColumnIndexOrThrow(_stmt, "route_color")
        val _result: MutableList<RouteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RouteEntity
          val _tmpRouteId: String
          _tmpRouteId = _stmt.getText(_cursorIndexOfRouteId)
          val _tmpAgencyId: String
          _tmpAgencyId = _stmt.getText(_cursorIndexOfAgencyId)
          val _tmpRouteShortName: String
          _tmpRouteShortName = _stmt.getText(_cursorIndexOfRouteShortName)
          val _tmpRouteLongName: String
          _tmpRouteLongName = _stmt.getText(_cursorIndexOfRouteLongName)
          val _tmpRouteColor: String?
          if (_stmt.isNull(_cursorIndexOfRouteColor)) {
            _tmpRouteColor = null
          } else {
            _tmpRouteColor = _stmt.getText(_cursorIndexOfRouteColor)
          }
          _item =
              RouteEntity(_tmpRouteId,_tmpAgencyId,_tmpRouteShortName,_tmpRouteLongName,_tmpRouteColor)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getAllAgencies(): Flow<List<AgencyEntity>> {
    val _sql: String = "SELECT * FROM agencies ORDER BY agency_name ASC"
    return createFlow(__db, false, arrayOf("agencies")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _cursorIndexOfAgencyId: Int = getColumnIndexOrThrow(_stmt, "agency_id")
        val _cursorIndexOfAgencyName: Int = getColumnIndexOrThrow(_stmt, "agency_name")
        val _result: MutableList<AgencyEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: AgencyEntity
          val _tmpAgencyId: String
          _tmpAgencyId = _stmt.getText(_cursorIndexOfAgencyId)
          val _tmpAgencyName: String
          _tmpAgencyName = _stmt.getText(_cursorIndexOfAgencyName)
          _item = AgencyEntity(_tmpAgencyId,_tmpAgencyName)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getShapesByRouteAndDirection(routeId: String, directionId: Int):
      Flow<List<ShapeEntity>> {
    val _sql: String = """
        |
        |        SELECT * FROM shapes 
        |        WHERE shape_id = (
        |            SELECT shape_id FROM trips 
        |            WHERE route_id = ? AND direction_id = ? AND shape_id IS NOT NULL
        |            LIMIT 1
        |        )
        |        ORDER BY shape_pt_sequence ASC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("shapes", "trips")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, routeId)
        _argIndex = 2
        _stmt.bindLong(_argIndex, directionId.toLong())
        val _cursorIndexOfShapeId: Int = getColumnIndexOrThrow(_stmt, "shape_id")
        val _cursorIndexOfShapePtLat: Int = getColumnIndexOrThrow(_stmt, "shape_pt_lat")
        val _cursorIndexOfShapePtLon: Int = getColumnIndexOrThrow(_stmt, "shape_pt_lon")
        val _cursorIndexOfShapePtSequence: Int = getColumnIndexOrThrow(_stmt, "shape_pt_sequence")
        val _result: MutableList<ShapeEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: ShapeEntity
          val _tmpShapeId: String
          _tmpShapeId = _stmt.getText(_cursorIndexOfShapeId)
          val _tmpShapePtLat: Double
          _tmpShapePtLat = _stmt.getDouble(_cursorIndexOfShapePtLat)
          val _tmpShapePtLon: Double
          _tmpShapePtLon = _stmt.getDouble(_cursorIndexOfShapePtLon)
          val _tmpShapePtSequence: Int
          _tmpShapePtSequence = _stmt.getLong(_cursorIndexOfShapePtSequence).toInt()
          _item = ShapeEntity(_tmpShapeId,_tmpShapePtLat,_tmpShapePtLon,_tmpShapePtSequence)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getHeadsignByRouteAndDirection(routeId: String, directionId: Int):
      String? {
    val _sql: String = """
        |
        |        SELECT DISTINCT trip_headsign FROM trips 
        |        WHERE route_id = ? AND direction_id = ?
        |        LIMIT 1
        |        
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, routeId)
        _argIndex = 2
        _stmt.bindLong(_argIndex, directionId.toLong())
        val _result: String?
        if (_stmt.step()) {
          if (_stmt.isNull(0)) {
            _result = null
          } else {
            _result = _stmt.getText(0)
          }
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun getStopsByRouteAndDirection(routeId: String, directionId: Int):
      Flow<List<StopEntity>> {
    val _sql: String = """
        |
        |        SELECT s.* FROM stops s
        |        INNER JOIN stop_times st ON s.stop_id = st.stop_id
        |        WHERE st.trip_id = (
        |            SELECT trip_id FROM trips 
        |            WHERE route_id = ? AND direction_id = ?
        |            LIMIT 1
        |        )
        |        ORDER BY st.stop_sequence ASC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("stops", "stop_times", "trips")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, routeId)
        _argIndex = 2
        _stmt.bindLong(_argIndex, directionId.toLong())
        val _cursorIndexOfStopId: Int = getColumnIndexOrThrow(_stmt, "stop_id")
        val _cursorIndexOfStopName: Int = getColumnIndexOrThrow(_stmt, "stop_name")
        val _cursorIndexOfStopLat: Int = getColumnIndexOrThrow(_stmt, "stop_lat")
        val _cursorIndexOfStopLon: Int = getColumnIndexOrThrow(_stmt, "stop_lon")
        val _result: MutableList<StopEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: StopEntity
          val _tmpStopId: String
          _tmpStopId = _stmt.getText(_cursorIndexOfStopId)
          val _tmpStopName: String
          _tmpStopName = _stmt.getText(_cursorIndexOfStopName)
          val _tmpStopLat: Double
          _tmpStopLat = _stmt.getDouble(_cursorIndexOfStopLat)
          val _tmpStopLon: Double
          _tmpStopLon = _stmt.getDouble(_cursorIndexOfStopLon)
          _item = StopEntity(_tmpStopId,_tmpStopName,_tmpStopLat,_tmpStopLon)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearRoutes() {
    val _sql: String = "DELETE FROM routes"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAgencies() {
    val _sql: String = "DELETE FROM agencies"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearStops() {
    val _sql: String = "DELETE FROM stops"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearTrips() {
    val _sql: String = "DELETE FROM trips"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearStopTimes() {
    val _sql: String = "DELETE FROM stop_times"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearShapes() {
    val _sql: String = "DELETE FROM shapes"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
