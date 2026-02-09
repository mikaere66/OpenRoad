package com.michaelrmossman.onroad.ui.datasets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.michaelrmossman.onroad.R
import com.michaelrmossman.onroad.data.DataSetEntity
import com.michaelrmossman.onroad.ui.components.SettingsButton
import com.michaelrmossman.onroad.util.IconUtils.getDataSetIconId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataSetListScreen(
    datasetViewModel: DataSetViewModel,
    layoutDirection: LayoutDirection,
    onClickDataSet: (DataSetEntity) -> Unit,
    onLongClickDataSet: (DataSetEntity) -> Unit,
    onClickSettingsButton: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lazyListState = rememberLazyListState()
    val paddingHorizontal = dimensionResource(
        R.dimen.padding_mini
    )
    val paddingIcon = dimensionResource(
        R.dimen.main_icon_padding
    )
    val paddingVertical = dimensionResource(
        R.dimen.padding_small
    )
    val spacingVertical = dimensionResource(
        R.dimen.padding_small
    )
    val viewState by
        datasetViewModel.datasetListState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                actions = {
                    SettingsButton(
                        onClickSettingsButton = onClickSettingsButton
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor =
                        MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor =
                        MaterialTheme.colorScheme.onPrimaryContainer
                ),
                navigationIcon = {
                    Icon(
                        painter = painterResource(
                            getDataSetIconId(0)
                        ),
                        contentDescription = stringResource(
                            R.string.app_icon_desc
                        ),
                        modifier = Modifier.padding(
                            end = when (layoutDirection) {
                                LayoutDirection.Ltr -> 0.dp
                                LayoutDirection.Rtl -> paddingIcon
                            },
                            start = when (layoutDirection) {
                                LayoutDirection.Ltr -> paddingIcon
                                LayoutDirection.Rtl -> 0.dp
                            }
                        ),
                        tint = colorResource(R.color.splash_icon_color)
                    )
                },
                title = {
                    Text(
                        text = stringResource(R.string.app_alias),
                        modifier = Modifier.padding(
                            horizontal = paddingHorizontal
                        ),
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            )
        }
    ) { contentPadding ->

        LazyColumn(
            contentPadding = contentPadding,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier
                .fillMaxSize()
                .padding(
                    horizontal = paddingHorizontal,
                    vertical = paddingVertical
                ),
            state = lazyListState,
            verticalArrangement = Arrangement.spacedBy(
                spacingVertical
            )
        ) {

            itemsIndexed(
                items = viewState.datasets
            ) { _, dataset ->

                ListItemDataSet(
                    dataset = dataset,
                    modifier = Modifier.fillMaxWidth(),
                    onClickDataSet = {
                        onClickDataSet(dataset)
                    },
                    onLongClickDataSet = {
                        onLongClickDataSet(dataset)
                    }
                )
            }
        }
    }
}