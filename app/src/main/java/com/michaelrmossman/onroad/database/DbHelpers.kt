package com.michaelrmossman.onroad.database

import android.database.sqlite.SQLiteDatabase
import android.widget.Toast
import androidx.sqlite.db.SimpleSQLiteQuery
import com.michaelrmossman.onroad.OnRoadApplication.Companion.instance
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.CoordinatesEntity
import com.michaelrmossman.onroad.data.SettingEntity
import com.michaelrmossman.onroad.util.actualPath
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DbHelpers {

    suspend fun getCoordinatesFromExternalDb(
        dataFullPath: String,
        globalId: String,
        settingDao: SettingDao?,
        speedZoneDao: SpeedZoneDao
    ) : Boolean {
        val coordsList = mutableListOf<CoordinatesEntity>()
        val database = SQLiteDatabase.openDatabase(
            dataFullPath,null,SQLiteDatabase.OPEN_READONLY
        )
        val coordsQuery = """
            SELECT * FROM $TABLE_NAME_COORDINATE
            WHERE $COLUMN_NAME_GLOBAL_ID = ?
        """
        val selectionArgs = arrayOf(globalId)
        val coordsCursor = database.rawQuery(coordsQuery,selectionArgs)
        var counter = 0
        while (coordsCursor.moveToNext()) {
            val idIndex = coordsCursor.getColumnIndexOrThrow(
                COLUMN_NAME_ITEM_ID
            )
            val globIdIdx = coordsCursor.getColumnIndexOrThrow(
                COLUMN_NAME_GLOBAL_ID
            )
            val multiIdx = coordsCursor.getColumnIndexOrThrow(
                COLUMN_NAME_MULTI_POLY
            )
            val polyIdx = coordsCursor.getColumnIndexOrThrow(
                COLUMN_NAME_POLY_INDEX
            )
            val latIdx = coordsCursor.getColumnIndexOrThrow(
                COLUMN_NAME_LATITUDE
            )
            val longIdx = coordsCursor.getColumnIndexOrThrow(
                COLUMN_NAME_LONGITUDE
            )
            coordsList.add(
                CoordinatesEntity(
                    id = coordsCursor.getInt(idIndex),
                    globalId = coordsCursor.getString(globIdIdx),
                    multiPoly = coordsCursor.getInt(multiIdx) == 1,
                    polyIndex = coordsCursor.getInt(polyIdx),
                    latitude = coordsCursor.getDouble(latIdx),
                    longitude = coordsCursor.getDouble(longIdx)
                )
            )
            counter = counter.plus(1)
        }
        coordsCursor.close()
        settingDao?.let { dao ->
            /* Save number of unique globalIds from ext DB */
            val idCountQuery = """
                SELECT COUNT(DISTINCT($COLUMN_NAME_GLOBAL_ID))
                FROM $TABLE_NAME_COORDINATE
            """
            val idCountCursor = database.rawQuery(
                idCountQuery,null
            )
            val idCount = when (idCountCursor.moveToFirst()) {
                false -> 0
                else -> idCountCursor.getInt(0)
            }
            idCountCursor.close()
            dao.updateSetting(
                SettingEntity(
                    settingId = SETTING_SPEED_G_COUNT,
                    setting = idCount
                )
            )

            /* Save number of coordinates from external DB */
            val zoneCountQuery = """
                SELECT COUNT(*) FROM $TABLE_NAME_COORDINATE
            """
            val zoneCountCursor = database.rawQuery(
                zoneCountQuery,null
            )
            val zoneCount = when (zoneCountCursor.moveToFirst()) {
                false -> 0
                else -> zoneCountCursor.getInt(0)
            }
            zoneCountCursor.close()
            dao.updateSetting(
                SettingEntity(
                    settingId = SETTING_SPEED_Z_COUNT,
                    setting = zoneCount
                )
            )
        }
        database.close()
        var results = emptyList<Long>()
        withContext(Dispatchers.IO) {
            results = speedZoneDao.upsertCoordinates(coordsList)
        }
        return (counter == results.size)
    }

    suspend fun getGlobalIdsByLatLng(
        dataFullPath: String,
        latitude: String,
        longitude: String
    ) : Result<List<String>> {
            val database = SQLiteDatabase.openDatabase(
                dataFullPath,null,SQLiteDatabase.OPEN_READONLY
            )
            val query = """
                SELECT DISTINCT($COLUMN_NAME_GLOBAL_ID)
                FROM $TABLE_NAME_COORDINATE
                WHERE
                $COLUMN_NAME_LATITUDE LIKE ?
                AND
                $COLUMN_NAME_LONGITUDE LIKE ?
            """
            val selectionArgs = arrayOf(latitude, longitude)
            val cursor = database.rawQuery(query,selectionArgs)
            val globalIds = mutableListOf<String>()
            withContext(Dispatchers.IO) {
                while (cursor.moveToNext()) {
                    val globIdIdx = cursor.getColumnIndexOrThrow(
                        COLUMN_NAME_GLOBAL_ID
                    )
                    globalIds.add(cursor.getString(globIdIdx))
                }
            }
            cursor.close()
            database.close()
            return when (globalIds.isNotEmpty()) {
                true -> Result.success(globalIds)
                else -> Result.failure(Exception("No results")) // 
            }
    }

    fun getSpeedCoordsQuery(
        globalId: String, justCount: Boolean
    ) : SimpleSQLiteQuery {
        val args: ArrayList<Any> = arrayListOf(globalId)
        val sb = StringBuilder()

        when (justCount) {
            true -> sb.append("SELECT COUNT(*)")
            else -> sb.append("SELECT *")
        }
        sb.append(" ")
        sb.append("FROM $TABLE_NAME_COORDINATE")
        sb.append(" ")
        sb.append("WHERE $COLUMN_NAME_GLOBAL_ID = ?")
        sb.append(" ")

        return SimpleSQLiteQuery(
            sb.toString(), args.toTypedArray()
        )
    }

    fun getSpeedNameQuery(globalId: String): SimpleSQLiteQuery {
        val args: ArrayList<Any> = arrayListOf(globalId)
        val sb = StringBuilder()

        sb.append("SELECT COUNT(*)")
        sb.append(" ")
        sb.append("FROM $TABLE_NAME_SPEED_ZONE")
        sb.append(" ")
        sb.append("WHERE $COLUMN_NAME_GLOBAL_ID = ?")

        return SimpleSQLiteQuery(
            sb.toString(), args.toTypedArray()
        )
    }

    fun getSpeedReasonQuery(
        speedName: String
    ) : SimpleSQLiteQuery {
        val args: ArrayList<Any> = arrayListOf(speedName)
        val sb = StringBuilder()

        sb.append("SELECT")
        sb.append(" ")
        sb.append(COLUMN_NAME_SP_REASON)
        sb.append(" ")
        sb.append("AS reasonName,")
        sb.append(" ")
        sb.append("COUNT(*)")
        sb.append(" ")
        sb.append("AS reasonCited")
        sb.append(" ")
        sb.append("FROM $TABLE_NAME_SPEED_ZONE")
        sb.append(" ")
        sb.append("WHERE $COLUMN_NAME_SP_R_NAME")
        sb.append(" ")
        sb.append("= ?")
        sb.append(" ")
        sb.append("GROUP BY")
        sb.append(" ")
        sb.append(COLUMN_NAME_SP_REASON)
        sb.append(" ")
        sb.append("ORDER BY $COLUMN_NAME_SP_REASON")

        return SimpleSQLiteQuery(
            sb.toString(), args.toTypedArray()
        )
    }

    fun getSpeedZoneQuery(
        speedName: String, speedReason: String?
    ) : SimpleSQLiteQuery {
        val args: ArrayList<Any> = arrayListOf(speedName)
        val sb = StringBuilder()
        // speedName?.let { name -> android.util.Log.d("HEY",name) }

        sb.append("SELECT")
        sb.append(" ")
        sb.append("N.$COLUMN_NAME_ITEM_ID AS rcaZoneReferenceIndex,")
        sb.append(" ")
        sb.append("Z.*")
        sb.append(" ")
        sb.append("FROM $TABLE_NAME_SPEED_ZONE AS Z")
        sb.append(" ")
        /* Left join (instead of inner) because of State Highways */
        sb.append("LEFT JOIN $TABLE_NAME_SPEED_NAME AS N")
        sb.append(" ")
        sb.append("ON")
        sb.append(" ")
        sb.append("N.$COLUMN_NAME_SP_R_NAME")
        sb.append(" ")
        sb.append("=")
        sb.append(" ")
        sb.append("Z.$COLUMN_NAME_SP_R_NAME")
        sb.append(" ")
        sb.append("WHERE Z.$COLUMN_NAME_SP_R_NAME = ?")
        sb.append(" ")
        sb.append("AND Z.$COLUMN_NAME_SP_REASON")
        sb.append(" ")
        when (speedReason) {
            null -> sb.append("IS NULL")
            else -> {
                sb.append("= ?")
                args.add(speedReason)
            }
        }
        sb.append(" ")
        sb.append("ORDER BY Z.$COLUMN_NAME_SP_Z_NAME")

        // android.util.Log.d("HEY",sb.toString())
        return SimpleSQLiteQuery(sb.toString(), args.toTypedArray())
    }
}