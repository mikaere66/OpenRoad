package com.michaelrmossman.onroad.ui.speed

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.objects.SpeedReason
import com.michaelrmossman.onroad.util.formatWithCommas
import com.michaelrmossman.onroad.util.fromHtml

@Composable
fun ListItemSpeedReasonContent(
    speedReason: SpeedReason,
    modifier: Modifier = Modifier
) {
    val reasonNameText = stringResource(
        R.string.speed_zone_reason,
        speedReason.reasonName
        ?:
        stringResource(
            R.string.speed_zone_unspecified
        )
    )
    val reasonsCitedText = stringResource(
        R.string.speed_zone_item_count,
        speedReason.reasonCited.formatWithCommas()
    )

    Text(
        text = reasonNameText.fromHtml(),
        modifier = modifier.padding(
            dimensionResource(R.dimen.padding_list_item)
        )
    )
    Text(
        text = reasonsCitedText.fromHtml(),
        modifier = modifier.padding(
            dimensionResource(R.dimen.padding_list_item)
        )
    )
}