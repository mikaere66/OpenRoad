package com.michaelrmossman.onroad.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.michaelrmossman.onroad.database.COLUMN_NAME_ITEM_ID
import com.michaelrmossman.onroad.database.COLUMN_NAME_REGION
import com.michaelrmossman.onroad.database.TABLE_NAME_REGION

@Entity(tableName = TABLE_NAME_REGION) // 14
data class RegionEntity(

    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = COLUMN_NAME_ITEM_ID)
    val id: Int,

    @ColumnInfo(name = COLUMN_NAME_REGION)
    val region: String
)