package com.michaelrmossman.onroad.ui.rcas

import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.ui.components.BottomSheetDescription
import com.michaelrmossman.onroad.ui.components.DynamicActionMenu
import com.michaelrmossman.onroad.ui.components.TwoLineAppBar
import com.michaelrmossman.onroad.ui.datasets.DataSetViewModel
import com.michaelrmossman.onroad.util.DialogUtils.FilterByDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventUrlListScreen(
    dataset: DataSetEntity,
    datasetViewModel: DataSetViewModel,
    onClickBackButton: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lazyListState = rememberLazyListState()
    val paddingHorizontal = dimensionResource(R.dimen.padding_horizontal)
    val paddingVertical = dimensionResource(R.dimen.padding_vertical)
    val rcaNames by
        datasetViewModel.rcaNames.observeAsState(initial = emptyList())
    val settingFilterUrlsBy by
        datasetViewModel.settingFilterUrlsBy.observeAsState(initial = 0)
    var showBottomSheetDescription by remember { mutableStateOf(false) }
    var showFilterByDialog by remember { mutableStateOf(false) }
    val toast = Toast.makeText(
        context, R.string.rca_no_further_info, Toast.LENGTH_LONG
    )
    val uriHandler = LocalUriHandler.current
    val viewState by
        datasetViewModel.datasetListState.collectAsStateWithLifecycle()

    if (showBottomSheetDescription) {
        BottomSheetDescription(
            dataset = dataset,
            onDismissRequest = { showBottomSheetDescription = false }
        )
    }
    if (showFilterByDialog) {
        FilterByDialog(
            currentSelection = settingFilterUrlsBy,
            filterByListItems = stringArrayResource(
                R.array.filter_urls_by
            ).toList(),
            onClickConfirm = { filterUrlsBy ->
                showFilterByDialog = false
                datasetViewModel.setFilterUrlsBy(
                    filterUrlsBy
                )
            },
            onClickDismiss = { showFilterByDialog = false },
            stringId = R.string.menu_filter_urls_by
        )
    }

    /* DynamicActionMenu Items */
    val isEnabled = List(2) { true }
    val menuLabels = listOf(
        R.string.menu_dataset_desc,
        R.string.menu_filter_urls_by
    ).map { stringId ->
        stringResource(stringId)
    }
    val onClickActions = listOf(
        {
            showBottomSheetDescription = true
        },
        {
            showFilterByDialog = true
        }
    )
    /* End DynamicActionMenu */

    val subtitle = stringResource(R.string.rca_urls_subtitle)
    val subtitleText = when (settingFilterUrlsBy) {
        0 -> stringResource(
            R.string.dataset_subtitle,
            subtitle,
            rcaNames.size
        )
        else -> stringResource(
            R.string.dataset_subtitle_filtered,
            subtitle,
            rcaNames.size,
            viewState.rcaTotal
        )
    }

    Scaffold(topBar = {
        TwoLineAppBar(
            actions = {
                DynamicActionMenu(
                    isEnabled = isEnabled,
                    menuLabels = menuLabels,
                    onClickActions = onClickActions
                )
            },
            onClickBackButton = onClickBackButton,
            stringId = R.string.dataset_title,
            subtitle = subtitleText
//            stringResource(
//                R.string.rca_urls_subtitle,
//                rcaNames.size
//            )
        )
    }) { contentPadding ->

        EventUrlList(
            contentPadding = contentPadding,
            datasetLazyListState = lazyListState,
            modifier = modifier.padding(
                bottom = paddingVertical,
                end = paddingHorizontal,
                start = paddingHorizontal
            ),
            onClickRcaName = { rcaNameEntity ->
                toast.show()
            },
            onLongClickRcaName = { rcaNameEntity ->
                uriHandler.openUri(rcaNameEntity.eventsUrl)
            },
            paddingHorizontal = paddingHorizontal,
            paddingVertical = paddingVertical,
            rcaNames = rcaNames
        )
    }
}