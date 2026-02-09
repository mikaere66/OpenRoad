package com.michaelrmossman.onroad.ui.features

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.util.fromHtml
import com.michaelrmossman.onroad.util.TextUtils.getUndefinedText

@Composable
fun ListItemStatHiWayRestContent(
    feature: Feature,
    /* Modifier used by all [Feature] text items */
    modifier: Modifier = Modifier
) {
    val nameText = stringResource(
        R.string.feature_name,
        feature.properties.name
    ).fromHtml()

    val tlaText = stringResource(
        R.string.feature_tla_name_1,
        feature.properties.tlaName
        ?:
        getUndefinedText()
    ).fromHtml()

    Text(
        text = nameText,
        modifier = modifier
    )
    Text(
        text = tlaText,
        modifier = modifier
    )
}