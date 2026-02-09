package com.michaelrmossman.onroad.objects

import kotlinx.serialization.Serializable

@Serializable
data class SpeedReason( // 20, incl. null

    val reasonName: String?, // 35 = null

    val reasonCited: Int
)