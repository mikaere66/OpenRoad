package com.michaelrmossman.onroad.objects

data class SpeedZoneKt(

    /* Added by SQLite query ... refer
       DbHelpers.getSpeedZoneQuery */
    val rcaZoneReferenceIndex: Int,

    val globalId: String,
    val speedLimitZoneGeometryCertId: String,
    val speedLimitZoneId: String,
    val rcaZoneReferenceId: String,
    val rcaZoneReferenceName: String,
    val legalReference: String?,
    val legalInstrumentTitle: String?,
    val legalInstrumentURL: String?,
    val speedManagementPlanName: String?,
    val speedManagementPlanURL: String?,
    val speedCategoryName: String?,
    val speedLimitZoneValue: Int,
    val speedLimitZoneMaxValue: String?,
    val speedLimitZoneMinValue: String?,
    val speedLimitZoneVariableSpeed: String?,
    val speedLimitZoneReasonName: String?,
    val speedLimitZoneStructureTypeName: String?,
    val speedLimitZoneLanePurposeName: String?,
    val speedLimitZoneSeasonalRecur: Boolean?,
    val speedLimitZoneDesc: String?,
    val speedLimitZoneStartDate: String?,
    val speedLimitZoneEndDate: String?,
    val whenEffective: String?,
    val whenIneffective: String?,
    val separateLaneSpeeds: String?,
    val speedLimitZoneVarPrdDesc: String?,
    val shapeArea: Double?,
    val shapeLength: Double?,
    val speedLimitZoneName: String
)