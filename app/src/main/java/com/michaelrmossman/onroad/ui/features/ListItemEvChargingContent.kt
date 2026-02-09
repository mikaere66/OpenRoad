package com.michaelrmossman.onroad.ui.features

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.util.IntegerUtils.getMaxLines
import com.michaelrmossman.onroad.util.fromHtml

@Composable
fun ListItemEvChargingContent(
    feature: Feature,
    fullText: Boolean,
    /* Modifier used by all [Feature] text items */
    modifier: Modifier = Modifier
) {
    val chargeStationNameText = stringResource(
        R.string.feature_charge_stn_name,
        feature.properties.name
    ).fromHtml()

    val addressMaxLines = getMaxLines(fullText)
    val chargeStationAddrText = stringResource(
        R.string.feature_charge_stn_addr,
        feature.properties.address
    ).fromHtml()

    Text(
        text = chargeStationNameText,
        modifier = modifier
    )
    Text(
        text = chargeStationAddrText,
        maxLines = addressMaxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}