package com.michaelrmossman.onroad.data

import android.widget.Toast
import com.michaelrmossman.onroad.OnRoadApplication.Companion.instance
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.database.CityTownDao
import com.michaelrmossman.onroad.database.DataSetDao
import com.michaelrmossman.onroad.database.DbHelpers.getCoordinatesFromExternalDb
import com.michaelrmossman.onroad.database.DbHelpers.getSpeedCoordsQuery
import com.michaelrmossman.onroad.database.DbHelpers.getSpeedReasonQuery
import com.michaelrmossman.onroad.database.DbHelpers.getGlobalIdsByLatLng
import com.michaelrmossman.onroad.database.DbHelpers.getSpeedZoneQuery
import com.michaelrmossman.onroad.database.RcaDao
import com.michaelrmossman.onroad.database.RegionDao
import com.michaelrmossman.onroad.database.SETTING_FILTER_URLS_BY
import com.michaelrmossman.onroad.database.SETTING_SPEED_Z_COUNT
import com.michaelrmossman.onroad.database.SettingDao
import com.michaelrmossman.onroad.database.SpeedZoneDao
import com.michaelrmossman.onroad.enum.DataSetType
import com.michaelrmossman.onroad.enum.FilterByType
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.objects.SpeedReason
import com.michaelrmossman.onroad.objects.SpeedZoneKt
import com.michaelrmossman.onroad.state.DataSetListState
import com.michaelrmossman.onroad.state.DataSetUiState
import com.michaelrmossman.onroad.util.DEBUG_SHOW_ONLY_CHRISTCHURCH
import com.michaelrmossman.onroad.util.EVS_EXCLUDE_CITY
import com.michaelrmossman.onroad.util.EVS_EXCLUDE_TOWN_1
import com.michaelrmossman.onroad.util.EVS_EXCLUDE_TOWN_2
import com.michaelrmossman.onroad.util.DEBUG_TEST_LATITUDE
import com.michaelrmossman.onroad.util.DEBUG_TEST_LONGITUDE
import com.michaelrmossman.onroad.util.actualPath
import com.michaelrmossman.onroad.util.removeAllPrefix
import com.michaelrmossman.onroad.util.toGeometry
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update

