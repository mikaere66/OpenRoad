package com.michaelrmossman.onroad.ui.datasets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Polygon
import com.google.android.gms.maps.model.Polyline
import com.google.maps.android.compose.MapEffect
import com.google.maps.android.compose.MapsComposeExperimentalApi
import com.google.maps.android.compose.rememberCameraPositionState
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.enum.DataSetType
import com.michaelrmossman.onroad.enum.PolygonType
import com.michaelrmossman.onroad.enum.PolylineType
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.model.Geometry
import com.michaelrmossman.onroad.state.DataSetUiState
import com.michaelrmossman.onroad.ui.LoadingScreen
import com.michaelrmossman.onroad.ui.components.BottomSheetCommon
import com.michaelrmossman.onroad.ui.components.DynamicActionMenu
import com.michaelrmossman.onroad.ui.components.TwoLineAppBar
import com.michaelrmossman.onroad.util.BitmapParameters
import com.michaelrmossman.onroad.util.IconColor
import com.michaelrmossman.onroad.util.MAP_MARKER_BACKGROUND_ALPHA
import com.michaelrmossman.onroad.util.MAP_MIDDLE_NI_LAT
import com.michaelrmossman.onroad.util.MAP_MIDDLE_NI_LON
import com.michaelrmossman.onroad.util.MAP_MIDDLE_NZ_LAT
import com.michaelrmossman.onroad.util.MAP_MIDDLE_NZ_LON
import com.michaelrmossman.onroad.util.MAP_MIDDLE_SI_LAT
import com.michaelrmossman.onroad.util.MAP_MIDDLE_SI_LON
import com.michaelrmossman.onroad.util.MAP_ZOOM_IN_OUT
import com.michaelrmossman.onroad.util.MAP_ZOOM_NTH_IS
import com.michaelrmossman.onroad.util.MAP_ZOOM_PADDING
import com.michaelrmossman.onroad.util.MAP_ZOOM_STH_IS
import com.michaelrmossman.onroad.util.MapUtils.markerContent
import com.michaelrmossman.onroad.util.MapUtils.polygonContent
import com.michaelrmossman.onroad.util.MapUtils.polylineContent
import com.michaelrmossman.onroad.util.TextUtils.getFeaturesSubtitle
import com.michaelrmossman.onroad.util.TextUtils.getDatasetMapLoadingStringId
import com.michaelrmossman.onroad.util.coordsListPolygon
import com.michaelrmossman.onroad.util.coordsListPolyline
import com.michaelrmossman.onroad.util.getLatLng
import com.michaelrmossman.onroad.util.vectorToBitmap

