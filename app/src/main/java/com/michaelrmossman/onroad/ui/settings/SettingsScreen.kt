package com.michaelrmossman.onroad.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.ui.components.BottomSheetSpeedZoneDb
import com.michaelrmossman.onroad.ui.components.DynamicActionMenu
import com.michaelrmossman.onroad.ui.components.TwoLineAppBar
import com.michaelrmossman.onroad.util.DialogUtils.ConfirmResetSettingsDialog
import com.michaelrmossman.onroad.util.actualPath
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onClickBackButton: () -> Unit,
    onClickLocateDbFile: () -> Unit
) {
    var clearSpeedZoneCoords by remember { mutableStateOf(false) }
    var databaseActualPath by remember { mutableStateOf(String()) }
    var databasePathValid by remember { mutableStateOf(false) }
    var dbExternalCoordsCount by remember { mutableIntStateOf(0) }
    var dbExternalIdsCount by remember { mutableIntStateOf(0) }
    var dbInternalCoordsCount by remember { mutableIntStateOf(0) }
    var dbInternalIdsCount by remember { mutableIntStateOf(0) }
    val isButtonEnabled by remember { derivedStateOf {
        dbInternalCoordsCount > 0 && dbInternalIdsCount > 0
    } }
    val settingViewModel: SettingViewModel = viewModel(
        factory = SettingViewModel.Factory
    )
    val settingDisablePopups by
        settingViewModel.settingDisablePopups.observeAsState()
    val settingSatelliteView by
        settingViewModel.settingSatelliteView.observeAsState()
    val scrollState = rememberScrollState()
    val settingsNotDefault by remember {
        derivedStateOf {
            (settingDisablePopups != null && settingDisablePopups != 0)
            ||
            (settingSatelliteView != null && settingSatelliteView != 0)
        }
    }
    var showDbBottomSheet by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    val speedZonesNotDefault by remember {
        derivedStateOf {
            databasePathValid
            ||
            (dbInternalCoordsCount > 0
            &&
            dbInternalIdsCount > 0)
        }
    }

    LaunchedEffect(key1 = clearSpeedZoneCoords) {
        if (clearSpeedZoneCoords) {
            if (settingViewModel.clearSpeedZoneCoords() > 0) {
                dbInternalCoordsCount = 0
                dbInternalIdsCount = 0
            }
            clearSpeedZoneCoords = false
        }
    }

    LaunchedEffect(key1 = Unit) {
        val databasePath = settingViewModel.getDatabasePath()
        val actualPath = databasePath?.actualPath()
        databasePathValid = (
            actualPath != null
            &&
            File(actualPath).exists()
        )
        if (databasePathValid) {
            actualPath?.let { path ->
                databaseActualPath = path
            }
        }

        dbExternalCoordsCount = settingViewModel.getExtCoordsCount()
        dbExternalIdsCount = settingViewModel.getExtIdsCount()
        dbInternalCoordsCount = settingViewModel.getIntCoordsCount()
        dbInternalIdsCount = settingViewModel.getSpeedZoneCount()
    }

    if (showDbBottomSheet) {
        BottomSheetSpeedZoneDb(
            isButtonEnabled = isButtonEnabled,
            extDbIdsCount = dbExternalIdsCount,
            extDbZoneCount = dbExternalCoordsCount,
            externalDbPath = databaseActualPath,
            intDbIdsCount = dbInternalCoordsCount,
            intDbZoneCount = dbInternalIdsCount,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    dimensionResource(R.dimen.padding_list_item)
                ),
            onConfirmClearIntDb = {
                clearSpeedZoneCoords = true
            },
            onConfirmDeleteExtDb = {
                if (File(databaseActualPath).delete()) {
                    databaseActualPath = String()
                    databasePathValid = false
                    dbExternalCoordsCount = 0
                    settingViewModel.resetSpeedZoneCount()
                }
            },
            onDismissRequest = {
                showDbBottomSheet = false
            }
        )
    }

    if (showResetDialog) {
        ConfirmResetSettingsDialog(
            onClickConfirm = {
                showResetDialog = false
                settingViewModel.resetAllSettings()
                onClickBackButton()
            },
            onClickDismiss = { showResetDialog = false }
        )
    }

    val isEnabled = listOf(
        speedZonesNotDefault,
        true,
        settingsNotDefault
    )
    val menuLabels = listOf(
        R.string.menu_check_database,
        R.string.menu_locate_database,
        R.string.menu_restore_settings
    ).map { stringId ->
        stringResource(stringId)
    }
    val onClickActions = listOf(
        { showDbBottomSheet = true },
        { onClickLocateDbFile() },
        { showResetDialog = true }
    )

    Scaffold(
        topBar = {
            TwoLineAppBar(
                actions = {
                    DynamicActionMenu(
                        isEnabled = isEnabled,
                        menuLabels = menuLabels,
                        onClickActions = onClickActions
                    )
                },
                onClickBackButton = onClickBackButton,
                stringId = R.string.app_name,
                subtitle = stringResource(R.string.menu_settings_desc)
            )
        }
    ) { contentPadding ->

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.spacing_vertical)
            ),
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    bottom = contentPadding.calculateBottomPadding(),
                    top = contentPadding.calculateTopPadding()
                )
                .verticalScroll(scrollState)
        ) {

            settingDisablePopups?.let { disable ->
                /* Note no HorizontalDivider */
                SettingSwitch(
                    firstItem = true,
                    onSwitch = { isChecked ->
                        settingViewModel.setDisablePopups(
                            disable = isChecked
                        )
                    },
                    settingStringId = R.string.setting_disable_popups,
                    switchedOn = disable
                )
            }

            settingSatelliteView?.let { satellite ->
                SettingDivider()

                SettingSwitch(
                    firstItem = false,
                    onSwitch = { isChecked ->
                        settingViewModel.setSatelliteView(
                            satellite = isChecked
                        )
                    },
                    settingStringId = R.string.setting_show_satellite_view,
                    switchedOn = satellite
                )
            }
        }
    }
}