class DataSetRepository(
    private val cityTownDao : CityTownDao,
    private val datasetDao  : DataSetDao,
    private val rcaDao      : RcaDao,
    private val regionDao   : RegionDao,
    private val settingDao  : SettingDao,
    private val speedZoneDao: SpeedZoneDao
) {
    /* Flow and StateFlow */
    private val _datasetListState by lazy {
        MutableStateFlow(DataSetListState())
    }
    val datasetListState: StateFlow<DataSetListState>
        get() = _datasetListState

    private val _settingFilterUrlsBy = MutableStateFlow(
        settingDao.getSettingByIdFlow(
            settingId = SETTING_FILTER_URLS_BY
        )
    )
    val settingFilterUrlsBy: Flow<Int>
        get() = _settingFilterUrlsBy.value
    fun setFilterUrlsBy(filterUrlsBy: Int) {
        _settingFilterUrlsBy.value = flowOf(filterUrlsBy)
    }
    /* End Flow */

    suspend fun clearSpeedZoneCoords(): Int =
        speedZoneDao.clearSpeedZoneCoords()

    private suspend fun getAllDataSets(): List<DataSetEntity> =
        datasetDao.getAllDataSets()

    suspend fun getAllRcaNames(): List<RcaNameEntity> =
        rcaDao.getAllRcaNames()

    private suspend fun getAllDistrictNames(): List<String> {
        val districts = rcaDao.getAllRcaNames()
        val districtQuantities = when (
            /* i.e. the FIRST time viewing RcaBridgeRest list */
            districts.any { district -> district.districtQty == 0 }
        ) {
            true -> districts.map { district ->
                getFilteredRcaList(
                    filterListBy = district.id,
                    workingList = datasetListState.value.features
                ).size
            }
            else -> districts.map { district ->
                district.districtQty
            }
        }
        val districtNames = districts.mapIndexed { index, district ->
            String.format(
                instance.resources.getString(
                    R.string.district_list_item
                ),
                district.rcaName,
                districtQuantities[index]
            )
        }.toMutableList()
        districtNames.add(
            0,
            instance.resources.getString(
                R.string.filter_rca_show_all
            )
        )
        return districtNames
    }

    private suspend fun getAllEvCities(): List<String> {
        val evCities = cityTownDao.getAllCities()
        val allEvCities = evCities.map { city ->
            instance.resources.getString(
                R.string.filter_ev_city_name,
                city.evsCity,
                city.townQty
            )
        }.toMutableList()
        /* Add "Show all" to start of list */
        allEvCities.add(
            0,
            instance.resources.getString(
                R.string.filter_ev_show_all
            )
        )
        /* Add "Other ..." to end of list */
        allEvCities.add(
            instance.resources.getString(
                R.string.filter_ev_other_towns
            )
        )
        return allEvCities
    }

    suspend fun getAllEvCityNames(): List<String> =
        cityTownDao.getAllCityNames()

    private suspend fun getAllRegionNames(): List<String> {
        val regions = regionDao.getAllRegionNames()
        val regionNames = regions.toMutableList()
        regionNames.add(
            0,
            instance.resources.getString(
                R.string.filter_mon_show_all
            )
        )
        return regionNames
    }

    suspend fun getAllSpeedZoneNames(): List<SpeedNameEntity> =
        speedZoneDao.getSpeedZoneNames()

    suspend fun getAllSpeedZoneReasons(
        speedName: String
    ) : List<SpeedReason> = speedZoneDao.getSpeedZoneReasons(
        getSpeedReasonQuery(speedName.removeAllPrefix())
    )

    suspend fun setRcaZoneNameByGlobalId( // TODO
        latitude: String, longitude: String
    ) {
        _datasetListState.update { currentState ->
            currentState.copy(
                uiState = DataSetUiState.Loading
            )
        }
        val globalIds = getSpeedZoneIdsByLatLng(
            latitude  = latitude, // "$DEBUG_TEST_LATITUDE%",
            longitude = longitude // "$DEBUG_TEST_LONGITUDE%"
        )
        _datasetListState.update { currentState ->
            currentState.copy(
                speedIds = globalIds,
                spNames  = getSpeedZoneNamesByRcaNames(
                    globalIds = globalIds
                )
            )
        }
    }

    suspend fun getSpeedZoneNamesByRcaNames( // TODO
        globalIds: List<String>
    ) : List<SpeedNameEntity> {
        // android.util.Log.d("HEY", globalIds.size.toString())
        val rcaNames = mutableSetOf<String>()
        globalIds.forEach { globalId ->
            rcaNames.add(
                speedZoneDao.getRcaZoneNameByGlobalId(globalId)
            )
        }
        val spNames = mutableListOf<SpeedNameEntity>()
        rcaNames.forEach { rcaName ->
            spNames.addAll(
                speedZoneDao.getSpeedZoneNamesByRcaName(rcaName)
            )
        }
        return spNames
    }

    suspend fun getCoordsCountByGlobalId(globalId: String): Int =
        speedZoneDao.getCoordsCountByObjectId(
            getSpeedCoordsQuery(globalId,true)
        )

    suspend fun getCoordsFromExternalDb(feature: Feature) {
        when (val path = getDatabasePath()) {
            null -> showNoCoordsMessage(false)
            else -> when (val globalId = feature.properties.globalId) {
                null -> showNoCoordsMessage(true)
                else -> {
                    _datasetListState.update { currentState ->
                        currentState.copy(
                            uiState = DataSetUiState.Downloading
                        )
                    }
                    val coordsCount = settingDao.getSettingById(
                        settingId = SETTING_SPEED_Z_COUNT
                    )
                    when (getCoordinatesFromExternalDb(
                        dataFullPath = path,
                        globalId = globalId,
                        /* settingDao only required if coordsCount
                           hasn't ALREADY been saved as setting */
                        settingDao = when (coordsCount) {
                            0 -> settingDao
                            else -> null
                        },
                        speedZoneDao = speedZoneDao
                    )) {
                        true -> {
                            getCoordsFromInternalDb(feature)
                            return
                        }
                        else -> showNoCoordsMessage(false)
                    }
                }
            }
        }
        _datasetListState.update { currentState ->
            currentState.copy(
                uiState = DataSetUiState.Error
            )
        }
    }

    suspend fun getCoordsFromInternalDb(feature: Feature) {
        when (val globalId = feature.properties.globalId) {
            null -> showNoCoordsMessage(true)
            else -> when (getCoordsCountByGlobalId(globalId)) {
                0 -> {
                    _datasetListState.update { currentState ->
                        currentState.copy(
                            uiState = DataSetUiState.Error
                        )
                    }
                    showNoCoordsMessage(true)
                }
                else -> {
                    _datasetListState.update { currentState ->
                        currentState.copy(
                            uiState = DataSetUiState.Loading
                        )
                    }
                    val coordinates: List<CoordinatesEntity> =
                        speedZoneDao.getCoordsFromInternalDb(
                            getSpeedCoordsQuery(globalId,false)
                        )
                    _datasetListState.update { currentState ->
                        currentState.copy(
                            feature = feature.copy(
                                geometry = coordinates.toGeometry()
                            ),
                            uiState = DataSetUiState.Success
                        )
                    }
                }
            }
        }
    }

    suspend fun getDatabasePath(): String? {
        return when (speedZoneDao.getDatabaseCount()) {
            0    -> null
            else -> {
                val contentUri = speedZoneDao.getDatabasePath(id = 1)
                val dataFullPath = contentUri.actualPath()
                val databaseFile = File(dataFullPath)
                when (
                    databaseFile.exists() && databaseFile.length() > 0L
                ) {
                    true -> dataFullPath
                    else -> null
                }
            }
        }
    }

    suspend fun getSpeedZonesByRcaAndReason(): List<SpeedZoneKt> {
        return datasetListState.value.spName?.let { name ->
            speedZoneDao.getSpeedZonesByRcaAndReason(
                getSpeedZoneQuery(
                    speedName = name.removeAllPrefix(),
                    speedReason = datasetListState.value.spReason
                )
            )
        }?: emptyList()
    }

    suspend fun getDataSetById(id: Int): DataSetEntity =
        datasetDao.getDataSetById(id)

    suspend fun getEvCitiesWithTowns(id: Int): List<String> {
        val allCities = cityTownDao.getAllCityNames()
        val cities = when (id) {
            /* Note: all cities OR other (small)
               towns, returns ALL city names */
            allCities.lastIndex.plus(
                /* Allow for "all" and "other" labels. Written this way just
                   to match equivalent in dataSetViewModel.getFilteredList() */
                2
            ) , // Note comma
            0 -> allCities
            else -> cityTownDao.getCityNamesByItemId(id)
        }
        val citiesWithTowns = cities.toMutableList()
        cities.forEach { city ->
            citiesWithTowns.addAll(cityTownDao.getTownsByCity(city))
        }
        return citiesWithTowns
    }

    private fun getExcludeList(): List<String> =
        listOf(EVS_EXCLUDE_TOWN_1,EVS_EXCLUDE_TOWN_2)

    suspend fun getFilteredEvsList(
        filterListBy: Int,
        workingList: List<Feature>
    ) : List<Feature> {
        val allCities = getAllEvCityNames()
        val citiesWithTowns = getEvCitiesWithTowns(
            filterListBy
        )
        return when (filterListBy) {
            datasetListState.value.evCities.lastIndex -> {
                /* Exclude these cities/towns */
                workingList.filterNot { feature ->
                    citiesWithTowns.any { cityOrTown ->
                        feature.properties.address.contains(
                            cityOrTown
                        )
                    }
                }
            }
            else -> {
                val excludeList = when (
                    allCities[filterListBy.minus(
                        1 // Allow for "all" label
                    )]
                ) {
                    EVS_EXCLUDE_CITY -> getExcludeList()
                    else -> emptyList()
                }
                workingList.filter { feature ->
                    /* Include these cities/towns */
                    citiesWithTowns.any { cityOrTown ->
                        feature.properties.address.contains(
                            cityOrTown
                        )
                    }

                }.filter { feature ->
                    excludeList.none { excludeTown ->
                        feature.properties.address.contains(
                            excludeTown
                        )
                    }
                }
            }
        }
    }

    suspend fun getFilteredMonList(
        filterListBy: Int,
        workingList: List<Feature>
    ) : List<Feature> {
        val region = getRegionByItemId(
            id = filterListBy
        )
        return workingList.filter { feature ->
            feature.properties.region?.endsWith(
                region
            ) == true
        }
    }

    suspend fun getFilteredRcaList(
        filterListBy: Int,
        workingList: List<Feature>
    ) : List<Feature> {
        val rcaName = rcaDao.getRcaNameByItemId(
            id = filterListBy
        )
        return workingList.filter { feature ->
            feature.properties.rcaName == rcaName
        }
    }

    suspend fun getRegionByItemId(id: Int): String =
        regionDao.getRegionByItemId(id)

    suspend fun getSpeedCoordsCount(): Int =
        speedZoneDao.getSpeedCoordsCount()

    suspend fun getSpeedZoneCount(): Int =
        speedZoneDao.getSpeedZoneCount()

    suspend fun getSpeedZoneIdsByLatLng(
        latitude: String, longitude: String
    ) : List<String> {
        when (val path = getDatabasePath()) {
            null -> showNoCoordsMessage(false)
            else -> {
                getGlobalIdsByLatLng(
                    dataFullPath = path,
                    latitude = latitude,
                    longitude = longitude
                ).onSuccess { globalIds ->
                    return globalIds
                }
            }
        }
        return emptyList()
    }

//    suspend fun getSpeedZoneNameByGlobalId(id: String) =
//        speedZoneDao.getSpeedZoneNameByGlobalId(id)

    @OptIn(ExperimentalCoroutinesApi::class)
    val rcaNames: Flow<List<RcaNameEntity>> =
        _settingFilterUrlsBy.flatMapLatest { filterUrlsBy ->
            when (filterUrlsBy.first()) {
                0    -> rcaDao.getAllRcaNamesFlow()
                else -> rcaDao.getRcaNamesByGridIndex(
                    index = filterUrlsBy.first()
                )
            }
        }

    fun resetListState(
        dataset: DataSetEntity,
        updateDataset: Boolean
    ) {
        _datasetListState.update { currentState ->
            currentState.copy(
                dataset = dataset,
                feature = when (
                    DataSetType.valueOf(dataset.dataType)
                ) {
                    DataSetType.SpeedZone -> {
                        currentState.feature
                    }
                    else -> null
                },
                features = emptyList(),
                featTemp = emptyList(),
                message = null,
                /* spName | spReason NOT reset in this context */
                uiState = when (updateDataset) {
                    true -> DataSetUiState.Downloading
                    else -> DataSetUiState.Loading
                }
            )
        }
    }

    fun resetUiState() {
        _datasetListState.update { currentState ->
            currentState.copy(
                uiState = DataSetUiState.None
            )
        }
    }

    suspend fun setCurrentSpeedName(
        speedName: String, update: Boolean
    ) {
        _datasetListState.update { currentState ->
            currentState.copy(
                reasons = when (update) {
                    true -> getAllSpeedZoneReasons(speedName)
                    else -> currentState.reasons
                },
                spName = speedName
            )
        }
    }

    fun setCurrentSpeedReason(speedReason: String?) {
        _datasetListState.update { currentState ->
            currentState.copy(
                spReason = speedReason
            )
        }
    }

    suspend fun setDataSetCountOnly(
        datasetId: Int,
        xCount: Int
    ) : Int = datasetDao.setDataSetCountOnly(
        id = datasetId,
        xCount = xCount
    )

    suspend fun setDataSetFilename(
        datasetId: Int,
        filename: String,
        xCount: Int
    ) {
        if (datasetDao.setDataSetFilename(
            id = datasetId,
            filename = filename,
            xCount = xCount
        ) > 0) {
            _datasetListState.update { currentState ->
                currentState.copy(
                    datasets = currentState.datasets.map { dataset ->
                        when (val datasetId = dataset.id) {
                            dataset.id -> {
                                getDataSetById(id = datasetId)
                            }
                            else -> dataset
                        }
                    }
                )
            }
        }
    }

    suspend fun setFilterListBy(
        filterByType: FilterByType,
        filterListBy: Int
    ) {
        _datasetListState.update { currentState ->
            currentState.copy(
                features = when (filterListBy) {
                    /* Restore previous list */
                    0 -> currentState.featTemp
                    /* Filter by city / town */
                    else -> {
                        val workingList = when (
                            currentState.featTemp.isEmpty()
                        ) {
                            /* If not ALREADY filtered,
                               filter the full list */
                            true -> currentState.features
                            /* Else, filter temp list */
                            else -> currentState.featTemp
                        }
                        when (filterByType) {
                            FilterByType.EvCharging -> {
                                getFilteredEvsList(
                                    filterListBy = filterListBy,
                                    workingList = workingList
                                )
                            }
                            FilterByType.RcaBridgeRest -> {
                                getFilteredRcaList(
                                    filterListBy = filterListBy,
                                    workingList = workingList
                                )
                            }
                            FilterByType.TrafficSite -> {
                                getFilteredMonList(
                                    filterListBy = filterListBy,
                                    workingList = workingList
                                )
                            }
                        }
                    }
                },
                featTemp = when (filterListBy) {
                    /* Clear previous backup */
                    0 -> emptyList()
                    else -> when (
                        currentState.featTemp.isEmpty()
                    ) {
                        /* Back up the full list */
                        true -> currentState.features
                        /* Keep current full list */
                        else -> currentState.featTemp
                    }
                }
            )
        }
    }

    suspend fun setRcaTotal() {
        _datasetListState.update { currentState ->
            currentState.copy(
                rcaTotal = rcaDao.getRcaTotal()
            )
        }
    }

    fun setStateEmpty() {
        _datasetListState.update { currentState ->
            currentState.copy(
                uiState = DataSetUiState.Invalid
            )
        }
    }

    fun setStateError() {
        _datasetListState.update { currentState ->
            currentState.copy(
                uiState = DataSetUiState.Error
            )
        }
    }

    fun setStateExisting(
        existingListState: DataSetListState
    ) {
        _datasetListState.update { currentState ->
            currentState.copy(
                datasets = existingListState.datasets,
                feature  = null,
                features = emptyList(), // Reset
                locales  = existingListState.locales,
                rcaDists = existingListState.rcaDists,
                reasons  = existingListState.reasons,
                spNames  = existingListState.spNames,
                spName   = existingListState.spName,
                spReason = existingListState.spReason
                /* spReason updated separately */
            )
        }
    }

    suspend fun setStateInit() {
        _datasetListState.update { currentState ->
            @Suppress(
                "KotlinConstantConditions", // Show only ChCh
                "RedundantSuppression"
            )
            currentState.copy(
                datasets = getAllDataSets(),
                evCities = getAllEvCities(),
                locales  = getAllRegionNames(),
                rcaDists = getAllDistrictNames(),
                spNames  = getAllSpeedZoneNames()
            )
        }
    }

    fun setStateUi(
        message: String?,
        resultCode: Int
    ) {
        message?.let { msg -> println(msg) }

        _datasetListState.update { currentState ->
            currentState.copy(
                message = message,
                uiState = when (resultCode) {
                    202  -> DataSetUiState.Unavailable
                    404  -> DataSetUiState.NotFound
                    else -> DataSetUiState.Error
                }
            )
        }
    }

    fun setStateSuccess(
        features: List<Feature>,
        featTemp: List<Feature>
    ) {
        _datasetListState.update { currentState ->
            currentState.copy(
                features = features,
                featTemp = featTemp,
                uiState = DataSetUiState.Success
            )
        }
    }

    private fun showNoCoordsMessage(dbExists: Boolean) {
        val message = instance.resources.getString(
            when (dbExists) {
                true -> R.string.db_location_empty
                else -> R.string.db_location_not_found
            }
        )
        Toast.makeText(
            instance,message,Toast.LENGTH_LONG
        ).show()
    }

    suspend fun updateRcaNameQuantities(
        districts: List<RcaNameEntity>
    ) {
        if (rcaDao.updateRcaNameQuantities(
            districts = districts
        ) > 0) {
            _datasetListState.update { currentState ->
                currentState.copy(
                    rcaDists = getAllDistrictNames()
                )
            }
        }
    }

    suspend fun upsertDatabasePath(path: String): Long {
        return speedZoneDao.upsertDatabasePath(
            DatabaseEntity(
                id = 1,
                path = path
            )
        )
    }
}