@OptIn(ExperimentalMaterial3Api::class, MapsComposeExperimentalApi::class)
@Composable
fun DataSetMapScreen(
    dataset: DataSetEntity,
    datasetViewModel: DataSetViewModel,
    onClickBackButton: () -> Unit,
    modifier: Modifier = Modifier
) {
    var bottomSheetFeature by remember { mutableStateOf<Feature?>(null) }
    var bottomSheetMessage by remember { mutableStateOf<String?>(null) }
    var clearMap by remember { mutableStateOf(false) }
    var clickedPolygon by remember { mutableStateOf<Polygon?>(null) }
    var clickedPolyline by remember { mutableStateOf<Polyline?>(null) }
    val onClickPolygon = { feature: Feature, polygon: Polygon ->
        bottomSheetFeature = feature
        clickedPolygon = polygon
    }
    val onClickPolyline = { feature: Feature, polyline: Polyline ->
        bottomSheetFeature = feature
        clickedPolyline = polyline
    }
    val onDismissRequest = {
        clickedPolyline = null
        bottomSheetFeature = null
    }
    val settingDisablePopups by
        datasetViewModel.settingDisablePopups.observeAsState(initial = 0)
    val settingSatelliteView by
        datasetViewModel.settingSatelliteView.observeAsState(initial = 0)
    val viewState by
        datasetViewModel.datasetListState.collectAsStateWithLifecycle()
    val zoomAllIs = LatLng(MAP_MIDDLE_NZ_LAT,MAP_MIDDLE_NZ_LON)
    var zoomEnabled by remember { mutableStateOf(false) }
    var zoomInOut by remember { mutableStateOf<LatLng?>(null) }
    var zoomLevel by remember { mutableFloatStateOf(MAP_ZOOM_IN_OUT) }
    val zoomNthIs = LatLng(MAP_MIDDLE_NI_LAT,MAP_MIDDLE_NI_LON)
    val zoomSthIs = LatLng(MAP_MIDDLE_SI_LAT,MAP_MIDDLE_SI_LON)

    bottomSheetFeature?.let { feature ->
        if (settingDisablePopups == 0) {
            BottomSheetCommon(
                dataset = dataset,
                feature = feature,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        dimensionResource(R.dimen.padding_list_item)
                    ),
                onDismissRequest = onDismissRequest
            )
        }
    }

    bottomSheetMessage?.let { message ->
        BottomSheetCommon(
            dataset = dataset,
            message = message,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    dimensionResource(R.dimen.padding_list_item)
                ),
            onDismissRequest = {
                datasetViewModel.resetUiState()
                bottomSheetMessage = null
            }
        )
    }

    val markerCoords = mutableListOf<LatLng>()
    val polygonCoords = mutableListOf<List<List<List<LatLng>>>>()
    val polylineCoords = mutableListOf<List<List<LatLng>>>()
    viewState.features.forEach { feature ->
        when (val geometry = feature.geometry) {
            is Geometry.LineString -> {
                val coordsList = geometry.coordsListPolyline(
                    PolylineType.LineString
                )
                polylineCoords.add(coordsList)
            }
            is Geometry.MultiLine -> {
                val coordsList = geometry.coordsListPolyline(
                    PolylineType.MultiLine
                )
                polylineCoords.add(coordsList)
            }
            /* There are so many coordinates in DataSetType.RcaProgIncl,
               that it will cause an Out-of-Memory error. Besides, area
               will just be the same as all of New Zealand anyway =) */
            is Geometry.MultiPolygon -> { /* Skip */ }
            is Geometry.Point -> {
                val lat: Double
                val lon: Double
                when (DataSetType.valueOf(dataset.dataType)) {
                    /* Note: for EvCharging, lat/lon comes
                       from properties, & not geometry */
                    DataSetType.EvCharging -> {
                        lat = feature.properties.latitude
                        lon = feature.properties.longitude
                    }
                    else -> {
                        val latLng =
                            geometry.coordinates.getLatLng()
                        lat = latLng.latitude
                        lon = latLng.longitude
                    }
                }
                markerCoords.add(LatLng(lat,lon))
            } /* DataSetType.RcaProgIncl is the
                 only dataType with polygons */
            is Geometry.Polygon -> { /* Skip */ }
        }
    }

    val masterBuilder = LatLngBounds.Builder()
    var mapLoaded by remember { mutableStateOf(false) }
    val masterList = mutableListOf<LatLng>()
    /* Need at least 2 coordinates for latLng builder */
    val cameraPosition = when (
        viewState.features.size < 2
        ||
        viewState.featTemp.isEmpty()
    ) {
        true -> zoomAllIs
        else -> {
            masterList.addAll(markerCoords)
            polygonCoords.forEach { outerList ->
                outerList.forEach { innerList ->
                    masterList.addAll(innerList.flatten())
                }
            }
            polylineCoords.forEach { outerList ->
                masterList.addAll(outerList.flatten())
            }
            //android.util.Log.d("HEY",masterList.size.toString())
            when (masterList.size) {
                in 0..1 -> zoomAllIs // Just for safety
                else -> {
                    masterList.forEach { latLng ->
                        masterBuilder.include(latLng)
                    }
                    masterBuilder.build().center
                }
            }
        }
    }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            cameraPosition, MAP_ZOOM_IN_OUT
        )
    }

    /* DynamicActionMenu Items */
    val isEnabled = mutableListOf(
        (viewState.uiState != DataSetUiState.Downloading
        &&
        viewState.uiState != DataSetUiState.Unavailable),
        zoomEnabled,
        zoomEnabled,
        zoomEnabled
    )
    val menuLabels = listOf(
        R.string.menu_update_list,
        R.string.menu_zoom_both,
        R.string.menu_zoom_north,
        R.string.menu_zoom_south
    ).map { stringId ->
        stringResource(stringId)
    }.toMutableList()
    val onClickActions = mutableListOf(
        {
            clearMap = true
            datasetViewModel.getFeatureCollection(
                dataset = dataset,
                updateDataset = true
            )
        },
        {
            zoomLevel = MAP_ZOOM_IN_OUT
            zoomInOut = zoomAllIs
        },
        {
            zoomLevel = MAP_ZOOM_NTH_IS
            zoomInOut = zoomNthIs
        },
        {
            zoomLevel = MAP_ZOOM_STH_IS
            zoomInOut = zoomSthIs
        }
    )
    if (masterList.size > 1) {
        isEnabled.add(1,zoomEnabled)
        menuLabels.add(1,stringResource(R.string.menu_zoom_filter))
        onClickActions.add(
            1
        ) {
            cameraPositionState.move(
                CameraUpdateFactory.newLatLngBounds(
                    masterBuilder.build(),MAP_ZOOM_PADDING
                )
            )
        }
    }
    /* End DynamicActionMenu */

    LaunchedEffect(key1 = clickedPolygon) {
        bottomSheetFeature?.let { feature ->
            clickedPolygon?.let { polygon ->
                val geometry = feature.geometry
                val coordsList = geometry.coordsListPolygon(
                    polygon.tag as PolygonType
                )
                val builder = LatLngBounds.Builder()
                coordsList.forEach { outerList ->
                    outerList.forEach { innerList ->
                        innerList.forEach { latLng ->
                            builder.include(latLng)
                        }
                    }
                }
                cameraPositionState.move(
                    CameraUpdateFactory.newLatLngBounds(
                        builder.build(),MAP_ZOOM_PADDING
                    )
                )
            }
        }
    }

    LaunchedEffect(key1 = clickedPolyline) {
        bottomSheetFeature?.let { feature ->
            // android.util.Log.d("HEY",feature.properties.objectId.toString())
            clickedPolyline?.let { polyline ->
                val geometry = feature.geometry
                val coordsList = geometry.coordsListPolyline(
                    polyline.tag as PolylineType
                )
                val builder = LatLngBounds.Builder()
                coordsList.forEach { list ->
                    list.forEach { latLng ->
                        builder.include(latLng)
                    }
                }
                cameraPositionState.move(
                    CameraUpdateFactory.newLatLngBounds(
                        builder.build(),MAP_ZOOM_PADDING
                    )
                )
            }
        }
    }

    LaunchedEffect(
        key1 = mapLoaded,
        key2 = viewState.uiState
    ) {
        if (
            viewState.uiState != DataSetUiState.Downloading
            &&
            viewState.uiState != DataSetUiState.Loading
        ) {
            if (masterList.size > 1) {
                cameraPositionState.move(
                    update = CameraUpdateFactory.newLatLngBounds(
                        masterBuilder.build(),MAP_ZOOM_PADDING
                    )
                )
            }
        }
    }

    LaunchedEffect(key1 = zoomInOut) {
        zoomInOut?.let { latLng ->
            cameraPositionState.animate(
                update = CameraUpdateFactory.newLatLngZoom(
                    latLng,zoomLevel
                )
            )
            zoomInOut = null
        }
    }

    Scaffold(topBar = {
        TwoLineAppBar(
            actions = {
                DynamicActionMenu(
                    isEnabled = isEnabled,
                    menuLabels = menuLabels,
                    onClickActions = onClickActions
                )
            },
            onClickBackButton = onClickBackButton,
            stringId = R.string.dataset_title,
            subtitle = getFeaturesSubtitle(
                dataset = dataset,
                features = viewState.features,
                featTemp = viewState.featTemp
            )
        )
    }) { contentPadding ->

        val content: (@Composable () -> Unit) = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding)
            ) {

                DataSetMapContent(
                    cameraPositionState = cameraPositionState,
                    onMapLoaded = {
                        mapLoaded = true
                        zoomEnabled = true
                    },
                    settingSatelliteView = settingSatelliteView
                ) { /* Content in following lambda */
                    val colors = IconColor(
                        iconColor = MaterialTheme.colorScheme.onPrimary,
                        backgroundColor = MaterialTheme.colorScheme.primary.copy(
                            alpha = MAP_MARKER_BACKGROUND_ALPHA
                        ),
                        borderColor = MaterialTheme.colorScheme.primary
                    )
                    /* vectorToBitmap must be called within map scope */
                    val icon = vectorToBitmap(
                        LocalContext.current,
                        BitmapParameters(
                            id = R.drawable.outline_place_24,
                            iconColor = colors.iconColor.toArgb(),
                            backgroundColor = colors.backgroundColor.toArgb()
                        )
                    )
                    viewState.features.forEach { feature ->
                        when (val geometry = feature.geometry) {
                            is Geometry.LineString -> {
                                val coordsList = geometry.coordsListPolyline(
                                    polyType = PolylineType.LineString
                                )
                                polylineContent(
                                    coordsList,
                                    feature,
                                    PolylineType.LineString,
                                    onClickPolyline
                                )
                            }
                            is Geometry.MultiLine -> {
                                val coordsList = geometry.coordsListPolyline(
                                    polyType = PolylineType.MultiLine
                                )
                                polylineContent(
                                    coordsList,
                                    feature,
                                    PolylineType.MultiLine,
                                    onClickPolyline
                                )
                            }
                            is Geometry.MultiPolygon -> {
                                val coordsList = geometry.coordsListPolygon(
                                    polyType = PolygonType.MultiPolygon
                                )
                                polygonContent(
                                    coordsList,
                                    feature,
                                    onClickPolygon,
                                    PolygonType.MultiPolygon,
                                    /* Single polygon: no */
                                    false
                                )
                            }
                            is Geometry.Point -> {
                                val lat: Double
                                val lon: Double
                                when (DataSetType.valueOf(dataset.dataType)) {
                                    /* Note: for EvCharging, lat/lon comes
                                       from properties, & not geometry */
                                    DataSetType.EvCharging -> {
                                        lat = feature.properties.latitude
                                        lon = feature.properties.longitude
                                    }
                                    else -> {
                                        val latLng =
                                            geometry.coordinates.getLatLng()
                                        lat = latLng.latitude
                                        lon = latLng.longitude
                                    }
                                }
                                markerContent(dataset, feature, lat, lon, icon)
                            }
                            is Geometry.Polygon -> {
                                val coordsList = geometry.coordsListPolygon(
                                    polyType = PolygonType.Polygon
                                )
                                polygonContent(
                                    coordsList,
                                    feature,
                                    onClickPolygon,
                                    PolygonType.Polygon,
                                    /* Single item: no */
                                    false
                                )
                            }
                        }
                    }
                    MapEffect(key1 = clearMap) { mapView ->
                        if (clearMap) {
                            mapView.clear()
                            clearMap = false
                        }
                    }
                }
            }
        }

        when (viewState.uiState) {
            is DataSetUiState.Downloading -> LoadingScreen(
                modifier = modifier,
                stringId = getDatasetMapLoadingStringId(
                    fromFile = false
                )
            )
            is DataSetUiState.Error -> {
                bottomSheetMessage = viewState.message
            }
            is DataSetUiState.Invalid -> {
                bottomSheetMessage = stringResource(
                    R.string.dataset_invalid
                )
            }
            is DataSetUiState.Loading -> LoadingScreen(
                modifier = modifier,
                stringId = getDatasetMapLoadingStringId(
                    fromFile = true
                )
            )
            is DataSetUiState.NotFound -> {
                bottomSheetMessage = stringResource(
                    R.string.dataset_not_found_title
                )
            }
            is DataSetUiState.None,
            is DataSetUiState.Success -> {
                bottomSheetMessage = null
                content()
            }
            is DataSetUiState.Unavailable -> {
                bottomSheetMessage = viewState.message
            }
        }
    }
}