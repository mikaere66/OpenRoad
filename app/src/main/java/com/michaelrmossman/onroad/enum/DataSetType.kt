package com.michaelrmossman.onroad.enum

/* In alphabetical order, NOT order of presentation or DB storage */
enum class DataSetType {
    AreaEvent,
    EvCharging, /* Filterable, by City/Town */
    EventUrls,
    RcaProgIncl,
    RcaBridgeRest, /* Filterable, by District */
    RcaRoadRest,
    ShBridgeRest,
    SpeedZone,
    TrafficSite /* Filterable, by Region */
}