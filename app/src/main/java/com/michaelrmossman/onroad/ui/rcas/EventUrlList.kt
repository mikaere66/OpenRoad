package com.michaelrmossman.onroad.ui.rcas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.RcaNameEntity

@Composable
fun EventUrlList(
    contentPadding: PaddingValues,
    datasetLazyListState: LazyListState,
    onClickRcaName: (RcaNameEntity) -> Unit,
    onLongClickRcaName: (RcaNameEntity) -> Unit,
    paddingHorizontal: Dp,
    paddingVertical: Dp,
    rcaNames: List<RcaNameEntity>,
    /* Modifier used by all [RcaNameEntity] text items */
    modifier: Modifier = Modifier
) {
    val spacingVertical = dimensionResource(R.dimen.spacing_vertical)

    LazyColumn(
        contentPadding = contentPadding,
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = paddingVertical),
        state = datasetLazyListState,
        verticalArrangement = Arrangement.spacedBy(
            spacingVertical
        )
    ) {
        itemsIndexed(
            items = rcaNames
        ) { _, rcaNameEntity ->

            ListItemEventUrl(
                modifier = modifier,
                onClickRcaName = onClickRcaName,
                onLongClickRcaName = onLongClickRcaName,
                paddingHorizontal = paddingHorizontal,
                paddingVertical = paddingVertical,
                rcaNameEntity = rcaNameEntity
            )
        }
    }
}