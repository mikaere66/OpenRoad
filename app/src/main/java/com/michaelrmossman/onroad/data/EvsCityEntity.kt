package com.michaelrmossman.onroad.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.michaelrmossman.onroad.database.COLUMN_NAME_EVS_CITY
import com.michaelrmossman.onroad.database.COLUMN_NAME_ITEM_ID
import com.michaelrmossman.onroad.database.TABLE_NAME_EVS_CITY

@Entity(tableName = TABLE_NAME_EVS_CITY) // 5
data class EvsCityEntity(

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = COLUMN_NAME_ITEM_ID)
    val id: Int,

    @ColumnInfo(name = COLUMN_NAME_EVS_CITY)
    val evsCity: String,

    @ColumnInfo
    val townQty: Int
)