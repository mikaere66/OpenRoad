package com.michaelrmossman.onroad.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.enum.DataSetType
import com.michaelrmossman.onroad.navigation.CurrentScreen
import com.michaelrmossman.onroad.ui.datasets.DataSetListScreen
import com.michaelrmossman.onroad.ui.datasets.DataSetMapScreen
import com.michaelrmossman.onroad.ui.datasets.DataSetViewModel
import com.michaelrmossman.onroad.ui.features.FeatureListScreen
import com.michaelrmossman.onroad.ui.features.FeatureDetailsScreen
import com.michaelrmossman.onroad.ui.settings.SettingsScreen
import com.michaelrmossman.onroad.ui.rcas.EventUrlListScreen
import com.michaelrmossman.onroad.ui.speed.SpeedReasonListScreen
import com.michaelrmossman.onroad.ui.speed.SpeedNameListScreen
import com.michaelrmossman.onroad.ui.speed.SpeedZoneListScreen
import com.michaelrmossman.onroad.ui.speed.SpeedZoneMapScreen

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun OnRoadApp(
    layoutDirection: LayoutDirection,
    onClickLocateDbFile: () -> Unit,
    onLongClickNoMap: (Int) -> Unit,
    windowWidthSize: WindowWidthSizeClass,
    windowHeightSize: WindowHeightSizeClass
) {
    val onRoadViewModel: OnRoadViewModel = viewModel()

    val adaptiveInfo = currentWindowAdaptiveInfo()
    val directive = remember(adaptiveInfo) {
        calculatePaneScaffoldDirective(adaptiveInfo)
            .copy(horizontalPartitionSpacerSize = 0.dp)
    }
    val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>(
        directive = directive
    )

    NavDisplay(
        backStack = onRoadViewModel.backStack,
        entryDecorators = listOf(
            /* Add the default decorators, for
               managing scenes/saving state */
            rememberSaveableStateHolderNavEntryDecorator(),
            // Then add viewModel store decorator
            rememberViewModelStoreNavEntryDecorator()
        ),
        onBack = { onRoadViewModel.pop() },
        sceneStrategy = listDetailStrategy,

        entryProvider = entryProvider {
            /* Entries in alphabetical order, by CurrentScreen key */

            entry<CurrentScreen.AppSettings> {
                SettingsScreen(
                    onClickBackButton = {
                        onRoadViewModel.home()
                    },
                    onClickLocateDbFile = onClickLocateDbFile
                )
            }

            /* Feature screens called directly from DataSetList have
               viewModel scoped to that screen, to fix lazyListState */
            entry<CurrentScreen.DataSetList> {
                DataSetListScreen(
                    layoutDirection = layoutDirection,
                    onClickDataSet = { dataset ->
                        onRoadViewModel.put(
                            when (DataSetType.valueOf(dataset.dataType)) {
                                DataSetType.EventUrls -> {
                                    CurrentScreen.EventUrlList(dataset)
                                }
                                DataSetType.SpeedZone -> {
                                    CurrentScreen.SpeedNameList(dataset)
                                }
                                else -> CurrentScreen.FeatureList(dataset)
                            }
                        )
                    },
                    onLongClickDataSet = { dataset ->
                        when (DataSetType.valueOf(dataset.dataType)) {
                            DataSetType.EventUrls -> {
                                onLongClickNoMap(
                                    R.string.dataset_list_no_event_urls_map
                                )
                            }
                            DataSetType.SpeedZone -> {
                                onLongClickNoMap(
                                    R.string.dataset_list_no_overview_map
                                )
                            }
                            else -> onRoadViewModel.put(
                                CurrentScreen.DataSetMap(
                                    dataset = dataset,
                                    directFromHomeScreen = true
                                )
                            )
                        }
                    },
                    onClickSettingsButton = {
                        onRoadViewModel.put(
                            CurrentScreen.AppSettings
                        )
                    },
                    datasetViewModel = viewModel(
                        factory = DataSetViewModel.Factory()
                    )
                )
            }

            entry<CurrentScreen.DataSetMap> { currentScreen ->
                DataSetMapScreen(
                    dataset = currentScreen.dataset,
                    datasetViewModel = viewModel(
                        factory = DataSetViewModel.Factory(
                            dataset = currentScreen.dataset
                        )
                    ), /* Modifier is for Loading, etc. screens */
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .fillMaxSize(),
                    onClickBackButton = {
                        when (currentScreen.directFromHomeScreen) {
                            true -> onRoadViewModel.home()
                            else -> onRoadViewModel.pop()
                        }
                    }
                )
            }

            entry<CurrentScreen.EventUrlList> { currentScreen ->
                val datasetViewModel = viewModel<DataSetViewModel>(
                    factory = DataSetViewModel.Factory(
                        dataset = currentScreen.dataset
                    )
                )
                datasetViewModel.setRcaTotal()
                EventUrlListScreen(
                    dataset = currentScreen.dataset,
                    datasetViewModel = datasetViewModel,
                    onClickBackButton = { onRoadViewModel.home() }
                )
            }

            entry<CurrentScreen.FeatureDetails> { currentScreen ->
                FeatureDetailsScreen(
                    dataset = currentScreen.dataset,
                    datasetListState = currentScreen.datasetListState,
                    initialPage = currentScreen.initialPage,
                    onClickBackButton = { onRoadViewModel.pop() },
                    windowWidthSize = windowWidthSize
                )
            }

            entry<CurrentScreen.FeatureList> { currentScreen ->
                FeatureListScreen(
                    dataset = currentScreen.dataset,
                    datasetViewModel = viewModel(
                        factory = DataSetViewModel.Factory(
                            dataset = currentScreen.dataset
                        )
                    ), /* Modifier is for Loading, etc. screens */
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .fillMaxSize(),
                    onClickBackButton = { onRoadViewModel.home() },
                    onClickFeature = { dataset, datasetListState, index ->
                        onRoadViewModel.put(
                            CurrentScreen.FeatureDetails(
                                dataset = dataset,
                                datasetListState = datasetListState,
                                initialPage = index
                            )
                        )
                    },
                    onClickMapButton = { dataset ->
                        onRoadViewModel.put(
                            CurrentScreen.DataSetMap(
                                dataset = dataset,
                                directFromHomeScreen = false
                            )
                        )
                    }
                )
            }

            entry<CurrentScreen.SpeedNameList> { currentScreen ->
                SpeedNameListScreen(
                    dataset = currentScreen.dataset,
                    datasetViewModel = viewModel(
                        factory = DataSetViewModel.Factory(
                            dataset = currentScreen.dataset
                        )
                    ),
                    onClickBackButton = { onRoadViewModel.home() },
                    onClickSpeedName = { dataset, datasetListState, name ->
                        onRoadViewModel.put(
                            CurrentScreen.SpeedReasonList(
                                dataset = dataset,
                                datasetListState = datasetListState,
                                speedName = name
                            )
                        )
                    },
                    // onLongClickSpeedName = { /* TODO */ }
                )
            }

            entry<CurrentScreen.SpeedReasonList> { currentScreen ->
                val datasetViewModel = viewModel<DataSetViewModel>(
                    factory = DataSetViewModel.Factory(
                        dataset = currentScreen.dataset,
                        // listState = currentScreen.datasetListState
                    )
                )
                datasetViewModel.setCurrentSpeedName(
                    speedName = currentScreen.speedName.rcaZoneReferenceName,
                    update = true
                )
                SpeedReasonListScreen(
                    dataset = currentScreen.dataset,
                    datasetViewModel = datasetViewModel,
                    onClickBackButton = { onRoadViewModel.pop() },
                    onClickSpeedReason = { dataset, datasetListState, reason ->
                        onRoadViewModel.put(
                            CurrentScreen.SpeedZoneList(
                                dataset = dataset,
                                datasetListState = datasetListState,
                                speedReason = reason
                            )
                        )
                    },
                    // onLongClickSpeedReason = { /* TODO */ },
                    speedName = currentScreen.speedName
                )
            }

            entry<CurrentScreen.SpeedZoneList> { currentScreen ->
                val datasetViewModel = viewModel<DataSetViewModel>(
                    factory = DataSetViewModel.Factory(
                        dataset = currentScreen.dataset,
                        listState = currentScreen.datasetListState
                    )
                )
                datasetViewModel.setCurrentSpeedReason(
                    currentScreen.speedReason.reasonName
                )
                datasetViewModel.getFeaturesFromDb()
                SpeedZoneListScreen(
                    dataset = currentScreen.dataset,
                    datasetViewModel = datasetViewModel,
                    onClickBackButton = { onRoadViewModel.pop() },
                    onClickFeature = { dataset, datasetListState, index ->
                        onRoadViewModel.put(
                            CurrentScreen.FeatureDetails(
                                dataset = dataset,
                                datasetListState = datasetListState,
                                initialPage = index
                            )
                        )
                    },
                    onLongClickFeature = { dataset, datasetListState, feature ->
                        onRoadViewModel.put(
                            CurrentScreen.SpeedZoneMap(
                                dataset = dataset,
                                datasetListState = datasetListState,
                                feature = feature
                            )
                        )
                    }
                )
            }

            entry<CurrentScreen.SpeedZoneMap> { currentScreen ->
                val datasetViewModel = viewModel<DataSetViewModel>(
                    factory = DataSetViewModel.Factory(
                        dataset = currentScreen.dataset,
                        // listState = currentScreen.datasetListState
                    )
                )
                datasetViewModel.getSpeedZoneCoordinates(
                    feature = currentScreen.feature
                )
                SpeedZoneMapScreen(
                    dataset = currentScreen.dataset,
                    datasetViewModel = datasetViewModel,
                    /* Modifier is for Loading, etc. screens */
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .fillMaxSize(),
                    onClickBackButton = { onRoadViewModel.pop() }
                )
            }
        }
    )
}