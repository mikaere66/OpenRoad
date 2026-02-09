package com.michaelrmossman.onroad.ui.settings

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.michaelrmossman.onroad.OnRoadApplication
import com.michaelrmossman.onroad.data.DataSetRepository
import com.michaelrmossman.onroad.data.SettingRepository
import com.michaelrmossman.onroad.database.SETTING_DISABLE_POPUPS
import com.michaelrmossman.onroad.database.SETTING_SATELLITE_VIEW
import com.michaelrmossman.onroad.database.SETTING_SPEED_G_COUNT
import com.michaelrmossman.onroad.database.SETTING_SPEED_Z_COUNT
import com.michaelrmossman.onroad.util.DEBUG_SHOW_ADDITIONAL_MESSAGES
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class SettingViewModel(
    private val datasetRepository: DataSetRepository,
    private val settingRepository: SettingRepository
) : ViewModel() {

    suspend fun getDatabasePath(): String? {
        val path = viewModelScope.async {
            datasetRepository.getDatabasePath()
        }
        return path.await()
    }

    suspend fun getExtCoordsCount(): Int {
        val count = viewModelScope.async {
            settingRepository.getSettingById(
                settingId = SETTING_SPEED_Z_COUNT
            )
        }
        return count.await()
    }

    suspend fun getExtIdsCount(): Int {
        val count = viewModelScope.async {
            settingRepository.getSettingById(
                settingId = SETTING_SPEED_G_COUNT
            )
        }
        return count.await()
    }

    suspend fun getIntCoordsCount(): Int {
        val count = viewModelScope.async {
            datasetRepository.getSpeedCoordsCount()
        }
        return count.await()
    }

    suspend fun getSpeedZoneCount(): Int {
        val count = viewModelScope.async {
            datasetRepository.getSpeedZoneCount()
        }
        return count.await()
    }

    /* Live Data */

    val settingDisablePopups: LiveData<Int> =
        settingRepository.settingDisablePopups.asLiveData()

    val settingSatelliteView: LiveData<Int> =
        settingRepository.settingSatelliteView.asLiveData()

    /* Restore Defaults */

    suspend fun clearSpeedZoneCoords(): Int {
        val result = viewModelScope.async {
            datasetRepository.clearSpeedZoneCoords()
        }
        return result.await()
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            val result = settingRepository.resetAllSettings()
            if (DEBUG_SHOW_ADDITIONAL_MESSAGES) {
                Log.d(TAG,"All settings ($result)")
            }
        }
    }

    fun resetSpeedZoneCount() {
        viewModelScope.launch {
            datasetRepository.upsertDatabasePath(String())
        }
        saveSetting(
            settingId = SETTING_SPEED_Z_COUNT,
            setting = 0
        )
    }

    /* Save Settings */

    fun saveSetting(settingId: String, setting: Int) {
        viewModelScope.launch {
            val result = settingRepository.saveSetting(
                settingId = settingId,
                setting   = setting
            )
            if (DEBUG_SHOW_ADDITIONAL_MESSAGES) {
                Log.d(TAG,"$settingId: $setting ($result)")
            }
        }
    }

    fun setDisablePopups(disable: Int) {
        saveSetting(SETTING_DISABLE_POPUPS, disable)
        settingRepository.setDisablePopups(disable)
    }

    fun setSatelliteView(satellite: Int) {
        saveSetting(SETTING_SATELLITE_VIEW, satellite)
        settingRepository.setSatelliteView(satellite)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = OnRoadApplication.Companion.instance
                val datasetRepository =
                    application.container.datasetRepository
                val settingRepository = application.container.settingRepository
                SettingViewModel(datasetRepository, settingRepository)
            }
        }
        private const val TAG = "SettingViewModel"
    }
}