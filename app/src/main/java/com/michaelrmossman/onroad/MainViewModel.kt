package com.michaelrmossman.onroad

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.michaelrmossman.onroad.data.DataSetRepository
import kotlinx.coroutines.async

/* Only used in MainActivity */
class MainViewModel(
    private val datasetRepository: DataSetRepository
) : ViewModel() {

    suspend fun getDatabasePath(): String? {
        return datasetRepository.getDatabasePath()
    }

    suspend fun upsertDatabasePath(path: String): Long {
        val result = viewModelScope.async {
            datasetRepository.upsertDatabasePath(path)
        }
        val rowId = result.await()
        Log.d(TAG,"$path ($rowId)")
        return rowId
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = OnRoadApplication.Companion.instance
                val datasetRepository =
                    application.container.datasetRepository
                MainViewModel(datasetRepository)
            }
        }
        private const val TAG = "MainViewModel"
    }

}