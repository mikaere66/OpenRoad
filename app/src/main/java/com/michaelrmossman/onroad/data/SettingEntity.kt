package com.michaelrmossman.onroad.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.michaelrmossman.onroad.database.COLUMN_NAME_SETTING
import com.michaelrmossman.onroad.database.COLUMN_NAME_SETTING_ID
import com.michaelrmossman.onroad.database.SETTING_DISABLE_POPUPS
import com.michaelrmossman.onroad.database.SETTING_FILTER_EVS_BY
import com.michaelrmossman.onroad.database.SETTING_FILTER_MON_BY
import com.michaelrmossman.onroad.database.SETTING_FILTER_RCA_BY
import com.michaelrmossman.onroad.database.SETTING_FILTER_URLS_BY
import com.michaelrmossman.onroad.database.SETTING_SATELLITE_VIEW
import com.michaelrmossman.onroad.database.SETTING_SPEED_G_COUNT
import com.michaelrmossman.onroad.database.SETTING_SPEED_Z_COUNT
import com.michaelrmossman.onroad.database.TABLE_NAME_SETTING

@Entity(tableName = TABLE_NAME_SETTING) // 8
data class SettingEntity(

    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = COLUMN_NAME_SETTING_ID)
    val settingId: String,

    @ColumnInfo(name = COLUMN_NAME_SETTING)
    val setting: Int
) {

    companion object {
        fun getSettings(): List<SettingEntity> {
            val settingIds = listOf(
                SETTING_DISABLE_POPUPS,
                SETTING_FILTER_EVS_BY,
                SETTING_FILTER_MON_BY,
                SETTING_FILTER_RCA_BY,
                SETTING_FILTER_URLS_BY,
                SETTING_SATELLITE_VIEW,
                SETTING_SPEED_G_COUNT,
                SETTING_SPEED_Z_COUNT
            )
            return settingIds.map { settingId ->
                SettingEntity(
                    settingId = settingId,
                    setting = 0
                )
            }
        }
    }
}