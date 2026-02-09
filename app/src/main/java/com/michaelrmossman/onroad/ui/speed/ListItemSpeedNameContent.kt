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
import com.michaelrmossman.onroad.data.SpeedNameEntity
import com.michaelrmossman.onroad.util.IconUtils.getSpeedNameIconId
import com.michaelrmossman.onroad.util.formatWithCommas
import com.michaelrmossman.onroad.util.fromHtml

@Composable
fun ListItemSpeedNameContent(
    speedName: SpeedNameEntity,
    modifier: Modifier = Modifier
) {
    val districtNameText = stringResource(
        R.string.speed_zone_list_item,
        speedName.rcaZoneReferenceName
    )
    val drawableId = getSpeedNameIconId(speedName.gridIndex)
    val iconPadding = dimensionResource(R.dimen.padding_mini)
    val zonesIncludedText = stringResource(
        R.string.speed_zone_item_count,
        speedName.zonesIncluded.formatWithCommas()
    )
    val zoneLocales = stringArrayResource(R.array.speed_locales)
    val zoneLocale = zoneLocales[speedName.gridIndex]
    val zoneLocaleText = stringResource(
        R.string.speed_zone_location,
        zoneLocale
    )

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = districtNameText.fromHtml(),
            modifier = modifier
                .padding(
                    dimensionResource(R.dimen.padding_list_item)
                )
                .weight(1F)
        )
        Icon(
            painter = painterResource(drawableId),
            modifier = Modifier.padding(
                horizontal = iconPadding
            ),
            contentDescription = stringResource(
                R.string.dataset_icon_desc
            )
        )
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(
            dimensionResource(R.dimen.padding_list_item)
        )
    ) {
        Text(
            text = zonesIncludedText.fromHtml(),
            modifier = Modifier.weight(1F)
        )
        Text(
            text = zoneLocaleText.fromHtml(),
            textAlign = TextAlign.End
        )
    }
}