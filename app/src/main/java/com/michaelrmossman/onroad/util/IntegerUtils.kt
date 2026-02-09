package com.michaelrmossman.onroad.util

import androidx.annotation.DimenRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.integerResource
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

/**
 * Integer util functions used throughout the app
 */
object IntegerUtils {

    @Composable
    fun getMaxLines(fullText: Boolean): Int =
        when (fullText) {
            true -> Int.MAX_VALUE // Details
            else -> integerResource( // List
                id = R.integer.summary_max_lines
            )
        }
}