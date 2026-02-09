package com.michaelrmossman.onroad.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.michaelrmossman.onroad.database.COLUMN_NAME_GLOBAL_ID
import com.michaelrmossman.onroad.database.COLUMN_NAME_LATITUDE
import com.michaelrmossman.onroad.database.COLUMN_NAME_LONGITUDE
import com.michaelrmossman.onroad.database.COLUMN_NAME_MULTI_POLY
import com.michaelrmossman.onroad.database.COLUMN_NAME_POLY_INDEX
import com.michaelrmossman.onroad.database.COLUMN_NAME_ITEM_ID
import com.michaelrmossman.onroad.database.TABLE_NAME_COORDINATE

@Entity(tableName = TABLE_NAME_COORDINATE) // 27,310,486
data class CoordinatesEntity(

    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = COLUMN_NAME_ITEM_ID)
    val id: Int,

    @ColumnInfo(name = COLUMN_NAME_GLOBAL_ID)
    val globalId: String,

    @ColumnInfo(name = COLUMN_NAME_MULTI_POLY)
    val multiPoly: Boolean,

    @ColumnInfo(name = COLUMN_NAME_POLY_INDEX)
    val polyIndex: Int,

    @ColumnInfo(name = COLUMN_NAME_LATITUDE)
    val latitude: Double,

    @ColumnInfo(name = COLUMN_NAME_LONGITUDE)
    val longitude: Double
)