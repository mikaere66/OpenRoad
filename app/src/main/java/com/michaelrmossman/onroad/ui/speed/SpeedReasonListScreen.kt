package com.michaelrmossman.onroad.ui.speed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.data.SpeedNameEntity
import com.michaelrmossman.onroad.objects.SpeedReason
import com.michaelrmossman.onroad.state.DataSetListState
import com.michaelrmossman.onroad.ui.components.TwoLineAppBar
import com.michaelrmossman.onroad.ui.datasets.DataSetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeedReasonListScreen(
    dataset: DataSetEntity,
    datasetViewModel: DataSetViewModel,
    onClickBackButton: () -> Unit,
    onClickSpeedReason: (
        DataSetEntity, DataSetListState, SpeedReason
    ) -> Unit,
    // onLongClickSpeedReason: () -> Unit,
    speedName: SpeedNameEntity,
    modifier: Modifier = Modifier
) {
    val lazyListState = rememberLazyListState()
    val paddingHorizontal = dimensionResource(
        R.dimen.padding_mini
    )
    val paddingVertical = dimensionResource(
        R.dimen.padding_small
    )
    val spacingVertical = dimensionResource(
        R.dimen.padding_small
    )
    val viewState by
        datasetViewModel.datasetListState.collectAsStateWithLifecycle()

    Scaffold(topBar = {
        TwoLineAppBar(
            // actions = {},
            onClickBackButton = onClickBackButton,
            stringId = R.string.dataset_title,
            subtitle = stringResource(
                R.string.speed_zone_reason_subtitle,
                speedName.rcaZoneReferenceName,
                viewState.reasons.sumOf { reason ->
                    reason.reasonCited
                }
            )
        )
    }) { contentPadding ->

        LazyColumn(
            contentPadding = contentPadding,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier
                .fillMaxSize()
                .padding(
                    horizontal = paddingHorizontal,
                    vertical = paddingVertical
                ),
            state = lazyListState,
            verticalArrangement = Arrangement.spacedBy(
                spacingVertical
            )
        ) {

            itemsIndexed(
                items = viewState.reasons
            ) { _, speedReason ->

                ListItemSpeedReason(
                    modifier = Modifier.fillMaxWidth(),
                    onClickSpeedReason = { speedReason ->
                        onClickSpeedReason(
                            dataset,
                            viewState,
                            speedReason
                        )
                    },
                    // onLongClickSpeedReason = { /* TODO */ },
                    speedReason = speedReason
                )
            }
        }
    }
}