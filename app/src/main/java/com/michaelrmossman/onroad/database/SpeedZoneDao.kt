package com.michaelrmossman.onroad.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Update
import androidx.room.Upsert
import androidx.sqlite.db.SimpleSQLiteQuery
import com.michaelrmossman.onroad.data.CoordinatesEntity
import com.michaelrmossman.onroad.data.DatabaseEntity
import com.michaelrmossman.onroad.data.SpeedNameEntity
import com.michaelrmossman.onroad.data.SpeedZoneEntity
import com.michaelrmossman.onroad.objects.SpeedReason
import com.michaelrmossman.onroad.objects.SpeedZoneKt

@Dao
interface SpeedZoneDao {

    @Query("DELETE FROM $TABLE_NAME_COORDINATE")
    suspend fun clearSpeedZoneCoords(): Int

    @RawQuery
    suspend fun getCoordsCountByObjectId(
        query: SimpleSQLiteQuery
    ) : Int
    /* These two function use the "same" query function */
    @RawQuery
    suspend fun getCoordsFromInternalDb(
        query: SimpleSQLiteQuery
    ) : List<CoordinatesEntity> // potentially 27,310,486

    @Query("SELECT COUNT(*) FROM $TABLE_NAME_DATABASE")
    suspend fun getDatabaseCount(): Int

    @Query("""
        SELECT $COLUMN_NAME_DB_PATH FROM $TABLE_NAME_DATABASE
        WHERE $COLUMN_NAME_ITEM_ID = :id
    """)
    suspend fun getDatabasePath(id: Int): String

    @Query("SELECT COUNT(*) FROM $TABLE_NAME_COORDINATE")
    suspend fun getSpeedCoordsCount(): Int

    @Query("""
        SELECT COUNT(
            DISTINCT($COLUMN_NAME_GLOBAL_ID)
        )
        FROM $TABLE_NAME_COORDINATE
    """)
    suspend fun getSpeedZoneCount(): Int

    @RawQuery
    suspend fun getSpeedZonesByRcaAndReason(
        query: SimpleSQLiteQuery
    ) : List<SpeedZoneKt>

//    @Query("""
//        SELECT * FROM $TABLE_NAME_SPEED_NAME
//        WHERE $COLUMN_NAME_SP_R_NAME = :name
//    """) // Debug (Christchurch City)
//    suspend fun getSpeedZoneNameByRcaName(
//        name: String
//    ) : List<SpeedNameEntity>

    @Query("""
        SELECT * FROM $TABLE_NAME_SPEED_NAME
        WHERE $COLUMN_NAME_SP_R_NAME = :name
    """)
    suspend fun getSpeedZoneNamesByRcaName(
        name: String
    ) : List<SpeedNameEntity>

    @Query("""
        SELECT $COLUMN_NAME_SP_R_NAME
        FROM $TABLE_NAME_SPEED_ZONE
        WHERE $COLUMN_NAME_GLOBAL_ID = :id
    """)
    suspend fun getRcaZoneNameByGlobalId(id: String): String // Debug

    @RawQuery
    suspend fun getSpeedNameCountByGlobalId( // TODO
        query: SimpleSQLiteQuery
    ) : Int

    @Query("SELECT * FROM $TABLE_NAME_SPEED_NAME") // 68
    suspend fun getSpeedZoneNames(): List<SpeedNameEntity>

    @RawQuery
    suspend fun getSpeedZoneReasons( // 20, incl. null
        query: SimpleSQLiteQuery
    ) : List<SpeedReason>

    @Upsert
    suspend fun upsertCoordinates(
        coords: List<CoordinatesEntity>
    ) : List<Long>

    @Upsert
    suspend fun upsertDatabasePath(path: DatabaseEntity): Long
}