package com.michaelrmossman.onroad.ui.features

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.enum.DataSetType
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.ui.speed.ListItemSpeedZoneContent

@Composable
fun FeatureListItemContent(
    dataset: DataSetEntity,
    feature: Feature,
    /* Modifier used by all [Feature] text items */
    modifier: Modifier = Modifier
) {
    when (
        DataSetType.valueOf(dataset.dataType)
    ) {
        DataSetType.AreaEvent -> {
            ListItemAreaEventContent(
                feature = feature,
                fullText = false,
                modifier = modifier
            )
        }
        DataSetType.EvCharging -> {
            ListItemEvChargingContent(
                feature = feature,
                fullText = false,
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
            ListItemSpeedZoneContent(
                feature = feature,
                modifier = modifier
            )
        }
        DataSetType.TrafficSite -> {
            ListItemTrafficMonSiteContent(
                feature = feature,
                modifier = modifier
            )
        }
    }
}