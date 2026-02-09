package com.michaelrmossman.onroad.model

import kotlinx.serialization.Serializable

@Serializable
data class Crs(

    val properties: CrsProperties = CrsProperties(),

    val type: String = String()
)