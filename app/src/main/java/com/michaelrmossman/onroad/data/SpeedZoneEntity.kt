package com.michaelrmossman.onroad.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.michaelrmossman.onroad.database.COLUMN_NAME_GLOBAL_ID
import com.michaelrmossman.onroad.database.COLUMN_NAME_SP_R_NAME
import com.michaelrmossman.onroad.database.COLUMN_NAME_SP_Z_NAME
import com.michaelrmossman.onroad.database.TABLE_NAME_SPEED_ZONE

@Entity(tableName = TABLE_NAME_SPEED_ZONE) // 62,513
data class SpeedZoneEntity(

    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = COLUMN_NAME_GLOBAL_ID)
    val globalId: String,
    @ColumnInfo
    val speedLimitZoneGeometryCertId: String,
    @ColumnInfo
    val speedLimitZoneId: String,
    @ColumnInfo
    val rcaZoneReferenceId: String,
    @ColumnInfo(name = COLUMN_NAME_SP_R_NAME)
    val rcaZoneReferenceName: String,
    @ColumnInfo
    val legalReference: String?,
    @ColumnInfo
    val legalInstrumentTitle: String?,
    @ColumnInfo
    val legalInstrumentURL: String?,
    @ColumnInfo
    val speedManagementPlanName: String?,
    @ColumnInfo
    val speedManagementPlanURL: String?,
    @ColumnInfo
    val speedCategoryName: String?,
    @ColumnInfo
    val speedLimitZoneValue: Int,
    @ColumnInfo
    val speedLimitZoneMaxValue: String?,
    @ColumnInfo
    val speedLimitZoneMinValue: String?,
    @ColumnInfo
    val speedLimitZoneVariableSpeed: String?,
    @ColumnInfo
    val speedLimitZoneReasonName: String?,
    @ColumnInfo
    val speedLimitZoneStructureTypeName: String?,
    @ColumnInfo
    val speedLimitZoneLanePurposeName: String?,
    @ColumnInfo
    val speedLimitZoneSeasonalRecur: Boolean?,
    @ColumnInfo
    val speedLimitZoneDesc: String?,
    @ColumnInfo
    val speedLimitZoneStartDate: String?,
    @ColumnInfo
    val speedLimitZoneEndDate: String?,
    @ColumnInfo
    val whenEffective: String?,
    @ColumnInfo
    val whenIneffective: String?,
    @ColumnInfo
    val separateLaneSpeeds: String?,
    @ColumnInfo
    val speedLimitZoneVarPrdDesc: String?,
    @ColumnInfo
    val shapeArea: Double?,
    @ColumnInfo
    val shapeLength: Double?,
    @ColumnInfo(name = COLUMN_NAME_SP_Z_NAME)
    val speedLimitZoneName: String
)