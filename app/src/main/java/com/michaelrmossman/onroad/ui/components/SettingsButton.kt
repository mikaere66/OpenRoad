package com.michaelrmossman.onroad.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.michaelrmossman.onroad.R

@Composable
fun SettingsButton(
    onClickSettingsButton: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true
) {
    IconButton(
        enabled = isEnabled,
        onClick = { onClickSettingsButton() },
        modifier = modifier
    ) {
        Icon(
            painter = painterResource(
                R.drawable.icons_lib_settings_24
            ),
            contentDescription = stringResource(
                R.string.menu_settings_desc
            )
        )
    }
}