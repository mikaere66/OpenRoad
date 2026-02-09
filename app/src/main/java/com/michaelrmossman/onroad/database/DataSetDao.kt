package com.michaelrmossman.onroad.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.michaelrmossman.onroad.data.DataSetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DataSetDao {

    @Query("SELECT * FROM $TABLE_NAME_DATA_SET")
    suspend fun getAllDataSets(): List<DataSetEntity>

    @Query("""
        SELECT * FROM $TABLE_NAME_DATA_SET
        WHERE id = :id
    """)
    suspend fun getDataSetById(id: Int): DataSetEntity

    @Query("SELECT COUNT(*) FROM $TABLE_NAME_DATA_SET")
    suspend fun getDataSetCount(): Int

    @Query("""
        UPDATE $TABLE_NAME_DATA_SET
        SET $COLUMN_NAME_X_COUNT = :xCount
        WHERE $COLUMN_NAME_ITEM_ID = :id
    """)
    suspend fun setDataSetCountOnly(
        id: Int, xCount: Int
    ) : Int

    @Query("""
        UPDATE $TABLE_NAME_DATA_SET
        SET   $COLUMN_NAME_FILE_NAME = :filename,
              $COLUMN_NAME_X_COUNT = :xCount
        WHERE $COLUMN_NAME_ITEM_ID = :id
    """)
    suspend fun setDataSetFilename(
        id: Int, filename: String, xCount: Int
    ) : Int
}