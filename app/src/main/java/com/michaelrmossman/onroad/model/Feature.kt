package com.michaelrmossman.onroad.model

import kotlinx.serialization.Serializable

@Serializable
data class Feature(

    val geometry: Geometry = Geometry.Polygon(),

    val id: Int = 0,

    val properties: Properties,

    val type: String = String()
)