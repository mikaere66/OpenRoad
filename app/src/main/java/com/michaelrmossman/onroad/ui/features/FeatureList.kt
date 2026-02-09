package com.michaelrmossman.onroad.ui.features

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
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.model.Feature

@Composable
fun FeatureList(
    contentPadding: PaddingValues,
    dataset: DataSetEntity,
    datasetLazyListState: LazyListState,
    features: List<Feature>,
    onClickFeature: (Feature) -> Unit,
    paddingHorizontal: Dp,
    paddingVertical: Dp,
    /* Modifier used by all [Feature] text items */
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
            items = features
        ) { _, feature ->

            FeatureListItem(
                dataset = dataset,
                feature = feature,
                modifier = modifier,
                onClickFeature = onClickFeature,
                paddingHorizontal = paddingHorizontal,
                paddingVertical = paddingVertical
            )
        }
    }
}