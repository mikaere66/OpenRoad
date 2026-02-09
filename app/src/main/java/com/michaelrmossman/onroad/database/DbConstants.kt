package com.michaelrmossman.onroad.database

const val OR_DATABASE_VERSION = 1
const val OR_EXPORT_SCHEMA = false
const val SH_DATABASE_VERSION = 1
const val SH_EXPORT_SCHEMA = false

const val COLUMN_NAME_DB_PATH    = "path"
const val COLUMN_NAME_ITEM_ID    = "id"
const val COLUMN_NAME_EVS_CITY   = "evsCity"
const val COLUMN_NAME_EVS_TOWN   = "evsTown"
const val COLUMN_NAME_FILE_NAME  = "filename"
const val COLUMN_NAME_GLOBAL_ID  = "globalId"
const val COLUMN_NAME_GRID_INDEX = "gridIndex"
const val COLUMN_NAME_OBJECT_ID  = "objectId"
const val COLUMN_NAME_LATITUDE   = "latitude"
const val COLUMN_NAME_LONGITUDE  = "longitude"
const val COLUMN_NAME_MULTI_POLY = "multiPoly"
const val COLUMN_NAME_POLY_INDEX = "polyIndex"
const val COLUMN_NAME_RCA_NAME   = "rcaName"
const val COLUMN_NAME_RCA_QTY    = "districtQty"
const val COLUMN_NAME_REGION     = "region"
const val COLUMN_NAME_SETTING_ID = "settingId"
const val COLUMN_NAME_SETTING    = "setting"
const val COLUMN_NAME_SP_R_NAME  = "rcaZoneReferenceName"
const val COLUMN_NAME_SP_Z_NAME  = "speedLimitZoneName"
const val COLUMN_NAME_SP_REASON  = "speedLimitZoneReasonName"
const val COLUMN_NAME_X_COUNT    = "xCount"

const val DATABASE_FILE_NAME     = "OnRoadDatabase"
const val DATABASE_IMPORT_NAME   = "databases/OnRoad.db"

const val SETTING_DISABLE_POPUPS = "disable_popups"
const val SETTING_FILTER_EVS_BY  = "filter_evs_by"
const val SETTING_FILTER_MON_BY  = "filter_mon_by"
const val SETTING_FILTER_RCA_BY  = "filter_rca_by"
const val SETTING_FILTER_URLS_BY = "filter_urls_by"
const val SETTING_SATELLITE_VIEW = "satellite_view"
const val SETTING_SPEED_FILTER   = "sp_zone_filter"
const val SETTING_SPEED_G_COUNT  = "global_id_count"
const val SETTING_SPEED_Z_COUNT  = "sp_zone_count"

const val TABLE_NAME_COORDINATE = "coordinate_table"
const val TABLE_NAME_DATABASE   = "database_table"
const val TABLE_NAME_DATA_SET   = "data_set_table"
const val TABLE_NAME_SETTING    = "setting_table"
const val TABLE_NAME_EVS_CITY   = "evs_city_table"
const val TABLE_NAME_EVS_TOWN   = "evs_town_table"
const val TABLE_NAME_RCA_NAME   = "rca_name_table"
const val TABLE_NAME_REGION     = "region_table"
const val TABLE_NAME_SPEED_NAME = "speed_name_table"
const val TABLE_NAME_SPEED_ZONE = "speed_zone_table"