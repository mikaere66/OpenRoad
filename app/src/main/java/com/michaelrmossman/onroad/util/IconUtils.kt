package com.michaelrmossman.onroad.util

import com.michaelrmossman.onroad.R

/**
 * Icon utility functions used throughout the app
 */
object IconUtils {

    fun getDataSetIconId(datasetId: Int): Int {
        return when (datasetId) {
            /* TrafficSite */   9 -> R.drawable.outline_monitoring_24
            /* EvCharging */    8 -> R.drawable.icons_lib_ev_charge_24
            /* EventUrls */     7 -> R.drawable.icons_lib_website_24
            /* AreaEvent */     6 -> R.drawable.outline_car_crash_24
            /* ShBridgeRest */  5 -> R.drawable.icons_lib_highway_24
            /* RcaRoadRest */   4 -> R.drawable.outline_do_not_disturb_on_24
            /* RcaBridgeRest */ 3 -> R.drawable.icons_lib_bridge_24
            /* RcaProgIncl */   2 -> R.drawable.outline_emoji_transportation_24
            /* SpeedZone */     1 -> R.drawable.icons_lib_speed_24
            /* (0) Home screen (or backstop, to prevent index out-of-bounds) */
            else -> R.drawable.icons_lib_transport_24
        }
    }

    fun getSpeedNameIconId(gridIndex: Int): Int {
        return when (gridIndex) {
            /* Chathams */ 3 -> R.drawable.icons_lib_boat_24
            /* South Is */ 2 -> R.drawable.map_south_island_36
            /* North Is */ 1 -> R.drawable.map_north_island_36
            /* (0) Nationwide (or backstop, as above) */
            else -> R.drawable.outline_delivery_truck_speed_24
        }
    }
}