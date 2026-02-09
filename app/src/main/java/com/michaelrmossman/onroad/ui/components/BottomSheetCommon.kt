package com.michaelrmossman.onroad.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.enum.DataSetType
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.ui.features.ListItemAreaEventContent
import com.michaelrmossman.onroad.ui.features.ListItemEvChargingContent
import com.michaelrmossman.onroad.ui.features.ListItemRcaBridgeRestContent
import com.michaelrmossman.onroad.ui.features.ListItemRcaRoadRestContent
import com.michaelrmossman.onroad.ui.features.MapIconProgInclContent
import com.michaelrmossman.onroad.ui.features.ListItemStatHiWayRestContent
import com.michaelrmossman.onroad.ui.features.ListItemTrafficMonSiteContent
import com.michaelrmossman.onroad.ui.speed.ListItemSpeedZoneContent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetCommon(
    dataset: DataSetEntity,
    onDismissRequest: () -> Unit,
    /* Modifier used by all [Feature] text items */
    modifier: Modifier = Modifier,
    feature: Feature? = null,
    message: String = String()
) {
    val bottomSheetState = rememberModalBottomSheetState()
    val paddingHorizontal = dimensionResource(R.dimen.padding_horizontal)
    val paddingVertical = dimensionResource(R.dimen.padding_vertical)
    val spacingVertical = dimensionResource(R.dimen.spacing_vertical)

    ModalBottomSheet(
        onDismissRequest = { onDismissRequest() },
        sheetState = bottomSheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = paddingHorizontal
                ),
            verticalArrangement = Arrangement.spacedBy(spacingVertical)
        ) {
            BottomSheetHeaderRow(
                dataset = dataset,
                feature = feature,
                // fontWeight = FontWeight.Bold,
                onDismissRequest = onDismissRequest,
                paddingVertical = paddingVertical
            )

            when (feature) {
                null -> Text(
                    modifier = modifier,
                    text = message
                )
                else -> when (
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
                        MapIconProgInclContent(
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
        }
    }
}