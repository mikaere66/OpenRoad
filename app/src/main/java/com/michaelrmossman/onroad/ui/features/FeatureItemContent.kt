package com.michaelrmossman.onroad.ui.features

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.enum.PropertyType
import com.michaelrmossman.onroad.model.Feature
import com.michaelrmossman.onroad.util.fromHtml
import com.michaelrmossman.onroad.util.headerText

@Composable
fun FeatureItemContent(
    dataset: DataSetEntity,
    feature: Feature,
    modifier: Modifier = Modifier
) {
    val headerText = feature.headerText(dataset)

    Text(
        text = headerText,
        modifier = modifier
    )

    /* Refer to EOF in Properties::class.java for iterator() */
    for ((stringId, pair) in feature.properties.iterator()) {
        pair.first?.let { property ->
            /* e.g. ShBridgeRest label "roadWidth" has empty space */
            if (property.toString().trim().isNotBlank()) {
                /* Each evCharge "connectors list" item
                   is surrounded by "curly" brackets */
                @Suppress("USELESS_CAST")
                val propertyFormatted = when (
                    (pair.second == PropertyType.String)
                    &&
                    ((property as String).contains("{")
                    ||
                    (property as String).contains("}"))
                ) {
                    true -> (property as String).replace(
                        "{","<BR>"
                    ).replace(
                        "}",String()
                    )
                    else -> property
                }
                Text(
                    modifier = modifier,
                    text = stringResource(
                        R.string.feature_format,
                        stringResource(stringId),
                        propertyFormatted
                    ).fromHtml()
                )
            }
        }
    }
}