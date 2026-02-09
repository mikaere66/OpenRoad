package com.michaelrmossman.onroad.navigation

import androidx.navigation3.runtime.NavKey
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.data.SpeedNameEntity
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.objects.SpeedReason
import com.michaelrmossman.onroad.state.DataSetListState
import kotlinx.serialization.Serializable

sealed interface CurrentScreen: NavKey {

    @Serializable
    data object AppSettings: CurrentScreen

    @Serializable
    data object DataSetList: CurrentScreen

    @Serializable
    data class DataSetMap(
        val dataset: DataSetEntity,
        val directFromHomeScreen: Boolean
    ) : CurrentScreen

    @Serializable
    data class EventUrlList(
        val dataset: DataSetEntity
    ) : CurrentScreen

    @Serializable
    data class FeatureList(
        val dataset: DataSetEntity
    ) : CurrentScreen

    @Serializable
    data class FeatureDetails(
        val dataset: DataSetEntity,
        val datasetListState: DataSetListState,
        val initialPage: Int
    ) : CurrentScreen

    @Serializable
    data class SpeedReasonList(
        val dataset: DataSetEntity,
        val datasetListState: DataSetListState,
        val speedName: SpeedNameEntity
    ) : CurrentScreen

    @Serializable
    data class SpeedNameList(
        val dataset: DataSetEntity
    ) : CurrentScreen

    @Serializable
    data class SpeedZoneList(
        val dataset: DataSetEntity,
        val datasetListState: DataSetListState,
        val speedReason: SpeedReason
    ) : CurrentScreen

    @Serializable
    data class SpeedZoneMap(
        val dataset: DataSetEntity,
        val datasetListState: DataSetListState,
        val feature: Feature
    ) : CurrentScreen
}