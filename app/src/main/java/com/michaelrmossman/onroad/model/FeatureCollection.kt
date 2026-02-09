package com.michaelrmossman.onroad.model

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

@Serializable
data class FeatureCollection(

    /* Common (all) */
    val crs: Crs = Crs(),
    val features: List<Feature> = emptyList(),
    val type: String = String(),

    /* RCA Restrict */
    val name: String = String(),

    /* Json message */
    val created: String = String(),
    val message: String = String(),
    val modified: String = String(),
    val progressInPercent: Int = 0,
    val recordCount: Int = 0,
    val status: String = String()
)