@Composable
fun SettingDivider(
    modifier: Modifier = Modifier
) {
    val dividerPadding = dimensionResource(R.dimen.padding_small)

    HorizontalDivider(
        modifier = modifier.padding(vertical = dividerPadding)
    )
}

@Composable
fun SettingSwitch(
    firstItem: Boolean,
    onSwitch: (Int) -> Unit,
    @StringRes settingStringId: Int,
    switchedOn: Int,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true
) {
    val paddingHorizontalRow = dimensionResource(R.dimen.padding_small)
    val paddingHorizontalText = dimensionResource(R.dimen.padding_mini)
    val paddingVerticalNone = dimensionResource(R.dimen.padding_none)
    val paddingVerticalMedium = dimensionResource(R.dimen.padding_medium)
    var switchItemSwitchedOn by rememberSaveable {
        mutableStateOf(switchedOn > 0)
    }

    Row(
        modifier = modifier.padding(
            end = paddingHorizontalRow,
            start = paddingHorizontalRow,
            top = when (firstItem) {
                true -> paddingVerticalMedium
                else -> paddingVerticalNone
            }
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            modifier = Modifier
                .padding(horizontal = paddingHorizontalText)
                .weight(1F),
            text = stringResource(settingStringId)
        )
        Switch(
            checked = switchItemSwitchedOn,
            enabled = isEnabled,
            onCheckedChange = { isChecked ->
                switchItemSwitchedOn = isChecked
                onSwitch(
                    when (isChecked) {
                        true -> 1
                        else -> 0
                    }
                )
            },
            thumbContent = when (switchItemSwitchedOn) {
                false -> null
                else -> {
                    {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(
                                SwitchDefaults.IconSize
                            )
                        )
                    }
                }
            }
        )
    }
}