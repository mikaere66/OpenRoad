package com.michaelrmossman.onroad.ui.features

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.state.DataSetListState
import com.michaelrmossman.onroad.ui.components.TwoLineAppBar
import com.michaelrmossman.onroad.util.TextUtils.getFeaturesSubtitle

@Composable
fun FeatureDetailsScreen(
    dataset: DataSetEntity,
    datasetListState: DataSetListState,
    initialPage: Int,
    onClickBackButton: () -> Unit,
    windowWidthSize: WindowWidthSizeClass
) {
    val features = datasetListState.features
    val paddingHorizontal = dimensionResource(R.dimen.padding_horizontal)
    val paddingVertical = dimensionResource(R.dimen.padding_vertical)

    datasetListState.dataset?.let { dataset ->

        Scaffold(
            topBar = {
                TwoLineAppBar(
                    onClickBackButton = { onClickBackButton() },
                    stringId = when (windowWidthSize) {
                        WindowWidthSizeClass.Compact -> {
                            R.string.dataset_title
                        }
                        /* Pass zero as titleId for larger screens,
                           to indicate NO navigation or title text */
                        else -> 0
                    },
                    subtitle = when (windowWidthSize) {
                        WindowWidthSizeClass.Compact -> {
//                            stringResource(
//                                R.string.dataset_subtitle,
//                                dataset.title,
//                                features.size
//                            )
                            getFeaturesSubtitle(
                                dataset = dataset,
                                features = datasetListState.features,
                                featTemp = datasetListState.featTemp
                            )
                        }
                        else -> null
                    }
                )
            }
        ) { contentPadding ->

            val content: (@Composable (Feature) -> Unit) = { feature ->
                FeatureItemPage(
                    dataset = dataset,
                    feature = feature,
                    modifier = Modifier.fillMaxSize(),
                    paddingHorizontal = paddingHorizontal,
                    paddingValues = contentPadding,
                    paddingVertical = paddingVertical
                )
            }
            when (windowWidthSize == WindowWidthSizeClass.Compact) {
                true -> {
                    var pageIndex by rememberSaveable {
                        mutableIntStateOf(initialPage)
                    }
                    val pagerState = rememberPagerState(
                        initialPage = pageIndex,
                        pageCount = { features.size }
                    )
                    LaunchedEffect(pagerState) {
                        // Collect from the snapshotFlow reading the currentPage
                        snapshotFlow { pagerState.currentPage }.collect { page ->
                            /* Store current index as pageIndex, in case of
                               activity recreation, e.g. screen rotation */
                            pageIndex = page
                        }
                    }
                    HorizontalPager(
                        state = pagerState,
                        pageSpacing = dimensionResource(
                            R.dimen.padding_page_spacing
                        ),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                horizontal = paddingHorizontal,
                                vertical = paddingVertical
                            )
                    ) { page ->
                        content(features[page])
                    }
                }
                else -> content(features[initialPage])
            }
        }
    }
}