package com.michaelrmossman.onroad.ui.speed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.state.DataSetListState
import com.michaelrmossman.onroad.ui.components.TwoLineAppBar
import com.michaelrmossman.onroad.ui.datasets.DataSetViewModel
import com.michaelrmossman.onroad.util.TextUtils.getFeaturesSubtitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeedZoneListScreen(
    dataset: DataSetEntity,
    datasetViewModel: DataSetViewModel,
    onClickBackButton: () -> Unit,
    onClickFeature: (DataSetEntity, DataSetListState, Int) -> Unit,
    onLongClickFeature: (DataSetEntity, DataSetListState, Feature) -> Unit,
    modifier: Modifier = Modifier
) {
    val paddingHorizontal = dimensionResource(R.dimen.padding_horizontal)
    val paddingVertical = dimensionResource(R.dimen.padding_vertical)
    val spacingVertical = dimensionResource(R.dimen.spacing_vertical)
    val viewState by
        datasetViewModel.datasetListState.collectAsStateWithLifecycle()

    Scaffold(topBar = {
        TwoLineAppBar(
            onClickBackButton = onClickBackButton,
            stringId = R.string.dataset_title,
            subtitle = getFeaturesSubtitle(
                dataset = dataset,
                features = viewState.features,
                featTemp = viewState.featTemp
            )
        )
    }) { contentPadding ->

        LazyColumn(
            contentPadding = contentPadding,
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = paddingHorizontal,
                    vertical = paddingVertical
                ),
            state = datasetViewModel.datasetLazyListState,
            verticalArrangement = Arrangement.spacedBy(
                spacingVertical
            )
        ) {
            itemsIndexed(
                items = viewState.features
            ) { _, feature ->

                ListItemSpeedZone(
                    dataset = dataset,
                    feature = feature,
                    modifier = modifier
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
                    onLongClickFeature = { feature ->
                        onLongClickFeature(
                            dataset, viewState, feature
                        )
                    },
                    paddingHorizontal = paddingHorizontal,
                    paddingVertical = paddingVertical
                )
            }
        }
    }
}