package com.michaelrmossman.onroad.network

import com.michaelrmossman.onroad.model.FeatureCollection

data class UrlResponse(

    val collection: FeatureCollection? = null,

    val filename: String? = null,

    val responseMessage: String? = null,

    val responseCode : Int = 0
)