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
fun ListItemAreaEventContent(
    feature: Feature,
    fullText: Boolean,
    /* Modifier used by all [Feature] text items */
    modifier: Modifier = Modifier
) {
    val locationAreaText = stringResource(
        R.string.feature_location_area,
        feature.properties.locationArea
    ).fromHtml()

    val commentsMaxLines = getMaxLines(fullText)
    val eventCommentsText = stringResource(
        R.string.feature_event_comments,
        feature.properties.eventComments
    ).fromHtml()

    Text(
        text = locationAreaText,
        modifier = modifier
    )
    Text(
        text = eventCommentsText,
        maxLines = commentsMaxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}