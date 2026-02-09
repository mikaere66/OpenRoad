package com.michaelrmossman.onroad.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.michaelrmossman.onroad.database.COLUMN_NAME_ITEM_ID
import com.michaelrmossman.onroad.database.COLUMN_NAME_SP_R_NAME
import com.michaelrmossman.onroad.database.TABLE_NAME_SPEED_NAME
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = TABLE_NAME_SPEED_NAME) // 68
data class SpeedNameEntity(

    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = COLUMN_NAME_ITEM_ID)
    val id: Int,

    @ColumnInfo
    val gridIndex: Int,

    @ColumnInfo(name = COLUMN_NAME_SP_R_NAME)
    val rcaZoneReferenceName: String,

    @ColumnInfo
    val zonesIncluded: Int
)