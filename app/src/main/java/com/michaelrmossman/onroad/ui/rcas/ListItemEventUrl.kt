package com.michaelrmossman.onroad.ui.rcas

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.RcaNameEntity

@Composable
fun ListItemEventUrl(
    onClickRcaName: (RcaNameEntity) -> Unit,
    onLongClickRcaName: (RcaNameEntity) -> Unit,
    paddingHorizontal: Dp,
    paddingVertical: Dp,
    rcaNameEntity: RcaNameEntity,
    /* Modifier used by all [RcaNameEntity] text items */
    modifier: Modifier = Modifier
) {
    val drawableId = when (rcaNameEntity.eventXyz) {
        null -> R.drawable.outline_open_in_new_24
        else -> R.drawable.outline_tips_and_updates_24
    }
    val iconPadding = dimensionResource(R.dimen.padding_small)
    val stringId = when (rcaNameEntity.eventXyz) {
        null -> R.string.rca_open_in_browser
        else -> R.string.rca_link_additional_info
    }

    Card(
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(
                R.dimen.card_elevation
            )
        ),
        modifier = Modifier.combinedClickable(
            onClick = { onClickRcaName(rcaNameEntity) },
            onLongClick = {
                onLongClickRcaName(rcaNameEntity)
            }
        ),
        shape = RoundedCornerShape(
            dimensionResource(R.dimen.card_corner_shape)
        )
    ) {
        Column(
            modifier = Modifier.padding(
                end = paddingHorizontal,
                start = paddingHorizontal,
                top = paddingVertical
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.padding_small)
            )
        ) {
            Text(
                fontWeight = FontWeight.Bold,
                modifier = modifier.fillMaxWidth(),
                text = rcaNameEntity.rcaName
            )
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    contentDescription = stringResource(stringId),
                    modifier = Modifier.padding(
                        bottom = iconPadding,
                        start = iconPadding,
                        top = iconPadding
                    ),
                    painter = painterResource(drawableId)
                )
                Text(
                    modifier = Modifier
                        .padding(
                            end = paddingHorizontal,
                            start = paddingHorizontal
                        )
                        .weight(1F),
                    text = when (
                        val eventXyz = rcaNameEntity.eventXyz
                    ) {
                        null -> stringResource(
                            R.string.rca_open_in_browser
                        )
                        else -> eventXyz
                    }
                )
            }
        }
    }
}