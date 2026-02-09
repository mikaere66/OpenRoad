package com.michaelrmossman.onroad.ui.features

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.util.fromHtml

@Composable
fun ListItemTrafficMonSiteContent(
    feature: Feature,
    /* Modifier used by all [Feature]
       text items, EXCEPT inside Row */
    modifier: Modifier = Modifier
) {
    val descriptionText = stringResource(
        R.string.dataset_description,
        feature.properties.description
    ).fromHtml()

    val lanes = feature.properties.lane
    val laneText = pluralStringResource(
        R.plurals.feature_traffic_mon_lanes,
        when (lanes) {
            "Both" -> 2
            else   -> 1
        },
        lanes
    ).fromHtml()
    val equipmentText = stringResource(
        R.string.feature_traffic_mon_equip,
        feature.properties.equipmentCurrent
    ).fromHtml()

    Text(
        text = descriptionText,
        modifier = modifier
    )
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = laneText
        )
        Text(
            text = equipmentText,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1F)
        )
    }
}