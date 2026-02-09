package com.michaelrmossman.onroad.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.enum.DataSetType
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.util.TextUtils.getUnavailableText
import com.michaelrmossman.onroad.util.headerText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetHeaderRow(
    dataset: DataSetEntity,
    // fontWeight: FontWeight,
    onDismissRequest: () -> Unit,
    paddingVertical: Dp,
    modifier: Modifier = Modifier,
    feature: Feature? = null
) {
    val headerText = when (feature) {
        null -> getUnavailableText()
        else -> feature.headerText(dataset)
    }
    val iconPadding = dimensionResource(R.dimen.padding_small)
    val iconSize = dimensionResource(R.dimen.icon_size_small)

    Row(
        modifier = modifier.padding(top = paddingVertical),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = headerText,
            modifier = Modifier
                .padding(
                    horizontal = dimensionResource(
                        R.dimen.padding_list_item
                    )
                )
                .weight(1F),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        IconButton(
            modifier = Modifier
                .padding(horizontal = iconPadding)
                .size(iconSize),
            onClick = { onDismissRequest() }
        ) {
            Icon(
                painter = painterResource(
                    R.drawable.outline_close_24
                ),
                contentDescription = stringResource(
                    R.string.bottom_sheet_dismiss_desc
                )
            )
        }
    }
}