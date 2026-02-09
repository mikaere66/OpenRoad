package com.michaelrmossman.onroad.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Polygon
import com.google.android.gms.maps.model.Polyline
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.enum.DataSetType
import com.michaelrmossman.onroad.enum.PolygonType
import com.michaelrmossman.onroad.enum.PolylineType
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.objects.MarkerProperties
import com.michaelrmossman.onroad.ui.components.MapMarker
import com.michaelrmossman.onroad.ui.components.MapPolygon
import com.michaelrmossman.onroad.ui.components.MapPolyline
import com.michaelrmossman.onroad.util.ColorUtils.randomlyGeneratedColors

/**
 * Google Maps utility functions used throughout the app
 */
object MapUtils {

    val markerContent: (
        @Composable (
            DataSetEntity, Feature, Double, Double, BitmapDescriptor
        ) -> Unit
    ) = { dataset, feature, latitude, longitude, placeIcon ->
        val dataType = DataSetType.valueOf(
            dataset.dataType
        )
        MapMarker(
            placeIcon = placeIcon,
            onMarkerClick = { _ ->
                true
            },
            properties = MarkerProperties(
                lat = latitude,
                lon = longitude,
                snippet = feature.mapMarkerSnippet(dataType),
                title = feature.mapMarkerTitle(dataType)
            )
        )
    }

    private val polygonColors = randomlyGeneratedColors(
        alpha = MAP_POLYGON_FILL_ALPHA
    )
    val polygonContent: (
        @Composable (
            List<List<List<LatLng>>>, Feature,
            (Feature, Polygon) -> Unit, PolygonType, Boolean
        ) -> Unit
    ) = { coords, feature, onClick, polyType, single ->
        MapPolygon(
            color = Color(polygonColors[
                feature.properties.objectId
            ]),
            coordsList = coords,
            onClickPolygon = { polygon ->
                onClick(feature, polygon)
            },
            polygonType = polyType,
            single = single
        )
    }

    val polylineContent: (
        @Composable (
            List<List<LatLng>>, Feature,
            PolylineType, (Feature, Polyline) -> Unit
        ) -> Unit
    ) = { coords, feature, polyType, onClick ->
        MapPolyline(
            coordsList = coords,
            onClickPolyline = { polyline ->
                onClick(feature, polyline)
            },
            polylineType = polyType
        )
    }
}