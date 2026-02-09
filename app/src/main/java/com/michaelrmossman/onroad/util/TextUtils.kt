package com.michaelrmossman.onroad.util

import androidx.annotation.DimenRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.sp
import com.michaelrmossman.onroad.OnRoadApplication.Companion.instance
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.model.Feature
import java.util.Comparator

/**
 * Text utility functions used throughout the app
 */
object TextUtils {

    @Composable
    @ReadOnlyComposable
    fun fontDimensionResource(@DimenRes id: Int) =
        dimensionResource(id = id).value.sp

    fun getDatasetMapLoadingStringId(fromFile: Boolean): Int {
        return when (fromFile) {
            true -> R.string.loading_from_file
            else -> R.string.loading_from_nzta
        }
    }

    @Composable
    fun getFeaturesSubtitle(
        dataset : DataSetEntity,
        features: List<Feature>,
        featTemp: List<Feature>
    ) : String {
        return when (featTemp.isEmpty()) {
            true -> stringResource(
                R.string.dataset_subtitle,
                dataset.title,
                features.size
            )
            else -> stringResource(
                R.string.dataset_subtitle_filtered,
                dataset.title,
                features.size,
                featTemp.size
            )
        }
    }

    fun getSpeedZoneMapLoadingStringId(fromExt: Boolean): Int {
        return when (fromExt) {
            true -> R.string.loading_from_ext_db
            else -> R.string.loading_from_int_db
        }
    }

    @Composable
    fun getUnavailableText(): AnnotatedString =
        stringResource(R.string.dataset_unavailable).fromHtml()

    @Composable
    fun getUndefinedText(): String =
        stringResource(R.string.text_undefined)

    val fromEndComparator = Comparator<Feature> { f1, f2 ->
        val address1 = f1.properties.address.replaceEnz().reversed()
        val address2 = f2.properties.address.replaceEnz().reversed()
        /* Compare "trimmed" and reversed
           versions of the two strings */
        address1.compareTo(address2)
    }
}