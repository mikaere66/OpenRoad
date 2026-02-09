package com.michaelrmossman.onroad.ui.speed

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Polygon
import com.google.maps.android.compose.MapsComposeExperimentalApi
import com.google.maps.android.compose.rememberCameraPositionState
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.enum.PolygonType
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.state.DataSetUiState
import com.michaelrmossman.onroad.ui.LoadingScreen
import com.michaelrmossman.onroad.ui.components.BottomSheetCommon
import com.michaelrmossman.onroad.ui.components.DynamicActionMenu
import com.michaelrmossman.onroad.ui.components.TwoLineAppBar
import com.michaelrmossman.onroad.ui.datasets.DataSetMapContent
import com.michaelrmossman.onroad.ui.datasets.DataSetViewModel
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
import com.michaelrmossman.onroad.util.MapUtils.polygonContent
import com.michaelrmossman.onroad.util.TextUtils.getSpeedZoneMapLoadingStringId
import com.michaelrmossman.onroad.util.coordsListPolygon

@OptIn(ExperimentalMaterial3Api::class, MapsComposeExperimentalApi::class)
@Composable
fun SpeedZoneMapScreen(
    dataset: DataSetEntity,
    datasetViewModel: DataSetViewModel,
    onClickBackButton: () -> Unit,
    modifier: Modifier = Modifier
) {
    var bottomSheetFeature by remember { mutableStateOf<Feature?>(null) }
    var bottomSheetMessage by remember { mutableStateOf<String?>(null) }
    val cameraPosition = LatLng(MAP_MIDDLE_NZ_LAT, MAP_MIDDLE_NZ_LON)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            cameraPosition, MAP_ZOOM_IN_OUT
        )
    }
    var clickedPolygon by remember { mutableStateOf<Polygon?>(null) }
    var firstLoad by rememberSaveable { mutableStateOf(true) }
    val onClickPolygon = { feature: Feature, polygon: Polygon ->
        bottomSheetFeature = feature
        clickedPolygon = polygon
    }
    val onDismissRequest = {
        clickedPolygon = null
        bottomSheetFeature = null
    }
    var setLatLngBounds by remember { mutableStateOf(false) }
    val settingDisablePopups by
        datasetViewModel.settingDisablePopups.observeAsState(initial = 0)
    val settingSatelliteView by
        datasetViewModel.settingSatelliteView.observeAsState(initial = 0)
    val viewState by datasetViewModel.datasetListState.collectAsState()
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

    val latLngList = mutableListOf<LatLng>()
    // var mapLoaded by remember { mutableStateOf(false) }
    val masterBuilder = LatLngBounds.Builder()

    LaunchedEffect(key1 = Unit) {
        datasetViewModel.setCurrentDataSet(dataset)
    }

    LaunchedEffect(key1 = clickedPolygon) {
        clickedPolygon?.let { polygon ->
            val builder = LatLngBounds.Builder()
            for (latLng in polygon.points) {
                builder.include(latLng)
            }
            cameraPositionState.move(
                CameraUpdateFactory.newLatLngBounds(
                    builder.build(),MAP_ZOOM_PADDING
                )
            )
        }
    }

    LaunchedEffect(key1 = setLatLngBounds) {
        if (latLngList.size > 1) {
            if (setLatLngBounds) {
                cameraPositionState.move(
                    update = CameraUpdateFactory.newLatLngBounds(
                        masterBuilder.build(),MAP_ZOOM_PADDING
                    )
                )
                setLatLngBounds = false
            }
        }
    }

    LaunchedEffect(key1 = zoomInOut) {
        zoomInOut?.let { latLng ->
            cameraPositionState.animate(
                update = CameraUpdateFactory.newLatLngZoom(
                    latLng,
                    /* If zoom in/out clicked when ALREADY at default zoom,
                       provide feedback by moving map camera just a bit */
                    when (zoomLevel) {
                        MAP_ZOOM_IN_OUT -> {
                            zoomLevel.plus(0.05F)
                        }
                        else -> zoomLevel
                    }
                )
            )
            zoomInOut = null
        }
    }

    /* DynamicActionMenu Items */
    val isEnabled = mutableListOf(
        zoomEnabled,
        zoomEnabled,
        zoomEnabled
    )
    val menuLabels = listOf(
        R.string.menu_zoom_both,
        R.string.menu_zoom_north,
        R.string.menu_zoom_south
    ).map { stringId ->
        stringResource(stringId)
    }.toMutableList()
    val onClickActions = mutableListOf(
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
    /* End DynamicActionMenu */

    Scaffold(topBar = {
        TwoLineAppBar(
            actions = {
                DynamicActionMenu(
                    isEnabled = isEnabled,
                    menuLabels = menuLabels,
                    onClickActions = onClickActions
                )
            },
            modifier = Modifier,
            onClickBackButton = onClickBackButton,
            stringId = R.string.dataset_title,
            subtitle = when (
                val zoneName = viewState.feature
                    ?.properties?.speedLimitZoneName
            ) {
                null -> stringResource(
                    R.string.speed_limit_zone_wait
                )
                else -> stringResource(
                    R.string.speed_limit_zone_title,
                    zoneName
                )
            }
        )
    }) { contentPadding ->

        when (viewState.uiState) {
            is DataSetUiState.Downloading -> LoadingScreen(
                modifier = modifier,
                stringId = getSpeedZoneMapLoadingStringId(
                    fromExt = true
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
                stringId = getSpeedZoneMapLoadingStringId(
                    fromExt = false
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
                // content()
            }
            is DataSetUiState.Unavailable -> {
                bottomSheetMessage = viewState.message
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            DataSetMapContent(
                cameraPositionState = cameraPositionState,
                onMapLoaded = { zoomEnabled = true },
                settingSatelliteView = settingSatelliteView
            ) { /* Content in following lambda */
                viewState.feature?.let { feature ->
                    val coordsList =
                        feature.geometry.coordsListPolygon(
                            polyType = PolygonType.MultiPolygon
                        )
                    coordsList.forEach { innerList ->
                        latLngList.addAll(innerList.flatten())
                    }
                    if (latLngList.size > 1) {
                        isEnabled.add(2,zoomEnabled)
                        menuLabels.add(
                            2,stringResource(
                                R.string.menu_zoom_current
                            )
                        )
                        onClickActions.add(
                            2
                        ) {
                            setLatLngBounds = true
                        }
                        latLngList.forEachIndexed { index, latLng ->
                            masterBuilder.include(latLng)
                            if (
                                firstLoad
                                &&
                                index == latLngList.lastIndex
                            ) {
                                firstLoad = false
                                setLatLngBounds = true
                            }
                        }
                    }
                    polygonContent(
                        coordsList,
                        feature,
                        onClickPolygon,
                        /* All polygons for [SpeedZoneEntity] items
                           are treated as [PolygonType.MultiPolygon] */
                        PolygonType.MultiPolygon,
                        /* Single item: yes */
                        true
                    )
                }
            }
        }
    }
}