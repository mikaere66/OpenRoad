package com.michaelrmossman.onroad.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.michaelrmossman.onroad.database.COLUMN_NAME_EVS_CITY
import com.michaelrmossman.onroad.database.COLUMN_NAME_EVS_TOWN
import com.michaelrmossman.onroad.database.TABLE_NAME_EVS_TOWN

@Entity(tableName = TABLE_NAME_EVS_TOWN) // 22
data class EvsTownEntity(

    /* Note that columns in actual database appear in
       reverse order, i.e. city comes before town */

    @ColumnInfo(name = COLUMN_NAME_EVS_CITY)
    val evsCity: String,

    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = COLUMN_NAME_EVS_TOWN)
    val evsTown: String
)