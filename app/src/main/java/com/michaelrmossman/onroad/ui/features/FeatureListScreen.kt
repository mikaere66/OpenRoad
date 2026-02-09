package com.michaelrmossman.onroad.ui.features

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.enum.DataSetType
import com.michaelrmossman.onroad.enum.FilterByType
import com.michaelrmossman.onroad.state.DataSetListState
import com.michaelrmossman.onroad.state.DataSetUiState
import com.michaelrmossman.onroad.ui.ErrorScreen
import com.michaelrmossman.onroad.ui.InvalidScreen
import com.michaelrmossman.onroad.ui.LoadingScreen
import com.michaelrmossman.onroad.ui.NotFoundScreen
import com.michaelrmossman.onroad.ui.components.BottomSheetDescription
import com.michaelrmossman.onroad.ui.components.DynamicActionMenu
import com.michaelrmossman.onroad.ui.components.TwoLineAppBar
import com.michaelrmossman.onroad.ui.datasets.DataSetViewModel
import com.michaelrmossman.onroad.util.DialogUtils.FilterByDialog
import com.michaelrmossman.onroad.util.TextUtils.getFeaturesSubtitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureListScreen(
    dataset: DataSetEntity,
    datasetViewModel: DataSetViewModel,
    onClickBackButton: () -> Unit,
    onClickFeature: (DataSetEntity, DataSetListState, Int) -> Unit,
    onClickMapButton: (DataSetEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val paddingHorizontal = dimensionResource(R.dimen.padding_horizontal)
    val paddingVertical = dimensionResource(R.dimen.padding_vertical)
    val settingFilterEvsBy by
        datasetViewModel.settingFilterEvsBy.observeAsState(initial = 0)
    val settingFilterMonBy by
        datasetViewModel.settingFilterMonBy.observeAsState(initial = 0)
    val settingFilterRcaBy by
        datasetViewModel.settingFilterRcaBy.observeAsState(initial = 0)
    var showBottomSheetDescription by remember { mutableIntStateOf(0) }
    var showFilterByDialog by remember { mutableStateOf<FilterByType?>(null) }
    val viewState by
        datasetViewModel.datasetListState.collectAsStateWithLifecycle()

    if (showBottomSheetDescription == 1) {
        BottomSheetDescription(
            dataset = dataset,
            onDismissRequest = { showBottomSheetDescription = 0 }
        )
    }
    showFilterByDialog?.let { filterByType ->
        FilterByDialog(
            currentSelection = when (filterByType) {
                FilterByType.EvCharging  -> settingFilterEvsBy
                FilterByType.RcaBridgeRest -> settingFilterRcaBy
                FilterByType.TrafficSite -> settingFilterMonBy
            },
            filterByListItems = when (filterByType) {
                FilterByType.EvCharging -> viewState.evCities
                FilterByType.RcaBridgeRest -> viewState.rcaDists
                FilterByType.TrafficSite -> viewState.locales
            },
            onClickConfirm = { filterListBy ->
                showFilterByDialog = null
                datasetViewModel.setFilterListBy(
                    filterByType, filterListBy
                )
            },
            onClickDismiss = { showFilterByDialog = null },
            stringId = when (filterByType) {
                FilterByType.EvCharging -> R.string.menu_filter_ev_by
                FilterByType.RcaBridgeRest -> R.string.menu_filter_rca_by
                FilterByType.TrafficSite -> R.string.menu_filter_mon_by
            }
        )
    }

    /* DynamicActionMenu Items */
    val isEnabled = mutableListOf(
        true,
        true,
        (viewState.uiState != DataSetUiState.Downloading
        &&
        viewState.uiState != DataSetUiState.Unavailable)
    )
    val menuLabels = listOf(
        R.string.menu_dataset_desc,
        R.string.menu_update_list,
        when (viewState.featTemp.isEmpty()) {
            true -> R.string.menu_view_all_map
            else -> R.string.menu_view_filtered_map
        }
    ).map { stringId ->
        stringResource(stringId)
    }.toMutableList()
    val onClickActions = mutableListOf(
        {
            showBottomSheetDescription = 1
        },
        {
            datasetViewModel.getFeatureCollection(
                dataset = dataset,
                updateDataset = true
            )
        },
        {
            onClickMapButton(dataset)
        }
    )
    if (
        DataSetType.valueOf(dataset.dataType)
        ==
        DataSetType.EvCharging
    ) {
        isEnabled.add(0,viewState.uiState != DataSetUiState.Downloading)
        menuLabels.add(0,stringResource(R.string.menu_filter_ev_by))
        onClickActions.add(
            0
        ) { showFilterByDialog = FilterByType.EvCharging }
    } else if (
        DataSetType.valueOf(dataset.dataType)
        ==
        DataSetType.RcaBridgeRest
    ) {
        isEnabled.add(0,viewState.uiState != DataSetUiState.Downloading)
        menuLabels.add(0,stringResource(R.string.menu_filter_rca_by))
        onClickActions.add(
            0
        ) { showFilterByDialog = FilterByType.RcaBridgeRest }
    } else if (
        DataSetType.valueOf(dataset.dataType)
        ==
        DataSetType.TrafficSite
    ) {
        isEnabled.add(0,viewState.uiState != DataSetUiState.Downloading)
        menuLabels.add(0,stringResource(R.string.menu_filter_mon_by))
        onClickActions.add(
            0
        ) { showFilterByDialog = FilterByType.TrafficSite }
    }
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
            onClickBackButton = onClickBackButton,
            stringId = R.string.dataset_title,
            subtitle = getFeaturesSubtitle(
                dataset = dataset,
                features = viewState.features,
                featTemp = viewState.featTemp
            )
        )
    }) { contentPadding ->

        when (viewState.uiState) {
            DataSetUiState.Downloading -> LoadingScreen(
                modifier = modifier,
                stringId = R.string.loading_from_nzta
            )
            DataSetUiState.Error -> ErrorScreen(
                errorMessage = viewState.message,
                modifier = modifier,
                retryAction = {
                    datasetViewModel.setCurrentDataSet(dataset)
                }
            )
            DataSetUiState.Invalid -> InvalidScreen(
                modifier = modifier,
            )
            DataSetUiState.Loading -> LoadingScreen(
                modifier = modifier,
                stringId = R.string.loading_from_file
            )
            DataSetUiState.NotFound -> NotFoundScreen(
                dataset = dataset,
                modifier = modifier,
            )
            DataSetUiState.None,
            DataSetUiState.Success -> FeatureList(
                contentPadding = contentPadding,
                dataset = dataset,
                features = viewState.features,
                datasetLazyListState = 
                    datasetViewModel.datasetLazyListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        bottom = paddingVertical,
                        end = paddingHorizontal,
                        start = paddingHorizontal
                    ),
                onClickFeature = { feature ->
                    onClickFeature(
                        dataset,
                        viewState,
                        viewState.features.indexOf(feature)
                    )
                },
                paddingHorizontal = paddingHorizontal,
                paddingVertical = paddingVertical
            )
            DataSetUiState.Unavailable -> ErrorScreen(
                errorMessage = viewState.message,
                modifier = modifier /* No retry button */
            )
        }
    }
}