package com.jrs.zaragozabusnav.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppDatabase_Impl : AppDatabase() {
  private val _busDao: Lazy<BusDao> = lazy {
    BusDao_Impl(this)
  }


  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(4,
        "255dfb2c369b7371f34c42deb0e979ff", "c19c94d6cf58c96d128c390bf9bacbfe") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `routes` (`route_id` TEXT NOT NULL, `agency_id` TEXT NOT NULL, `route_short_name` TEXT NOT NULL, `route_long_name` TEXT NOT NULL, `route_color` TEXT, PRIMARY KEY(`route_id`))")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_routes_agency_id` ON `routes` (`agency_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_routes_route_short_name` ON `routes` (`route_short_name`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `agencies` (`agency_id` TEXT NOT NULL, `agency_name` TEXT NOT NULL, PRIMARY KEY(`agency_id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `stops` (`stop_id` TEXT NOT NULL, `stop_name` TEXT NOT NULL, `stop_lat` REAL NOT NULL, `stop_lon` REAL NOT NULL, PRIMARY KEY(`stop_id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `trips` (`trip_id` TEXT NOT NULL, `route_id` TEXT NOT NULL, `shape_id` TEXT, `direction_id` INTEGER NOT NULL, `trip_headsign` TEXT, PRIMARY KEY(`trip_id`))")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_trips_route_id_direction_id` ON `trips` (`route_id`, `direction_id`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_trips_shape_id` ON `trips` (`shape_id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `stop_times` (`trip_id` TEXT NOT NULL, `stop_id` TEXT NOT NULL, `stop_sequence` INTEGER NOT NULL, PRIMARY KEY(`trip_id`, `stop_sequence`))")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_stop_times_stop_id` ON `stop_times` (`stop_id`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `shapes` (`shape_id` TEXT NOT NULL, `shape_pt_lat` REAL NOT NULL, `shape_pt_lon` REAL NOT NULL, `shape_pt_sequence` INTEGER NOT NULL, PRIMARY KEY(`shape_id`, `shape_pt_sequence`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '255dfb2c369b7371f34c42deb0e979ff')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `routes`")
        connection.execSQL("DROP TABLE IF EXISTS `agencies`")
        connection.execSQL("DROP TABLE IF EXISTS `stops`")
        connection.execSQL("DROP TABLE IF EXISTS `trips`")
        connection.execSQL("DROP TABLE IF EXISTS `stop_times`")
        connection.execSQL("DROP TABLE IF EXISTS `shapes`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsRoutes: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsRoutes.put("route_id", TableInfo.Column("route_id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("agency_id", TableInfo.Column("agency_id", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("route_short_name", TableInfo.Column("route_short_name", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("route_long_name", TableInfo.Column("route_long_name", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("route_color", TableInfo.Column("route_color", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysRoutes: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesRoutes: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesRoutes.add(TableInfo.Index("index_routes_agency_id", false, listOf("agency_id"),
            listOf("ASC")))
        _indicesRoutes.add(TableInfo.Index("index_routes_route_short_name", false,
            listOf("route_short_name"), listOf("ASC")))
        val _infoRoutes: TableInfo = TableInfo("routes", _columnsRoutes, _foreignKeysRoutes,
            _indicesRoutes)
        val _existingRoutes: TableInfo = read(connection, "routes")
        if (!_infoRoutes.equals(_existingRoutes)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |routes(com.jrs.zaragozabusnav.data.local.RouteEntity).
              | Expected:
              |""".trimMargin() + _infoRoutes + """
              |
              | Found:
              |""".trimMargin() + _existingRoutes)
        }
        val _columnsAgencies: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsAgencies.put("agency_id", TableInfo.Column("agency_id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAgencies.put("agency_name", TableInfo.Column("agency_name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysAgencies: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesAgencies: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoAgencies: TableInfo = TableInfo("agencies", _columnsAgencies, _foreignKeysAgencies,
            _indicesAgencies)
        val _existingAgencies: TableInfo = read(connection, "agencies")
        if (!_infoAgencies.equals(_existingAgencies)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |agencies(com.jrs.zaragozabusnav.data.local.AgencyEntity).
              | Expected:
              |""".trimMargin() + _infoAgencies + """
              |
              | Found:
              |""".trimMargin() + _existingAgencies)
        }
        val _columnsStops: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsStops.put("stop_id", TableInfo.Column("stop_id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStops.put("stop_name", TableInfo.Column("stop_name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStops.put("stop_lat", TableInfo.Column("stop_lat", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStops.put("stop_lon", TableInfo.Column("stop_lon", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysStops: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesStops: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoStops: TableInfo = TableInfo("stops", _columnsStops, _foreignKeysStops,
            _indicesStops)
        val _existingStops: TableInfo = read(connection, "stops")
        if (!_infoStops.equals(_existingStops)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |stops(com.jrs.zaragozabusnav.data.local.StopEntity).
              | Expected:
              |""".trimMargin() + _infoStops + """
              |
              | Found:
              |""".trimMargin() + _existingStops)
        }
        val _columnsTrips: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTrips.put("trip_id", TableInfo.Column("trip_id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("route_id", TableInfo.Column("route_id", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("shape_id", TableInfo.Column("shape_id", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("direction_id", TableInfo.Column("direction_id", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTrips.put("trip_headsign", TableInfo.Column("trip_headsign", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTrips: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTrips: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesTrips.add(TableInfo.Index("index_trips_route_id_direction_id", false,
            listOf("route_id", "direction_id"), listOf("ASC", "ASC")))
        _indicesTrips.add(TableInfo.Index("index_trips_shape_id", false, listOf("shape_id"),
            listOf("ASC")))
        val _infoTrips: TableInfo = TableInfo("trips", _columnsTrips, _foreignKeysTrips,
            _indicesTrips)
        val _existingTrips: TableInfo = read(connection, "trips")
        if (!_infoTrips.equals(_existingTrips)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |trips(com.jrs.zaragozabusnav.data.local.TripEntity).
              | Expected:
              |""".trimMargin() + _infoTrips + """
              |
              | Found:
              |""".trimMargin() + _existingTrips)
        }
        val _columnsStopTimes: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsStopTimes.put("trip_id", TableInfo.Column("trip_id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStopTimes.put("stop_id", TableInfo.Column("stop_id", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsStopTimes.put("stop_sequence", TableInfo.Column("stop_sequence", "INTEGER", true, 2,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysStopTimes: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesStopTimes: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesStopTimes.add(TableInfo.Index("index_stop_times_stop_id", false, listOf("stop_id"),
            listOf("ASC")))
        val _infoStopTimes: TableInfo = TableInfo("stop_times", _columnsStopTimes,
            _foreignKeysStopTimes, _indicesStopTimes)
        val _existingStopTimes: TableInfo = read(connection, "stop_times")
        if (!_infoStopTimes.equals(_existingStopTimes)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |stop_times(com.jrs.zaragozabusnav.data.local.StopTimeEntity).
              | Expected:
              |""".trimMargin() + _infoStopTimes + """
              |
              | Found:
              |""".trimMargin() + _existingStopTimes)
        }
        val _columnsShapes: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsShapes.put("shape_id", TableInfo.Column("shape_id", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsShapes.put("shape_pt_lat", TableInfo.Column("shape_pt_lat", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsShapes.put("shape_pt_lon", TableInfo.Column("shape_pt_lon", "REAL", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsShapes.put("shape_pt_sequence", TableInfo.Column("shape_pt_sequence", "INTEGER",
            true, 2, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysShapes: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesShapes: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoShapes: TableInfo = TableInfo("shapes", _columnsShapes, _foreignKeysShapes,
            _indicesShapes)
        val _existingShapes: TableInfo = read(connection, "shapes")
        if (!_infoShapes.equals(_existingShapes)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |shapes(com.jrs.zaragozabusnav.data.local.ShapeEntity).
              | Expected:
              |""".trimMargin() + _infoShapes + """
              |
              | Found:
              |""".trimMargin() + _existingShapes)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "routes", "agencies", "stops",
        "trips", "stop_times", "shapes")
  }

  public override fun clearAllTables() {
    super.performClear(false, "routes", "agencies", "stops", "trips", "stop_times", "shapes")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(BusDao::class, BusDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun busDao(): BusDao = _busDao.value
}
