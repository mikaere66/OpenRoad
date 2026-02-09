package com.michaelrmossman.onroad.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import com.michaelrmossman.onroad.data.RcaNameEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RcaDao {

    @Query("SELECT * FROM $TABLE_NAME_RCA_NAME")
    suspend fun getAllRcaNames(): List<RcaNameEntity>

    @Query("SELECT * FROM $TABLE_NAME_RCA_NAME")
    fun getAllRcaNamesFlow(): Flow<List<RcaNameEntity>>

    @Query("""
        SELECT * FROM $TABLE_NAME_RCA_NAME
        WHERE $COLUMN_NAME_GRID_INDEX = :index
    """)
    fun getRcaNamesByGridIndex(
        index: Int
    ) : Flow<List<RcaNameEntity>>

    @Query("""
        SELECT $COLUMN_NAME_RCA_NAME
        FROM $TABLE_NAME_RCA_NAME
        WHERE $COLUMN_NAME_ITEM_ID = :id
    """)
    suspend fun getRcaNameByItemId(id: Int): String

    @Query("SELECT COUNT(*) FROM $TABLE_NAME_RCA_NAME")
    suspend fun getRcaTotal(): Int

    @Update
    suspend fun updateRcaNameQuantities(
        districts: List<RcaNameEntity>
    ) : Int
}