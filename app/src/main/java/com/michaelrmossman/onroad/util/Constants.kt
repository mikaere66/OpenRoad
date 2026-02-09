package com.michaelrmossman.onroad.util

const val ARC_GIS_BASE_URL = "https://opendata-nzta.opendata.arcgis.com/api/download/v1/items/"
const val ARC_GIS_DATA_TYPE = "application/json"

const val DEBUG_SHOW_ADDITIONAL_MESSAGES = false
const val DEBUG_SHOW_ONLY_CHRISTCHURCH = false
const val DEBUG_SHOW_RETROFIT_MESSAGES = false
const val DEBUG_TEST_LATITUDE  = "-43.50" // Hamner Springs -42.524 | Home -43.544 | Tina -43.503
const val DEBUG_TEST_LONGITUDE = "172.57" // Hamner Springs 172.828 | Home 172.614 | Tina 172.574

const val EVS_EXCLUDE_CITY = "Wellington"
const val EVS_EXCLUDE_TOWN_1 = "Mt Wellington"
const val EVS_EXCLUDE_TOWN_2 = "Mount Wellington"

const val FULL_DATE_FORMAT = "EEE, dd MMM yyyy"
/* e.g. 2017-04-01T00:00:00Z */
const val JOINED_DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss'Z'"

const val MAP_MARKER_BACKGROUND_ALPHA = 0.6F
/* Middway betw Otorohanga/Tokoroa */
const val MAP_MIDDLE_NI_LAT = -38.20
const val MAP_MIDDLE_NI_LON = 175.57
/* Just west/Tadmore: Upper Sth Is */
const val MAP_MIDDLE_NZ_LAT = -41.45
const val MAP_MIDDLE_NZ_LON = 172.45
/* Tekapo Canal: Mid South Island */
const val MAP_MIDDLE_SI_LAT = -44.07
const val MAP_MIDDLE_SI_LON = 170.27
/* Alpha calculated at 33% of 256 */
const val MAP_POLYGON_FILL_ALPHA = 85.333333333F
/* Polygon default stroke is 10F */
const val MAP_POLYGON_STROKE_NARROW = 2F
const val MAP_POLYGON_STROKE_THICK  = 8F
/* Polyline default width is 10F */
const val MAP_POLYLINE_WIDTH = 12F
/* Higher num gives "closer" zoom */
const val MAP_ZOOM_IN_OUT = 5.5F
const val MAP_ZOOM_PADDING = 100
const val MAP_ZOOM_NTH_IS = 6.45F
const val MAP_ZOOM_STH_IS = 6.0F