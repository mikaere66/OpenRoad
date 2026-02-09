package com.michaelrmossman.onroad.ui.speed

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.util.TextUtils.getUndefinedText
import com.michaelrmossman.onroad.util.formatWithCommas
import com.michaelrmossman.onroad.util.fromHtml

@Composable
fun ListItemSpeedZoneContent(
    feature: Feature,
    modifier: Modifier = Modifier
) {
    val zoneNameText = stringResource(
        R.string.speed_limit_zone_name,
        feature.properties.speedLimitZoneName
        ?:
        getUndefinedText()
    )
    val speedLimitText = stringResource(
        R.string.speed_zone_val,
        feature.properties.speedLimitZoneValue
        ?:
        getUndefinedText()
    )
    val categoryText = stringResource(
        R.string.speed_zone_cat_name,
        feature.properties.speedCategoryName
        ?:
        getUndefinedText()
    )

    Text(
        text = zoneNameText.fromHtml(),
        modifier = modifier
            .padding(
                dimensionResource(R.dimen.padding_list_item)
            )
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(
            dimensionResource(R.dimen.padding_list_item)
        )
    ) {
        Text(
            text = speedLimitText.fromHtml(),
            modifier = Modifier.weight(1F)
        )
        Text(
            text = categoryText.fromHtml(),
            textAlign = TextAlign.End
        )
    }
}