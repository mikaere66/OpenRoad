package com.michaelrmossman.onroad.ui.features

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.util.TextUtils.getUndefinedText
import com.michaelrmossman.onroad.util.fromHtml
import com.michaelrmossman.onroad.util.locationText

@Composable
fun ListItemRcaProgInclContent(
    feature: Feature,
    /* Modifier used by all [Feature] text items */
    modifier: Modifier = Modifier
) {
    val tlaText = stringResource(
        R.string.feature_tla_name_1,
        feature.properties.tlaName
        ?:
        getUndefinedText()
    ).fromHtml()

    val locationText = feature.locationText().fromHtml()

    Text(
        text = tlaText,
        modifier = modifier
    )
    Text(
        text = locationText,
        modifier = modifier
    )
}