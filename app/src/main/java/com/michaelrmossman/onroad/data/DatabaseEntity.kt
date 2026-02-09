package com.michaelrmossman.onroad.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.michaelrmossman.onroad.database.COLUMN_NAME_ITEM_ID
import com.michaelrmossman.onroad.database.COLUMN_NAME_DB_PATH
import com.michaelrmossman.onroad.database.TABLE_NAME_DATABASE
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = TABLE_NAME_DATABASE) // 1
data class DatabaseEntity(

    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = COLUMN_NAME_ITEM_ID)
    val id: Int,

    @ColumnInfo(name = COLUMN_NAME_DB_PATH)
    val path: String
)