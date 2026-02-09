package com.michaelrmossman.onroad.state

import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.data.SpeedNameEntity
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.objects.SpeedReason
import java.io.File
import kotlinx.serialization.Serializable

@Serializable
data class DataSetListState(

    val dataset : DataSetEntity? = null,

    val datasets: List<DataSetEntity> = emptyList(),

    val evCities: List<String> = emptyList(),

    val feature : Feature? = null, // TODO
    val features: List<Feature> = emptyList(),
    val featTemp: List<Feature> = emptyList(),

    val locales : List<String> = emptyList(),

    val message : String? = null,

    val rcaDists: List<String> = emptyList(),
    val rcaTotal: Int = 0,

    val reasons : List<SpeedReason> = emptyList(),
    val speedIds: List<String> = emptyList(),
    val spNames : List<SpeedNameEntity> = emptyList(),
    val spName  : String? = null,
    val spReason: String? = null,

    val uiState : DataSetUiState = DataSetUiState.Loading
)