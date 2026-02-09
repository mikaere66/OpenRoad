package com.michaelrmossman.onroad.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.michaelrmossman.onroad.database.COLUMN_NAME_ITEM_ID
import com.michaelrmossman.onroad.database.COLUMN_NAME_RCA_NAME
import com.michaelrmossman.onroad.database.TABLE_NAME_RCA_NAME

@Entity(tableName = TABLE_NAME_RCA_NAME) // 62
data class RcaNameEntity(

    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = COLUMN_NAME_ITEM_ID)
    val id: Int,

    @ColumnInfo(name = COLUMN_NAME_RCA_NAME)
    val rcaName: String,

    @ColumnInfo
    val districtQty: Int,

    @ColumnInfo
    val eventsUrl: String,

    /* Suggestions/tips regarding above URL */
    @ColumnInfo
    val eventXyz: String?,

    @ColumnInfo
    val gridIndex: Int
)