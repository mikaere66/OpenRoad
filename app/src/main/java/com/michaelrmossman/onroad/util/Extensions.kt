package com.michaelrmossman.onroad.util

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import com.google.android.gms.maps.model.LatLng
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.CoordinatesEntity
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.enum.DataSetType
import com.michaelrmossman.onroad.enum.PolygonType
import com.michaelrmossman.onroad.enum.PolylineType
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.model.Geometry
import com.michaelrmossman.onroad.model.Properties
import com.michaelrmossman.onroad.objects.SpeedZoneKt
import com.michaelrmossman.onroad.util.TextUtils.getUndefinedText
import okhttp3.Headers
import okhttp3.ResponseBody
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Extension functions used throughout the app
 */

@Composable
fun AnnotatedString.highlightWords(
    firstWord: String, secondWord: String
) : AnnotatedString {
    val fullText = this
    return buildAnnotatedString {
        when (val startFirstWord = fullText.indexOf(firstWord)) {
            -1 -> append(fullText)
            else -> {
                append(fullText.substring(0,startFirstWord))
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(firstWord)
                }
                val endFirstWord = startFirstWord.plus(firstWord.length)

                when (val startSecondWord = fullText.indexOf(secondWord)) {
                    -1 -> append(fullText.substring(endFirstWord))
                    else -> {
                        append(
                            fullText.substring(endFirstWord,startSecondWord)
                        )
                        withStyle(
                            style = SpanStyle(fontStyle = FontStyle.Italic)
                        ) {
                            append(secondWord)
                        }

                        val endSecondWord = startSecondWord.plus(
                            secondWord.length
                        )
                        append(
                            fullText.substring(endSecondWord,fullText.length)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Feature.headerText(dataset: DataSetEntity): AnnotatedString {
    return when (
        DataSetType.valueOf(dataset.dataType)
    ) {
        DataSetType.AreaEvent -> stringResource(
            R.string.feature_event_desc,
            this.properties.eventDescription
        )
        DataSetType.EvCharging -> stringResource(
            R.string.feature_charge_operator,
            this.properties.operator
        )
        DataSetType.EventUrls -> {
            /* Not used in this context */
            getUndefinedText()
        }
        DataSetType.RcaBridgeRest -> stringResource(
            R.string.feature_status_1,
            this.properties.status ?: String()
        )
        DataSetType.RcaRoadRest -> stringResource(
            R.string.feature_alternative_id,
            this.properties.id2
        )
        DataSetType.RcaProgIncl -> {
            val joinedMillis = this.properties.joined
                    ?.parseJoinedDateToMillis() ?: 0L
            val kiwiDate = when (joinedMillis) {
                0L   -> getUndefinedText()
                else -> {
                    joinedMillis.parseMillisToFullDate()
                }
            }
            stringResource(
                R.string.feature_joined,
                kiwiDate
            )
        }
        DataSetType.ShBridgeRest -> stringResource(
            R.string.feature_traffic_mon_region,
            this.properties.regions
        )
        DataSetType.SpeedZone -> stringResource(
            R.string.speed_zone_list_item,
            this.properties.rcaZoneReferenceName
        )
        DataSetType.TrafficSite -> stringResource(
            R.string.feature_traffic_mon_type,
            this.properties.type
        )
    }.fromHtml()
}

@Composable
fun Feature.locationText(): String {
    return stringResource(
        R.string.feature_tla_location,
        this.properties.island
        ?:
        /* Two: Central Hawke's Bay|Napier
           City have no "island" value */
        when (this.properties.objectId) {
            in 63..64 -> stringResource(
                R.string.rca_common_north_island
            )
            else -> getUndefinedText()
        }
    )
}

@Composable
fun Feature.mapMarkerSnippet(dataType: DataSetType): String {
    return when (dataType) {
        DataSetType.EvCharging -> this.properties.address
        DataSetType.RcaBridgeRest -> this.properties.rcaName
        DataSetType.ShBridgeRest -> {
            this.properties.tlaName ?: String()
        }
        DataSetType.TrafficSite -> stringResource(
            R.string.feature_traffic_mon_snippet,
            this.properties.equipmentCurrent
        )
        else -> String() // Others don't use markers
    }
}

fun Feature.mapMarkerTitle(dataType: DataSetType): String {
    return when (dataType) {
        DataSetType.TrafficSite -> {
            this.properties.description
        }
        else -> this.properties.name
    }
}

fun Geometry.coordsListPolygon(
    polyType: PolygonType
) : List<List<List<LatLng>>> {
    when (polyType) {
        PolygonType.Polygon -> {
            val coordsList = mutableListOf<List<LatLng>>()
            (this as Geometry.Polygon).coordinates.forEach { coords ->
                coordsList.add(coords.map { doubles ->
                    doubles.getLatLng()
                })
            }
            return listOf(coordsList)
        }
        PolygonType.MultiPolygon -> {
            val coordsList = mutableListOf<List<List<LatLng>>>()
            (this as Geometry.MultiPolygon).coordinates.forEach { coords ->
                val innerList = mutableListOf<List<LatLng>>()
                coords.forEach { innerCoords ->
                    innerList.add(innerCoords.map { doubles ->
                        doubles.getLatLng()
                    })
                }
                coordsList.add(innerList)
            }
            return coordsList
        }
    }
}

fun Geometry.coordsListPolyline(
    polyType: PolylineType
) : List<List<LatLng>> {
    when (polyType) {
        PolylineType.LineString -> {
            return listOf(
                (this as Geometry.LineString).coordinates.map { doubles ->
                    doubles.getLatLng()
                }
            )
        }
        PolylineType.MultiLine -> {
            val coordsList = mutableListOf<List<LatLng>>()
            (this as Geometry.MultiLine).coordinates.forEach { coords ->
                coordsList.add(coords.map { doubles ->
                    doubles.getLatLng()
                })
            }
            return coordsList
        }
    }
}

fun Headers.filename(): String? {
    val content = this["Content-Disposition"]
    /* A regex that matches a double quote, captures
       characters that are not a double quote (Group
       1), then matches the closing double quote */
    val pattern = """"([^"]*)"""".toRegex()
    return when (content) {
        null -> null
        else -> {
            val matchResult = pattern.find(
                content as CharSequence
            )
            matchResult?.groupValues?.getOrNull(1)
        }
    }
}

fun Int.formatWithCommas(): String {
    return NumberFormat.getNumberInstance(
        Locale.getDefault()
    ).format(this)
}

fun List<CoordinatesEntity>.toGeometry(): Geometry {
    val coordsList = mutableListOf<List<List<List<Double>>>>()
    val lastIndex = this.maxOf { coords ->
        coords.polyIndex
    }
    for (i in 0..lastIndex) {
        val innerList = this.filter { coords ->
            coords.polyIndex == i
        }.map { coords ->
            listOf(coords.latitude,coords.longitude)
        }
        coordsList.add(listOf(innerList))
    }
    return Geometry.MultiPolygon(coordinates = coordsList)
}

fun List<Double>.getLatLng(): LatLng {
    /* Latitude/longitude are reversed in Json.
       RCA Roads coordinates include elevation */
    val latitude = when (this.size) {
        // Latitude: -41.5276939
        2 -> when (val first = this.first()) {
            in 0.0..Double.MAX_VALUE -> this.last()
            else -> first
        }
        else -> this[1]
    }
    val longitude = when (this.size) {
        // Longitude: 171.9375505
        2 -> when (val last = this.last()) {
            in 0.0..Double.MAX_VALUE -> last
            else -> this.first()
        }
        else -> this.first()
    }
    return LatLng(latitude,longitude)
}

fun List<SpeedZoneKt>.toFeatures(): List<Feature> {
    return this.map { zone ->
        Feature(
            properties = Properties(
                /* Added by SQLite query ... refer
                   DbHelpers.getSpeedZoneQuery */
                objectId = zone.rcaZoneReferenceIndex,

                globalId = zone.globalId,
                speedLimitZoneGeometryCertId =
                    zone.speedLimitZoneGeometryCertId,
                speedLimitZoneId = zone.speedLimitZoneId,
                rcaZoneReferenceId = zone.rcaZoneReferenceId,
                rcaZoneReferenceName = zone.rcaZoneReferenceName,
                legalReference = zone.legalReference,
                legalInstrumentTitle = zone.legalInstrumentTitle,
                legalInstrumentURL = zone.legalInstrumentURL,
                speedManagementPlanName = zone.speedManagementPlanName,
                speedManagementPlanURL = zone.speedManagementPlanURL,
                speedCategoryName = zone.speedCategoryName,
                speedLimitZoneValue = zone.speedLimitZoneValue,
                speedLimitZoneMaxValue = zone.speedLimitZoneMaxValue,
                speedLimitZoneMinValue = zone.speedLimitZoneMinValue,
                speedLimitZoneVariableSpeed = zone.speedLimitZoneVariableSpeed,
                speedLimitZoneReasonName = zone.speedLimitZoneReasonName,
                speedLimitZoneStructureTypeName =
                    zone.speedLimitZoneStructureTypeName,
                speedLimitZoneLanePurposeName =
                    zone.speedLimitZoneLanePurposeName,
                speedLimitZoneSeasonalRecur = zone.speedLimitZoneSeasonalRecur,
                speedLimitZoneDesc = zone.speedLimitZoneDesc,
                speedLimitZoneStartDate = zone.speedLimitZoneStartDate,
                speedLimitZoneEndDate = zone.speedLimitZoneEndDate,
                whenEffective = zone.whenEffective,
                whenIneffective = zone.whenIneffective,
                separateLaneSpeeds = zone.separateLaneSpeeds,
                speedLimitZoneVarPrdDesc = zone.speedLimitZoneVarPrdDesc,
                shapeArea = zone.shapeArea,
                shapeLength = zone.shapeLength,
                speedLimitZoneName = zone.speedLimitZoneName
            )
        )
    }
}

fun Long.parseMillisToFullDate(): String {
    return SimpleDateFormat(
        FULL_DATE_FORMAT, Locale.getDefault()
    ).format(Date(this))
}

fun ResponseBody.errorMessage(): String {
    val jObjError = JSONObject(this.string())
    return try {
        when (jObjError.toString().contains("requestMessage")) {
            true -> jObjError.get("requestMessage").toString()
            else -> jObjError.get("message").toString()
        }

    } catch (ex: JSONException) {
        println(ex)
        String()
    }
}

fun String.actualPath(): String {
    return when (this.contains("/raw/")) {
        true -> this.substring(this.indexOf(":").plus(1))
        else -> this.replace("/document","/storage")
                    .replace(":",File.separator)
    }
}

fun String.filename(): String {
    return this.substring(
        this.lastIndexOf(File.separator).plus(1)
    )
}

@Composable
fun String.fromHtml(): AnnotatedString {
    return AnnotatedString.Companion.fromHtml(
        htmlString = this,
        linkStyles = TextLinkStyles(
            style = SpanStyle(
                textDecoration = TextDecoration.Underline,
                color = MaterialTheme.colorScheme.primary
            )
        )
    )
}

fun String.parseJoinedDateToMillis(): Long {
    val dateFormat = SimpleDateFormat(
        JOINED_DATE_FORMAT, Locale.getDefault()
    )
    val date = dateFormat.parse(this)
    return date?.time ?: 0L // Note elvis op
}

fun String.removeAllPrefix(): String {
    val allText = "(All)"
    return when (this.startsWith(allText)) {
        true -> this.substring(allText.length.plus(1)).trim()
        else -> this
    }
}

fun String.replaceEnz(): String {
    return this
        .replace(",  ",String()) // Note 2 spaces (1)
        /* Postcode : the regex \\b\\d{4} finds exactly
           4 digits preceded by a character boundary */
        .replace("\\b\\d{4}".toRegex(),String())
        .replace(", New Zealand",String()) // (1)
        .replace("New Zealand",String()) // (268)
        .replace(", NZL",String()) // 5
        .replace(", NZ",String()) // 103
        .trim()
}