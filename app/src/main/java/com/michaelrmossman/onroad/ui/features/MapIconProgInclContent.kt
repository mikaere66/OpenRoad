package com.michaelrmossman.onroad.ui.features

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.util.ColorUtils.randomlyGeneratedColors
import com.michaelrmossman.onroad.util.MAP_POLYGON_FILL_ALPHA
import com.michaelrmossman.onroad.util.TextUtils.getUndefinedText
import com.michaelrmossman.onroad.util.fromHtml
import com.michaelrmossman.onroad.util.locationText

@Composable
fun MapIconProgInclContent(
    feature: Feature,
    /* Modifier used by all [Feature] text items */
    modifier: Modifier = Modifier
) {
    val colors = randomlyGeneratedColors(
        alpha = MAP_POLYGON_FILL_ALPHA
    )
    val colorId = colors[feature.properties.objectId]
    val iconPaddingHorizontalEnd = dimensionResource(R.dimen.padding_mini)
    val iconPaddingHorizontalStart = dimensionResource(R.dimen.padding_micro)
    val iconPaddingVertical = dimensionResource(R.dimen.padding_mini)

    val tlaText = stringResource(
        R.string.feature_tla_name_1,
        feature.properties.tlaName
        ?:
        getUndefinedText()
    ).fromHtml()

    val locationText = feature.locationText().fromHtml()

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.icons_lib_place_24),
            modifier = Modifier
                .size(dimensionResource(R.dimen.icon_size_huge))
                .padding(
                    bottom = iconPaddingVertical,
                    end = iconPaddingHorizontalEnd,
                    start = iconPaddingHorizontalStart,
                    top = iconPaddingVertical
                ),
            contentDescription = stringResource(
                R.string.rca_prog_incl_desc
            ),
            tint = Color(colorId)
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = tlaText,
                modifier = modifier
            )
            Text(
                text = locationText,
                modifier = modifier
            )
        }
    }
}