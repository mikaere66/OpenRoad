package com.michaelrmossman.onroad.ui.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.enum.DataSetType
import com.michaelrmossman.onroad.model.Feature

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureItemPage(
    dataset: DataSetEntity,
    feature: Feature,
    paddingHorizontal: Dp,
    paddingValues: PaddingValues,
    paddingVertical: Dp,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Card(
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        modifier = modifier
            .fillMaxSize()
            .padding(paddingValues),
        shape = RoundedCornerShape(
            size = dimensionResource(R.dimen.card_corner_shape)
        )
    ) {
        Column(
            modifier = Modifier
                .padding(
                    horizontal = paddingHorizontal,
                    vertical = paddingVertical
                )
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.padding_small)
            )
        ) {

            when (
                DataSetType.valueOf(dataset.dataType)
            ) {
                DataSetType.AreaEvent -> {
                    ListItemAreaEventContent(
                        feature = feature,
                        fullText = true,
                        modifier = modifier
                    )
                }
                DataSetType.EvCharging -> {
                    ListItemEvChargingContent(
                        feature = feature,
                        fullText = true,
                        modifier = modifier
                    )
                }
                DataSetType.EventUrls -> {
                    /* Not used in this context */
                }
                DataSetType.RcaBridgeRest -> {
                    ListItemRcaBridgeRestContent(
                        feature = feature,
                        modifier = modifier
                    )
                }
                DataSetType.RcaRoadRest -> {
                    ListItemRcaRoadRestContent(
                        feature = feature,
                        modifier = modifier
                    )
                }
                DataSetType.RcaProgIncl -> {
                    ListItemRcaProgInclContent(
                        feature = feature,
                        modifier = modifier
                    )
                }
                DataSetType.ShBridgeRest -> {
                    ListItemStatHiWayRestContent(
                        feature = feature,
                        modifier = modifier
                    )
                }
                DataSetType.SpeedZone -> {
                    /* Not yet implemented */
                }
                DataSetType.TrafficSite -> {
                    ListItemTrafficMonSiteContent(
                        feature = feature,
                        modifier = modifier
                    )
                }
            }

            FeatureItemContent(
                dataset = dataset,
                feature = feature,
                modifier = modifier
            )
        }
    }
}