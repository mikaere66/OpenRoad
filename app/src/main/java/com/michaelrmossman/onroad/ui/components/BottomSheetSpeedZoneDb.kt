package com.michaelrmossman.onroad.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.database.DATABASE_FILE_NAME
import com.michaelrmossman.onroad.util.DialogUtils.CommonSimpleDialog
import com.michaelrmossman.onroad.util.FileUtils.getInternalDbPath
import com.michaelrmossman.onroad.util.HumanizeUtils.formatAsFileSize
import com.michaelrmossman.onroad.util.formatWithCommas
import com.michaelrmossman.onroad.util.fromHtml
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetSpeedZoneDb(
    isButtonEnabled: Boolean,
    extDbIdsCount: Int,
    extDbZoneCount: Int,
    externalDbPath : String,
    intDbIdsCount: Int,
    intDbZoneCount: Int,
    onConfirmClearIntDb : () -> Unit,
    onConfirmDeleteExtDb: () -> Unit,
    onDismissRequest: () -> Unit,
    /* Modifier used by all text items, except header */
    modifier: Modifier = Modifier
) {
    if (externalDbPath.isNotBlank()) { // Just for safety
        val bottomSheetState = rememberModalBottomSheetState()
        val headerText = stringResource(R.string.speed_limit_bs_title)
        val iconPadding = dimensionResource(R.dimen.padding_small)
        val iconSize = dimensionResource(R.dimen.icon_size_small)
        val paddingHorizontal = dimensionResource(R.dimen.padding_horizontal)
        val paddingVertical = dimensionResource(R.dimen.padding_vertical)
        val scrollState = rememberScrollState()
        val spacingVertical = dimensionResource(R.dimen.spacing_vertical)

        val externalDbFile = File(externalDbPath)
        val externalDbExists = externalDbFile.exists()
        val externalDbSize = when (externalDbExists) {
            false -> 0
            else -> externalDbFile.length()
        }
        val externalDbPathText = stringResource(
            R.string.speed_limit_bs_external,
            externalDbPath
        )
        val extDbIdsText = pluralStringResource(
            R.plurals.speed_limit_bs_common_zones,
            extDbIdsCount,
            extDbIdsCount.formatWithCommas()
        )
        val extDbZonesText = stringResource(
            R.string.speed_limit_bs_ext_rows,
            extDbZoneCount.formatWithCommas()
        )
        val externalDbDiskGbText = stringResource(
            R.string.speed_limit_bs_ext_space,
            externalDbSize.formatAsFileSize
        )
        var showConfirmDeleteDb by remember { mutableStateOf(false) }
        val onClickDeleteExtDb = { showConfirmDeleteDb = true }
        if (showConfirmDeleteDb) {
            CommonSimpleDialog(
                onClickConfirm = {
                    showConfirmDeleteDb = false
                    onConfirmDeleteExtDb()
                },
                onClickDismiss = { showConfirmDeleteDb = false },
                confirmId = R.string.dialog_confirm,
                dismissId = R.string.dialog_cancel,
                textId = R.string.speed_limit_bs_delete_confirm,
                titleId = R.string.speed_limit_bs_delete
            )
        }

        val context = LocalContext.current
        val internalDbFile = File(
            getInternalDbPath(context,DATABASE_FILE_NAME)
        )
        val internalDbSize = internalDbFile.length()
        val internalDbRowsText = stringResource(
            R.string.speed_limit_bs_int_rows,
            intDbIdsCount.formatWithCommas()
        )
        val internalDbZonesText = pluralStringResource(
            R.plurals.speed_limit_bs_common_zones,
            intDbZoneCount,
            intDbZoneCount.formatWithCommas()
        )
        val internalDbDiskGbText = stringResource(
            R.string.speed_limit_bs_int_space,
            internalDbSize.formatAsFileSize
        )
        var showConfirmClearDb by remember { mutableStateOf(false) }
        val onClickClearIntDb = { showConfirmClearDb = true }
        if (showConfirmClearDb) {
            CommonSimpleDialog(
                onClickConfirm = {
                    showConfirmClearDb = false
                    onConfirmClearIntDb()
                },
                onClickDismiss = { showConfirmClearDb = false },
                confirmId = R.string.dialog_confirm,
                dismissId = R.string.dialog_cancel,
                textId = R.string.speed_limit_bs_clear_confirm,
                titleId = R.string.speed_limit_bs_clear
            )
        }

        ModalBottomSheet(
            onDismissRequest = { onDismissRequest() },
            sheetState = bottomSheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = paddingHorizontal
                    )
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(
                    spacingVertical
                )
            ) {

                Row(
                    modifier = modifier.padding(top = paddingVertical),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        headerText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .padding(
                                horizontal = dimensionResource(
                                    R.dimen.padding_list_item
                                )
                            )
                            .weight(1F)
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

                Text(
                    text = externalDbPathText.fromHtml(),
                    modifier = modifier
                )
                Text(
                    text = extDbZonesText.fromHtml(),
                    modifier = modifier
                )
                Text(
                    text = extDbIdsText.fromHtml(),
                    modifier = modifier
                )
                Text(
                    text = externalDbDiskGbText.fromHtml(),
                    modifier = modifier
                )
                Button(onClick = { onClickDeleteExtDb() }) {
                    Text(stringResource(R.string.speed_limit_bs_delete))
                }
                HorizontalDivider(
                    modifier = Modifier.padding(
                        dimensionResource(R.dimen.padding_micro)
                    )
                )
                Text(
                    text = internalDbRowsText.fromHtml(),
                    modifier = modifier
                )
                Text(
                    text = internalDbZonesText.fromHtml(),
                    modifier = modifier
                )
                Text(
                    text = internalDbDiskGbText.fromHtml(),
                    modifier = modifier
                )
                Button(
                    enabled = isButtonEnabled,
                    onClick = { onClickClearIntDb() }
                ) {
                    Text(stringResource(R.string.speed_limit_bs_clear))
                }
            }
        }
    }
}