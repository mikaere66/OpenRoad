package com.michaelrmossman.onroad.data

import com.michaelrmossman.onroad.database.SettingDao
import com.michaelrmossman.onroad.database.SETTING_DISABLE_POPUPS
import com.michaelrmossman.onroad.database.SETTING_FILTER_EVS_BY
import com.michaelrmossman.onroad.database.SETTING_FILTER_MON_BY
import com.michaelrmossman.onroad.database.SETTING_FILTER_RCA_BY
import com.michaelrmossman.onroad.database.SETTING_SATELLITE_VIEW
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

class SettingRepository(
    private val settingDao: SettingDao
) {

    suspend fun getSettingById(settingId: String): Int =
        settingDao.getSettingById(settingId)

    suspend fun resetAllSettings(): Int {
        val settings = SettingEntity.getSettings()
        val result = settingDao.updateSettings(settings)

        if (result == settings.size) {
            setDisablePopups(disable   = 0)
            setFilterEvsBy(filterEvsBy = 0)
            setFilterMonBy(filterMonBy = 0)
            setFilterRcaBy(filterRcaBy = 0)
            setSatelliteView(satellite = 0)
        }

        return result
    }

    suspend fun saveSetting(
        settingId: String, setting: Int
    ) : Int {
        val settingEntity = SettingEntity(
            settingId = settingId,
            setting = setting
        )
        return settingDao.updateSetting(settingEntity)
    }

    private val _settingDisablePopups = MutableStateFlow(
        settingDao.getSettingByIdFlow(
            settingId = SETTING_DISABLE_POPUPS
        )
    )
    val settingDisablePopups: Flow<Int>
        get() = _settingDisablePopups.value
    fun setDisablePopups(disable: Int) {
        _settingDisablePopups.value = flowOf(disable)
    }

    private val _settingFilterEvsBy = MutableStateFlow(
        settingDao.getSettingByIdFlow(
            settingId = SETTING_FILTER_EVS_BY
        )
    )
    val settingFilterEvsBy: Flow<Int>
        get() = _settingFilterEvsBy.value
    fun setFilterEvsBy(filterEvsBy: Int) {
        _settingFilterEvsBy.value = flowOf(filterEvsBy)
    }

    private val _settingFilterMonBy = MutableStateFlow(
        settingDao.getSettingByIdFlow(
            settingId = SETTING_FILTER_MON_BY
        )
    )
    val settingFilterMonBy: Flow<Int>
        get() = _settingFilterMonBy.value
    fun setFilterMonBy(filterMonBy: Int) {
        _settingFilterMonBy.value = flowOf(filterMonBy)
    }

    private val _settingFilterRcaBy = MutableStateFlow(
        settingDao.getSettingByIdFlow(
            settingId = SETTING_FILTER_RCA_BY
        )
    )
    val settingFilterRcaBy: Flow<Int>
        get() = _settingFilterRcaBy.value
    fun setFilterRcaBy(filterRcaBy: Int) {
        _settingFilterRcaBy.value = flowOf(filterRcaBy)
    }

    private val _settingSatelliteView = MutableStateFlow(
        settingDao.getSettingByIdFlow(
            settingId = SETTING_SATELLITE_VIEW
        )
    )
    val settingSatelliteView: Flow<Int>
        get() = _settingSatelliteView.value
    fun setSatelliteView(satellite: Int) {
        _settingSatelliteView.value = flowOf(satellite)
    }
}