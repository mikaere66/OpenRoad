package com.michaelrmossman.onroad.model

import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.enum.PropertyType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

/* Non-null values were found to have actual values in
   Json & are not accessed by the iterator() at EOF */
@Serializable
data class Properties(

    /* Common */
    @SerialName("OBJECTID")
    val objectId: Int = 0,
    @SerialName("Shape__Length")
    val shapeLength: Double? = null,

    /* Area Event */
    val status: String? = null,
    val eventIsland: String? = null,
    val locationArea: String = String(), // Line 1 for AreaEvent LI
    val directLineDistance1: String? = null,
    val directLineDistance2: String? = null,
    val directLineDistance3: String? = null,
    val alternativeRoute: String? = null,
    val eventDescription: String = String(), // Header for AreaEvent BS
    val eventType: String? = null,
    val expectedResolution: String? = null,
    val impact: String? = null,
    val planned: String? = null,
    val restrictions: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val informationSource: String? = null,
    val supplier: String? = null,
    val eventCreated: String? = null,
    val eventModified: String? = null,
    @SerialName("GlobalID")
    val globalId: String? = null,
    val eventComments: String = String(), // Line 2 for AreaEvent LI
    val eventId: Int? = null,
    @SerialName("CreationDate")
    val creationDate: String? = null,
    @SerialName("Creator")
    val creator: String? = null,
    @SerialName("EditDate")
    val editDate: String? = null,
    @SerialName("Editor")
    val editor: String? = null,
    @SerialName("Shape__Length_2")
    val shapeLength2: Double? = null,

    /* EV Charging */
    val operator: String = String(), // Header for EvCharging BS
    val owner: String? = null,
    val address: String = String(), // Line 2 for EvCharging LI, plus many other uses
    val is24Hours: String? = null,
    val carParkCount: Int? = null,
    @SerialName("hasCarparkCost")
    val hasCarParkCost: String? = null,
    val maxTimeLimit: String? = null,
    val hasTouristAttraction: String? = null,
    val latitude: Double = 0.0,  // Coordinates for EvCharging
    val longitude: Double = 0.0, // Coordinates for EvCharging
    val currentType: String? = null,
    val dateFirstOperational: String? = null,
    val numberOfConnectors: Int? = null,
    val connectorsList: String? = null,
    val hasChargingCost: String? = null,

    /* RCA Program Incl */
    @SerialName("TLAName")
    val tlaName: String? = null,
    @SerialName("TLAID")
    val tlaId: String? = null,
    @SerialName("NONINJ")
    val nonInj1: String? = null,
    @SerialName("MIPRINX")
    val miprInx1: Int? = null,
    val statusInternal: String? = null, // Ignored in iterator
    // island
    val statusExternal: String? = null,
    val joined: String? = null,
    val delegated: String? = null,
    val statusMapHub: String = String(), // Header for RcaProgIncl BS
    @SerialName("Shape__Area")
    val shapeArea: Double? = null,
    // Shape__Length

    /* RCA Bridge Restrict */
    @SerialName("OBJECTID_1")
    val objectId1: Int? = null,
    @SerialName("objectID1")
    val objectId2: String? = null,
    val joinCount: String? = null, // Ignored in iterator
    val targetFID: String? = null, // Ignored in iterator
    val objectID: Int? = null,
    val northing: Double? =null,
    val easting: Double? = null,
    // name
    val maxHPMV: String? = null,
    // RCA
    // roadName
    // owner
    val roadID: String? = null,
    val island: String? = null,
    val bridgeNo2: Int? = null,
    val bridgeNo: Int? = null,
    @Suppress("PropertyName")
    @SerialName("bridgeID")
    val _bridgeId: JsonElement? = null, // string OR int
    // status
    val removed: String? = null,

    /* RCA Road Restrict */
    val roadName: String? = null,
    @SerialName("RCA")
    /* Line 2 for RcaRoadRestrict LI
       Line 2 for RcaBridgeRestrict LI */
    val rcaName: String = String(),
    /* Line 1 for RcaRoadRestrict LI,
       Line 1 for ShBridgeRest LI,
       Line 2 for EvCharging LI */
    val name: String = String(),
    val folderPath: String? = null,
    @SerialName("symbolID")
    val symbolId: Int? = null,
    val altMode: String? = null,
    val base: String? = null,
    val clamped: Int? = null,
    val extruded: Int? = null,
    val snippet: String? = null,
    val popUpInfo: String? = null,
    val road: String? = null,
    val xStart: Double? = null,
    val yStart: Double? = null,
    val xEnd: Double? = null,
    val yEnd: Double? = null,
    @SerialName("ID2")
    val id2: String = String(), // Header for RcaRoadRestrict BS

    /* SH Bridge Restrict */
    // objectId1
    // objectId2
    // joinCount
    // targetFID
    // objectID
    @SerialName("structureN")
    val structureName: String? = null,
    // name
    // bridgeId
    val assetID: String? = null,
    @SerialName("BSN")
    val bsn: String? = null,
    @SerialName("displaceme")
    val displacement: Double? = null,
    @SerialName("referenceS_")
    val referenceS: Int? = null,
    @SerialName("stateHighw")
    val stateHighway: String? = null,
    val structureT: Int? = null,
    @SerialName("structur1")
    val structure1: String? = null,
    @SerialName("networkAre")
    val networkArea: Int? = null,
    val networkA1: String? = null,
    val yearConst: String? = null,
    @SerialName("speedLimi")
    val speedLimit: Int? = null,
    @SerialName("bridgeOwn")
    val bridgeOwner: String? = null,
    @SerialName("startEasti")
    val startEasting: Int? = null,
    @SerialName("startNorth")
    val startNorthing: Int? = null,
    @SerialName("ID")
    val id: Int? = null,
    @SerialName("bridgeID1")
    val bridgeId1: Int? = null,
    @SerialName("BSN1")
    val bsn1: String? = null,
    @SerialName("SH")
    val sh1: String? = null,
    @SerialName("RS")
    val rs1: Int? = null,
    val disp: Double? = null, // Ignored in iterator
    val name1: String? = null,
    @SerialName("constnDate")
    val constructionDate: Int? = null,
    val designLoad: String? = null,
    val length: Double? = null,
    @SerialName("maxspan")
    val maxSpan: String? = null,
    @SerialName("minspan")
    val minSpan: Double? = null,
    @SerialName("maxFOC")
    val maxFoc: Double? = null,
    val roadWidth: String? = null,
    val acceptedM: String? = null,  // Ignored in iterator
    val regions: String = String(), // Header for ShBridgeRest BS
    @SerialName("xCoordina")
    val xCoordinate: String? = null,
    @SerialName("yCoordina")
    val yCoordinate: String? = null,
    val bridgeStr: Int? = null, // Ignored in iterator
    // island
    // tlaName
    // tlaId
    @SerialName("noninj")
    val nonInj2: String? = null, // Ignored in iterator
    @SerialName("miPrinx")
    val miprInx2: Int? = null, // Ignored in iterator

    /* Daily Traffic */
    val region: String? = null,
    val description: String = String(), // Line 1 for TrafficMonSites LI
    val lane: String = String(), //
    @SerialName("sh")
    val sh2: String? = null,
    @SerialName("rs")
    val rs2: Int? = null,
    @SerialName("rp")
    val rp: Double? = null,
    val type: String = String(), // Header for TrafficMonSites BS
    @SerialName("equipmentcurrent")
    val equipmentCurrent: String = String(), // Line 2 for TrafficMonSites LI
    @SerialName("accepteddays")
    val acceptedDays: Int? = null,
    @SerialName("siteref")
    val siteRef: String? = null,
    @SerialName("sitetype")
    val siteType: String? = null,
    @SerialName("percentheavy")
    val percentHeavy: Double? = null,
    @SerialName("aadt5yearsago")
    val aadt5yearsAgo: Int? = null,
    @SerialName("aadt4yearsago")
    val aadt4yearsAgo: Int? = null,
    @SerialName("aadt3yearsago")
    val aadt3yearsAgo: Int? = null,
    @SerialName("aadt2yearsago")
    val aadt2yearsAgo: Int? = null,
    @SerialName("aadt1yearago")
    val aadt1yearAgo: Int? = null,

    /* Speed Zones */
    // objectId
    val speedLimitZoneGeometryCertId: String = String(),
    val speedLimitZoneId: String = String(),
    val rcaZoneReferenceId: String = String(),
    val rcaZoneReferenceName: String = String(),
    val legalReference: String? = null,
    val legalInstrumentTitle: String? = null,
    val legalInstrumentURL: String? = null,
    val speedManagementPlanName: String? = null,
    val speedManagementPlanURL: String? = null,
    val speedCategoryName: String? = null,
    val speedLimitZoneValue: Int? = null,
    val speedLimitZoneMaxValue: String? = null,
    val speedLimitZoneMinValue: String? = null,
    val speedLimitZoneVariableSpeed: String? = null,
    val speedLimitZoneReasonName: String? = null,
    val speedLimitZoneStructureTypeName: String? = null,
    val speedLimitZoneLanePurposeName: String? = null,
    val speedLimitZoneSeasonalRecur: Boolean? = null,
    val speedLimitZoneDesc: String? = null,
    val speedLimitZoneStartDate: String? = null,
    val speedLimitZoneEndDate: String? = null,
    val whenEffective: String? = null,
    val whenIneffective: String? = null,
    // globalId
    @SerialName("SeperateLaneSpeeds")
    val separateLaneSpeeds: String? = null,
    val speedLimitZoneVarPrdDesc: String? = null,
    // shapeArea
    // shapeLength
    val speedLimitZoneName: String? = null
) {
    val bridgeId: String? get() = when (_bridgeId) {
        is JsonNull -> null
        is JsonObject -> Json.decodeFromJsonElement(_bridgeId)
        else -> null
    }
    fun iterator(): List<Pair<Int, Pair<Any?, PropertyType>>> {
        return listOf(
            R.string.feature_object_id to Pair(objectId,PropertyType.Integer),
            R.string.feature_shape_length to Pair(shapeLength,PropertyType.Double), // was Integer

            /* Area Event */
            R.string.feature_status_2 to Pair(status,PropertyType.String),
            R.string.feature_event_island to Pair(eventIsland,PropertyType.String),
            // locationArea skipped
            R.string.feature_dir_line_dist_1 to Pair(directLineDistance1,PropertyType.String),
            R.string.feature_dir_line_dist_2 to Pair(directLineDistance2,PropertyType.String),
            R.string.feature_dir_line_dist_3 to Pair(directLineDistance3,PropertyType.String),
            R.string.feature_alternative_route to Pair(alternativeRoute,PropertyType.String),
            // eventDescription skipped
            R.string.feature_event_type to Pair(eventType,PropertyType.String),
            R.string.feature_expected_resolution to Pair(expectedResolution,PropertyType.String),
            R.string.feature_impact to Pair(impact,PropertyType.String),
            R.string.feature_planned to Pair(planned,PropertyType.String),
            R.string.feature_restrictions to Pair(restrictions,PropertyType.String),
            R.string.feature_start_date to Pair(startDate,PropertyType.String),
            R.string.feature_end_date to Pair(endDate,PropertyType.String),
            R.string.feature_information_source to Pair(informationSource,PropertyType.String),
            R.string.feature_supplier to Pair(supplier,PropertyType.String),
            R.string.feature_event_created to Pair(eventCreated,PropertyType.String),
            R.string.feature_event_modified to Pair(eventModified,PropertyType.String),
            R.string.feature_global_id to Pair(globalId,PropertyType.String),
            // eventComments skipped
            R.string.feature_event_id to Pair(eventId,PropertyType.Integer),
            R.string.feature_creation_date to Pair(creationDate,PropertyType.String),
            R.string.feature_creator to Pair(creator,PropertyType.String),
            R.string.feature_edit_date to Pair(editDate,PropertyType.String),
            R.string.feature_editor to Pair(editor,PropertyType.String),
            R.string.feature_shape_length_2 to Pair(shapeLength2,PropertyType.Double), // was Integer

            /* EV Charging */
            // operator skipped
            R.string.feature_owner to Pair(owner,PropertyType.String),
            // address skipped
            R.string.feature_is_24_hours to Pair(is24Hours,PropertyType.String),
            R.string.feature_car_park_count to Pair(carParkCount,PropertyType.Integer),
            R.string.feature_has_car_park_cost to Pair(hasCarParkCost,PropertyType.String),
            R.string.feature_max_time_limit to Pair(maxTimeLimit,PropertyType.String),
            R.string.feature_has_tourist_attraction to Pair(hasTouristAttraction,PropertyType.String),
            // latitude skipped
            // longitude skipped
            R.string.feature_current_type to Pair(currentType,PropertyType.String),
            R.string.feature_date_first_operational to Pair(dateFirstOperational,PropertyType.String),
            R.string.feature_number_of_connectors to Pair(numberOfConnectors,PropertyType.Integer),
            R.string.feature_connectors_list to Pair(connectorsList,PropertyType.String),
            R.string.feature_has_charging_cost to Pair(hasChargingCost,PropertyType.String),

            /* RCA Program Incl */
            R.string.feature_shape_area to Pair(shapeArea,PropertyType.Double),
            R.string.feature_tla_name_2 to Pair(tlaName,PropertyType.String),
            R.string.feature_tla_id to Pair(tlaId,PropertyType.String),
            R.string.feature_non_injury to Pair(nonInj1,PropertyType.String),
            R.string.feature_mipr_index to Pair(miprInx1,PropertyType.Integer),
            R.string.feature_status_2 to Pair(statusExternal,PropertyType.String),
            // joined
            R.string.feature_delegated to Pair(delegated,PropertyType.String),

            /* RCA Bridge Restrict */
            R.string.feature_object_id_1 to Pair(objectId1,PropertyType.Integer),
            R.string.feature_object_id_2 to Pair(objectId2,PropertyType.String), // was Integer
            R.string.feature_northing_double to Pair(northing,PropertyType.Double),
            R.string.feature_easting_double to Pair(easting,PropertyType.Double),
            R.string.feature_max_hpmv to Pair(maxHPMV,PropertyType.String),
            R.string.feature_road_id to Pair(roadID,PropertyType.String),
            R.string.feature_island to Pair(island,PropertyType.String),
            R.string.feature_bridge_no_2 to Pair(bridgeNo2,PropertyType.Integer),
            R.string.feature_bridge_no to Pair(bridgeNo,PropertyType.Integer),
            R.string.feature_bridge_id to Pair(bridgeId,PropertyType.String),
            R.string.feature_removed to Pair(removed,PropertyType.String),

            /* RCA Road Restrict */
            R.string.feature_road_name to Pair(roadName,PropertyType.String),
            // rcaName
            // name
            R.string.feature_folder_path to Pair(folderPath,PropertyType.String),
            R.string.feature_symbol_id to Pair(symbolId,PropertyType.Integer),
            R.string.feature_alt_mode to Pair(altMode,PropertyType.String),
            R.string.feature_base to Pair(base,PropertyType.String),
            R.string.feature_clamped to Pair(clamped,PropertyType.Integer),
            R.string.feature_extruded to Pair(extruded,PropertyType.Integer),
            R.string.feature_snippet to Pair(snippet,PropertyType.String),
            R.string.feature_pop_up_info to Pair(popUpInfo,PropertyType.String),
            R.string.feature_road to Pair(road,PropertyType.String),
            R.string.feature_x_start to Pair(xStart,PropertyType.Double), // was Integer
            R.string.feature_y_start to Pair(yStart,PropertyType.Double), // was Integer
            R.string.feature_x_end to Pair(xEnd,PropertyType.Double), // was Integer
            R.string.feature_y_end to Pair(yEnd,PropertyType.Double), // was Integer
            // id2

            /* SH Bridge Restrict */
            // objectId1
            R.string.feature_join_count to Pair(joinCount,PropertyType.String), // was Integer
            R.string.feature_structureName to Pair(structureName,PropertyType.String),
            R.string.feature_assetID to Pair(assetID,PropertyType.String),
            R.string.feature_bsn to Pair(bsn,PropertyType.String),
            R.string.feature_displacement to Pair(displacement,PropertyType.Double),
            R.string.feature_reference_s to Pair(referenceS,PropertyType.Integer),
            R.string.feature_state_highway to Pair(stateHighway,PropertyType.String),
            R.string.feature_structure_t to Pair(structureT,PropertyType.Integer),
            R.string.feature_structure_1 to Pair(structure1,PropertyType.String),
            R.string.feature_network_area to Pair(networkArea,PropertyType.Integer),
            R.string.feature_network_a1 to Pair(networkA1,PropertyType.String),
            R.string.feature_year_const to Pair(yearConst,PropertyType.String),
            R.string.feature_speed_limit to Pair(speedLimit,PropertyType.Integer),
            R.string.feature_bridge_owner to Pair(bridgeOwner,PropertyType.String),
            R.string.feature_easting_integer to Pair(startEasting,PropertyType.Integer),
            R.string.feature_northing_integer to Pair(startNorthing,PropertyType.Integer),
            R.string.feature_id to Pair(id,PropertyType.Integer),
            R.string.feature_bridge_id to Pair(bridgeId1,PropertyType.Integer), // was String
            R.string.feature_bsn_1 to Pair(bsn,PropertyType.String),
            R.string.feature_sh to Pair(sh1,PropertyType.String),
            R.string.feature_rs to Pair(rs1,PropertyType.Integer),
            R.string.feature_name_1 to Pair(name1,PropertyType.String),
            R.string.feature_construction_date to Pair(
                constructionDate,PropertyType.Integer
            ),
            R.string.feature_design_load to Pair(designLoad,PropertyType.String),
            R.string.feature_length to Pair(length,PropertyType.Double),
            R.string.feature_max_span to Pair(maxSpan,PropertyType.String),
            R.string.feature_min_span to Pair(minSpan,PropertyType.Double),
            R.string.feature_max_foc to Pair(maxFoc,PropertyType.Double),
            R.string.feature_road_width to Pair(roadWidth,PropertyType.String),
            R.string.feature_x_coordinate to Pair(xCoordinate,PropertyType.String),
            R.string.feature_y_coordinate to Pair(yCoordinate,PropertyType.String),
            // bridgeStr
            // island
            // tlaName
            // tlaId
            // nonInj
            R.string.feature_mipr_index to Pair(miprInx2,PropertyType.Integer),

            /* Daily Traffic */
            R.string.feature_sh to Pair(sh2,PropertyType.String),
            R.string.feature_rs to Pair(rs2,PropertyType.Integer),
            R.string.feature_rp to Pair(rp,PropertyType.Double),
            // R.string.feature_type to Pair(type,PropertyType.String),
            R.string.feature_accepted_days to Pair(acceptedDays,PropertyType.Integer),
            R.string.feature_site_ref to Pair(siteRef,PropertyType.String),
            R.string.feature_site_type to Pair(siteType,PropertyType.String),
            R.string.feature_percent_heavy to Pair(percentHeavy,PropertyType.Double),
            R.string.feature_aadt_5_years_ago to Pair(aadt5yearsAgo,PropertyType.Integer),
            R.string.feature_aadt_4_years_ago to Pair(aadt4yearsAgo,PropertyType.Integer),
            R.string.feature_aadt_3_years_ago to Pair(aadt3yearsAgo,PropertyType.Integer),
            R.string.feature_aadt_2_years_ago to Pair(aadt2yearsAgo,PropertyType.Integer),
            R.string.feature_aadt_1_year_ago to Pair(aadt1yearAgo,PropertyType.Integer),

            /* Speed Zones */
            R.string.speed_zone_name to Pair(speedLimitZoneName,PropertyType.String),
            // objectId
            R.string.speed_zone_geometry_cert_id to Pair(
                speedLimitZoneGeometryCertId,PropertyType.String
            ),
            R.string.speed_zone_id to Pair(speedLimitZoneId,PropertyType.String),
            R.string.speed_zone_reference_id to Pair(rcaZoneReferenceId,PropertyType.String),
            R.string.speed_zone_reference_name to Pair(
                rcaZoneReferenceName,PropertyType.String
            ),
            R.string.speed_zone_legal_reference to Pair(legalReference,PropertyType.String),
            R.string.speed_zone_legal_instrument_title to Pair(
                legalInstrumentTitle,PropertyType.String
            ),
            R.string.speed_zone_legal_instrument_url to Pair(
                legalInstrumentURL,PropertyType.String
            ),
            R.string.speed_zone_management_plan_name to Pair(
                speedManagementPlanName,PropertyType.String
            ),
            R.string.speed_zone_management_plan_url to Pair(
                speedManagementPlanURL,PropertyType.String
            ),
            R.string.speed_zone_category_name to Pair(speedCategoryName,PropertyType.String),
            R.string.speed_zone_value to Pair(speedLimitZoneValue,PropertyType.Integer),
            R.string.speed_zone_max_value to Pair(speedLimitZoneMaxValue,PropertyType.String),
            R.string.speed_zone_min_value to Pair(speedLimitZoneMinValue,PropertyType.String),
            R.string.speed_zone_variable_speed to Pair(
                speedLimitZoneVariableSpeed,PropertyType.String
            ),
            R.string.speed_zone_reason_name to Pair(speedLimitZoneReasonName,PropertyType.String),
            R.string.speed_zone_structure_type_name to Pair(
                speedLimitZoneStructureTypeName,PropertyType.String
            ),
            R.string.speed_zone_lane_purpose_name to Pair(
                speedLimitZoneLanePurposeName,PropertyType.String
            ),
            R.string.speed_zone_seasonal_recur to Pair(
                speedLimitZoneSeasonalRecur,PropertyType.Boolean
            ),
            R.string.speed_zone_description to Pair(speedLimitZoneDesc,PropertyType.String),
            R.string.speed_zone_start_date to Pair(speedLimitZoneStartDate,PropertyType.String),
            R.string.speed_zone_end_date to Pair(speedLimitZoneEndDate,PropertyType.String),
            R.string.speed_zone_when_effective to Pair(whenEffective,PropertyType.String),
            R.string.speed_zone_when_ineffective to Pair(whenIneffective,PropertyType.String),
            // globalId
            R.string.speed_zone_separate_lane_speeds to Pair(
                separateLaneSpeeds,PropertyType.String
            ),
            R.string.speed_zone_var_prod_description to Pair(
                speedLimitZoneVarPrdDesc,PropertyType.String
            )
            // shapeArea
            // shapeLength
            // speedLimitZoneName at top of this section
        )
    }
}