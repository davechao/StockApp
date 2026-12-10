package com.twse.stockapp.ui.stocklist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.twse.stockapp.R
import com.twse.stockapp.model.SortOption
import com.twse.stockapp.ui.components.SortBottomSheet
import com.twse.stockapp.ui.components.StockCard
import com.twse.stockapp.ui.components.StockCardSkeleton
import com.twse.stockapp.ui.components.entranceAnimation
import com.twse.stockapp.ui.components.StockDetailDialog
import com.twse.stockapp.viewmodel.StockListContent
import com.twse.stockapp.viewmodel.StockListEffect
import com.twse.stockapp.viewmodel.StockListIntent
import com.twse.stockapp.viewmodel.StockListState
import com.twse.stockapp.viewmodel.StockListViewModel

const val SKELETON_TEST_TAG = "stock_list_skeleton"

private const val SKELETON_COUNT = 6
private val CARD_MIN_WIDTH = 360.dp
private const val ENTRANCE_ANIMATED_ITEMS = 8

@Composable
fun StockListRoute(
    viewModel: StockListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val refreshFailedMessage = stringResource(R.string.error_refresh_failed)
    val partialDataMessage = stringResource(R.string.warning_partial_data)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                StockListEffect.RefreshFailed -> snackbarHostState.showSnackbar(refreshFailedMessage)
                StockListEffect.PartialData -> snackbarHostState.showSnackbar(partialDataMessage)
            }
        }
    }

    StockListScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockListScreen(
    state: StockListState,
    snackbarHostState: SnackbarHostState,
    onIntent: (StockListIntent) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.title_stock_list)) },
                actions = {
                    IconButton(
                        onClick = { onIntent(StockListIntent.OpenSortSheet) }
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.action_sort))
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when (val content = state.content) {
            StockListContent.Loading -> SkeletonList(innerPadding)
            StockListContent.Error -> CenteredBox(innerPadding) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.error_load_failed))
                    TextButton(
                        onClick = { onIntent(StockListIntent.Load) }
                    ) {
                        Text(stringResource(R.string.action_retry))
                    }
                }
            }
            is StockListContent.Loaded -> if (content.stocks.isEmpty()) {
                CenteredBox(innerPadding) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.empty_stock_list))
                        TextButton(onClick = { onIntent(StockListIntent.Load) }) {
                            Text(stringResource(R.string.action_reload))
                        }
                    }
                }
            } else {
                PullToRefreshBox(
                    isRefreshing = content.isRefreshing,
                    onRefresh = { onIntent(StockListIntent.Refresh) },
                    modifier = Modifier.padding(innerPadding).fillMaxSize(),
                ) {
                    StockList(
                        stocks = content.stocks,
                        sortOption = state.sortOption,
                        onIntent = onIntent,
                    )
                }
            }
        }
    }

    if (state.isSortSheetVisible) {
        SortBottomSheet(
            selected = state.sortOption,
            onSelect = { onIntent(StockListIntent.SelectSort(it)) },
            onDismiss = { onIntent(StockListIntent.DismissSortSheet) },
        )
    }
    state.selectedStock?.let {
        StockDetailDialog(
            stock = it,
            onDismiss = { onIntent(StockListIntent.DismissStockDetail) }
        )
    }
}

@Composable
private fun StockList(
    stocks: List<StockUi>,
    sortOption: SortOption,
    onIntent: (StockListIntent) -> Unit
) {
    val gridState = rememberLazyGridState()
    val animatedCodes = remember { mutableSetOf<String>() }

    var entrancePlayed by rememberSaveable { mutableStateOf(false) }
    var lastSortOption by remember { mutableStateOf(sortOption) }

    LaunchedEffect(Unit) { entrancePlayed = true }

    LaunchedEffect(sortOption) {
        if (sortOption != lastSortOption) {
            lastSortOption = sortOption
            gridState.scrollToItem(0)
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = CARD_MIN_WIDTH),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(
            items = stocks,
            key = { _, stock -> stock.code }
        ) { index, stock ->
            val playEntrance = remember {
                entrancePlayed.not() && animatedCodes.add(stock.code) && index < ENTRANCE_ANIMATED_ITEMS
            }
            StockCard(
                stock = stock,
                onClick = { onIntent(StockListIntent.SelectStock(stock)) },
                modifier = Modifier
                    .animateItem()
                    .entranceAnimation(enabled = playEntrance, staggerIndex = index),
            )
        }
    }
}

@Composable
private fun SkeletonList(padding: PaddingValues) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = CARD_MIN_WIDTH),
        modifier = Modifier.fillMaxSize().padding(padding).testTag(SKELETON_TEST_TAG),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = false,
    ) {
        items(SKELETON_COUNT) { StockCardSkeleton() }
    }
}

@Composable
private fun CenteredBox(
    padding: PaddingValues,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
