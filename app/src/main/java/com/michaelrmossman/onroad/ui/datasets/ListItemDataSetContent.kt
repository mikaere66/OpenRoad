package com.michaelrmossman.onroad.ui.datasets

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.enum.DataSetType
import com.michaelrmossman.onroad.util.fromHtml
import com.michaelrmossman.onroad.util.IconUtils.getDataSetIconId
import com.michaelrmossman.onroad.util.IntegerUtils.getMaxLines
import com.michaelrmossman.onroad.util.highlightWords

@Composable
fun ListItemDataSetContent(
    dataset: DataSetEntity,
    fullText: Boolean,
    modifier: Modifier = Modifier
) {
    val datasetTitles = stringArrayResource(R.array.dataset_titles)
    val datasetTitle = datasetTitles[dataset.id]
    val datasetTitleText = stringResource(
        R.string.dataset_list_item,
        datasetTitle
    )
    val description = stringResource(
        R.string.dataset_description,
        dataset.description
    ).fromHtml()
    val descriptionMaxLines = getMaxLines(fullText)
    val descriptionText = when (DataSetType.valueOf(dataset.dataType)) {
        DataSetType.RcaBridgeRest -> {
            description.highlightWords("Description","local")
        }
        DataSetType.ShBridgeRest -> {
            description.highlightWords("Description","highway")
        }
        else -> buildAnnotatedString { append(description) }
    }
    val drawableId = getDataSetIconId(dataset.id)
    val iconPadding = dimensionResource(R.dimen.padding_mini)

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(drawableId),
            modifier = Modifier.padding(
                bottom = iconPadding,
                top = iconPadding,
                end = iconPadding
            ),
            contentDescription = stringResource(
                R.string.dataset_icon_desc
            )
        )
        Text(
            text = datasetTitleText.fromHtml(),
            modifier = Modifier
                .padding(
                    dimensionResource(R.dimen.padding_list_item)
                )
                .weight(1F)
        )
    }

    Text(
        text = descriptionText,
        maxLines = descriptionMaxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.padding(
            dimensionResource(R.dimen.padding_list_item)
        )
    )
}