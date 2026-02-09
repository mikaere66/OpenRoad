package com.michaelrmossman.onroad.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.michaelrmossman.onroad.database.COLUMN_NAME_ITEM_ID
import com.michaelrmossman.onroad.database.COLUMN_NAME_FILE_NAME
import com.michaelrmossman.onroad.database.COLUMN_NAME_X_COUNT
import com.michaelrmossman.onroad.database.TABLE_NAME_DATA_SET
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = TABLE_NAME_DATA_SET) // 8
data class DataSetEntity(

    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = COLUMN_NAME_ITEM_ID)
    val id: Int,

    @ColumnInfo
    val title: String,

    @ColumnInfo
    val dataType: String,

    @ColumnInfo
    val dataUrl: String,

    @ColumnInfo
    val description: String,

    /* Store filename upon d/load.
    All null EXCEPT one (evCharge) */
    @ColumnInfo(name = COLUMN_NAME_FILE_NAME)
    val filename: String?,

    @ColumnInfo
    val webUrl: String,

    /* Also store feature count,
    though, not actually used */
    @ColumnInfo(name = COLUMN_NAME_X_COUNT)
    val xCount: Int
)