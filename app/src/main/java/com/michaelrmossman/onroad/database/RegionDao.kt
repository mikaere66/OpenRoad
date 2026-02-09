package com.michaelrmossman.onroad.database

import androidx.room.Dao
import androidx.room.Query
import com.michaelrmossman.onroad.data.RegionEntity

@Dao
interface RegionDao {

    @Query("""
        SELECT $COLUMN_NAME_REGION FROM $TABLE_NAME_REGION
    """)
    suspend fun getAllRegionNames(): List<String>

    @Query("""
        SELECT $COLUMN_NAME_REGION FROM $TABLE_NAME_REGION
        WHERE $COLUMN_NAME_ITEM_ID = :id
    """)
    suspend fun getRegionByItemId(id: Int): String
}