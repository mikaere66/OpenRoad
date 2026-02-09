package com.michaelrmossman.onroad.ui.datasets

import android.app.Application
import android.util.Log
import androidx.compose.foundation.lazy.LazyListState
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.michaelrmossman.onroad.OnRoadApplication
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.data.DataSetRepository
import com.michaelrmossman.onroad.data.NetworkRepository
import com.michaelrmossman.onroad.data.RcaNameEntity
import com.michaelrmossman.onroad.data.SettingRepository
import com.michaelrmossman.onroad.database.SETTING_FILTER_EVS_BY
import com.michaelrmossman.onroad.database.SETTING_FILTER_MON_BY
import com.michaelrmossman.onroad.database.SETTING_FILTER_RCA_BY
import com.michaelrmossman.onroad.database.SETTING_FILTER_URLS_BY
import com.michaelrmossman.onroad.enum.DataSetType
import com.michaelrmossman.onroad.enum.FilterByType
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.network.UrlResponse
import com.michaelrmossman.onroad.state.DataSetListState
import com.michaelrmossman.onroad.util.FeatureCollectionDataSerializer
import com.michaelrmossman.onroad.util.TextUtils.fromEndComparator
import com.michaelrmossman.onroad.util.toFeatures
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException

class DataSetViewModel(
    private val onRoadApplication: Application,
    private val datasetSelection : DataSetEntity?,
    private val existingListState: DataSetListState?,
    private val datasetRepository: DataSetRepository,
    private val networkRepository: NetworkRepository,
    private val settingRepository: SettingRepository
) : AndroidViewModel(onRoadApplication) {

    val datasetLazyListState = LazyListState()

    val datasetListState: StateFlow<DataSetListState>
        get() = datasetRepository.datasetListState

    val rcaNames: LiveData<List<RcaNameEntity>> =
        datasetRepository.rcaNames.asLiveData()

    fun getSpeedZoneCoordinates(feature: Feature) {
        feature.properties.globalId?.let { id ->
            // Log.d(TAG,id)
            viewModelScope.launch {
                when (datasetRepository.getCoordsCountByGlobalId(id)) {
                    0 -> datasetRepository.getCoordsFromExternalDb(
                        feature = feature
                    )
                    else -> datasetRepository.getCoordsFromInternalDb(
                        feature = feature
                    )
                }
            }
        }
    }

    fun getFeatureCollection(
        dataset: DataSetEntity,
        updateDataset: Boolean = false
    ) {
        /* Only relevant to user action "Update list from Cloud"
           from either DataSetMapScreen or FeatureListScreen */
        if (updateDataset) {
            resetListState(dataset,true)
        }

        viewModelScope.launch {
            val callback: (UrlResponse) -> Unit = { response ->
                val collection = response.collection
                when (val resultCode = response.responseCode) {
                    200 -> when (collection) {
                        null -> updateEmptyDataSet()
                        else -> updateDataSetList(
                            dataset = dataset,
                            features = collection.features,
                            filename = response.filename
                        )
                    }
                    202 -> updateUiState(
                        /* e.g. Up to date download file is being
                           generated. Please check back later */
                        message = collection?.message,
                        resultCode = resultCode
                    )
                    else -> updateUiState(
                        message = response.responseMessage,
                        resultCode = resultCode
                    )
                }
            }

            try {
                networkRepository.getFeatureCollection(
                    callback = callback,
                    context = onRoadApplication.applicationContext,
                    dataUrl = dataset.dataUrl,
                    dbFilename = dataset.filename
                )

            } catch (exception: IOException) {
                datasetRepository.setStateError()
                Log.d(TAG,exception.toString())
            }
        }
    }

    fun getFeaturesFromDb() {
        viewModelScope.launch {
            datasetSelection?.let { dataset ->
                val speedZones =
                    datasetRepository.getSpeedZonesByRcaAndReason()
                // Log.d(TAG,speedZones.size.toString())
                updateDataSetList(
                    dataset = dataset,
                    features = speedZones.toFeatures()
                )
            }
        }
    }

    init {
        viewModelScope.launch {
            when (existingListState) {
                null -> {
                    datasetRepository.setStateInit()
                    datasetSelection?.let { dataset ->
                        setCurrentDataSet(dataset)
                    }
                }
                else -> {
                    datasetRepository.setStateExisting(
                        existingListState = existingListState
                    )
                    /* getFeaturesFromDb() called
                       from SpeedZoneListScreen */
                }
            }
        }
    }

    fun resetListState(
        dataset: DataSetEntity,
        updateDataset: Boolean
    ) = datasetRepository.resetListState(
        dataset = dataset,
        updateDataset = updateDataset
    )

    fun resetUiState() = datasetRepository.resetUiState()

    fun setCurrentDataSet(dataset: DataSetEntity) {
        resetListState(
            dataset = dataset,
            updateDataset = (dataset.xCount == 0)
        )
        when (DataSetType.valueOf(dataset.dataType)) {
            DataSetType.EventUrls,
            DataSetType.SpeedZone -> return // Just for safety
            else -> {
                val context = onRoadApplication.applicationContext
                when (
                    dataset.filename != null
                    &&
                    File(context.filesDir,dataset.filename).exists()
                    &&
                    File(context.filesDir,dataset.filename).length() > 0
                ) {
                    true -> {
                        val serializer =
                            FeatureCollectionDataSerializer(context)
                        serializer.deserializeFeatureCollectionFromFile(
                            filename = dataset.filename
                        )?.let { collection ->
                            updateDataSetList(
                                dataset = dataset,
                                features = collection.features
                            )
                        }
                        ?: getFeatureCollection(dataset)
                    }
                    else -> getFeatureCollection(dataset)
                }
            }
        }
    }

    fun setCurrentSpeedName(speedName: String, update: Boolean) {
        viewModelScope.launch {
            datasetRepository.setCurrentSpeedName(speedName, update)
        }
    }

    fun setCurrentSpeedReason(speedReason: String?) =
        datasetRepository.setCurrentSpeedReason(speedReason)

    fun setFilterListBy(
        filterByType: FilterByType,
        filterListBy: Int
    ) {
        viewModelScope.launch {
            if (settingRepository.saveSetting(
                settingId = when (filterByType) {
                    FilterByType.EvCharging -> SETTING_FILTER_EVS_BY
                    FilterByType.RcaBridgeRest -> SETTING_FILTER_RCA_BY
                    FilterByType.TrafficSite -> SETTING_FILTER_MON_BY
                },
                setting = filterListBy
            ) > 0) {
                datasetRepository.setFilterListBy(
                    filterByType = filterByType,
                    filterListBy = filterListBy
                )
            }
        }
    }

    fun setFilterUrlsBy(
        filterUrlsBy: Int
    ) {
        viewModelScope.launch {
            if (settingRepository.saveSetting(
                settingId = SETTING_FILTER_URLS_BY,
                setting = filterUrlsBy
            ) > 0) {
                datasetRepository.setFilterUrlsBy(
                    filterUrlsBy = filterUrlsBy
                )
            }
        }
    }

    fun setRcaTotal() {
        viewModelScope.launch {
            datasetRepository.setRcaTotal()
        }
    }

    val settingDisablePopups =
        settingRepository.settingDisablePopups.asLiveData()
    val settingFilterEvsBy =
        settingRepository.settingFilterEvsBy.asLiveData()
    val settingFilterMonBy =
        settingRepository.settingFilterMonBy.asLiveData()
    val settingFilterRcaBy =
        settingRepository.settingFilterRcaBy.asLiveData()
    val settingFilterUrlsBy = /* Note different repo */
        datasetRepository.settingFilterUrlsBy.asLiveData()
    val settingSatelliteView =
        settingRepository.settingSatelliteView.asLiveData()

    private fun updateDataSetList( // 200 result code: success
        dataset: DataSetEntity,
        features: List<Feature>,
        filename: String? = null
    ) {
        viewModelScope.launch {
            val featuresTemp: List<Feature>
            val filteredList = when (DataSetType.valueOf(dataset.dataType)) {
                DataSetType.EvCharging,
                DataSetType.RcaBridgeRest,
                DataSetType.TrafficSite -> {
                    val filterListBy = settingRepository.getSettingById(
                        settingId = when (
                            FilterByType.valueOf(dataset.dataType)
                        ) {
                            FilterByType.EvCharging -> SETTING_FILTER_EVS_BY
                            FilterByType.RcaBridgeRest -> SETTING_FILTER_RCA_BY
                            FilterByType.TrafficSite -> SETTING_FILTER_MON_BY
                        }
                    )
                    when (filterListBy) {
                        0 -> {
                            featuresTemp = emptyList()
                            features
                        }
                        else -> {
                            featuresTemp = features
                            when (FilterByType.valueOf(dataset.dataType)) {
                                FilterByType.EvCharging -> {
                                    datasetRepository.getFilteredEvsList(
                                        filterListBy = filterListBy,
                                        workingList = features
                                    )
                                }
                                FilterByType.RcaBridgeRest -> {
                                    datasetRepository.getFilteredRcaList(
                                        filterListBy = filterListBy,
                                        workingList = features
                                    )
                                }
                                FilterByType.TrafficSite -> {
                                    datasetRepository.getFilteredMonList(
                                        filterListBy = filterListBy,
                                        workingList = features
                                    )
                                }
                            }
                        }
                    }
                }
                DataSetType.RcaProgIncl -> {
                    featuresTemp = emptyList()
                    /* There is ONE duplicate tlaName (Napier
                       City), which does NOT have a tlaId */
                    features.filter { feature ->
                        feature.properties.tlaId != null
                    }
                }
                else -> {
                    featuresTemp = emptyList()
                    features
                }
            }

            val sortedList = when (
                DataSetType.valueOf(dataset.dataType)
            ) {
                DataSetType.EvCharging -> {
                    filteredList.sortedWith(fromEndComparator)
                }
                DataSetType.RcaProgIncl -> {
                    filteredList.sortedBy { feature ->
                        /* Auckland International Airport has tlaId
                           of "999", so we'll cheat just a little &
                           place it directly after Auckland City */
                        feature.properties.tlaId?.replace(
                            "999","07a"
                        )
                    }
                }
                else -> filteredList // Unsorted, but filtered
            }

            datasetRepository.setStateSuccess(
                features = sortedList,
                featTemp = featuresTemp,
            )

            /* Update qty for items in each RCA district.
               Do this EVERY time dataset is updated! */
            if (
                DataSetType.valueOf(dataset.dataType)
                ==
                DataSetType.RcaBridgeRest
            ) {
                val rcaNamesWithQuantities = mutableListOf<RcaNameEntity>()
                datasetRepository.getAllRcaNames().forEach { rcaName ->
                    rcaNamesWithQuantities.add(
                        rcaName.copy(
                            districtQty = datasetRepository.getFilteredRcaList(
                                filterListBy = rcaName.id,
                                workingList = features
                            ).size
                        )
                    )
                }
                datasetRepository.updateRcaNameQuantities(
                    districts = rcaNamesWithQuantities
                )
            }

            /* Update database with new filename;
               also, current state's dataset */
            when (filename) {
                null -> datasetRepository.setDataSetCountOnly(
                    datasetId = dataset.id,
                    xCount = features.size
                )
                else -> datasetRepository.setDataSetFilename(
                    datasetId = dataset.id,
                    filename = filename,
                    xCount = features.size
                )
            }
        }
    }

    private fun updateEmptyDataSet() { // 200, but empty file
        datasetRepository.setStateEmpty()
    }

    private fun updateUiState( // non-200 result code (error)
        message: String?,
        resultCode: Int
    ) {
        datasetRepository.setStateUi(
            message = message,
            resultCode = resultCode
        )
    }

    companion object {
        const val TAG = "DataSetViewModel"
    }

    class Factory(
        private val dataset: DataSetEntity? = null,
        private val listState: DataSetListState? = null
    ) : ViewModelProvider.Factory {
        val application = OnRoadApplication.Companion.instance
        val datasetRepository = application.container.datasetRepository
        val networkRepository = application.container.networkRepository
        val settingRepository = application.container.settingRepository
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DataSetViewModel(
                application,
                dataset, listState,
                datasetRepository,
                networkRepository,
                settingRepository
            ) as T
        }
    }
}