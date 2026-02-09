package com.michaelrmossman.onroad.ui.features

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.util.fromHtml

@Composable
fun ListItemRcaBridgeRestContent(
    feature: Feature,
    /* Modifier used by all [Feature] text items */
    modifier: Modifier = Modifier
) {
    val nameText = stringResource(
        R.string.feature_name,
        feature.properties.name
    ).fromHtml()

    val rcaText = stringResource(
        R.string.feature_rca_name,
        feature.properties.rcaName
    ).fromHtml()

    Text(
        text = nameText,
        modifier = modifier
    )
    Text(
        text = rcaText,
        modifier = modifier
    )
}