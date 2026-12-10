package com.twse.stockapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.twse.stockapp.model.SortOption
import com.twse.stockapp.model.Stock
import com.twse.stockapp.ui.stocklist.toUi
import com.twse.stockapp.usecase.GetStocksUseCase
import com.twse.stockapp.usecase.SortStocksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StockListViewModel @Inject constructor(
    private val getStocks: GetStocksUseCase,
    private val sortStocks: SortStocksUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(StockListState())
    val state: StateFlow<StockListState> = _state.asStateFlow()

    private val _events = Channel<StockListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** 原始（未排序）資料, 排序條件變更時重新計算 UI List */
    private var allStocks: List<Stock> = emptyList()

    private var loadJob: Job? = null

    init {
        onIntent(StockListIntent.Load)
    }

    fun onIntent(intent: StockListIntent) {
        when (intent) {
            StockListIntent.Load -> load(isRefresh = false)
            StockListIntent.Refresh -> load(isRefresh = true)
            StockListIntent.OpenSortSheet -> _state.update { it.copy(isSortSheetVisible = true) }
            StockListIntent.DismissSortSheet -> _state.update { it.copy(isSortSheetVisible = false) }
            is StockListIntent.SelectSort -> applySort(intent.option)
            is StockListIntent.SelectStock -> _state.update { it.copy(selectedStock = intent.stock) }
            StockListIntent.DismissStockDetail -> _state.update { it.copy(selectedStock = null) }
        }
    }

    private fun load(isRefresh: Boolean) {
        if (loadJob?.isActive == true) return
        _state.update {
            if (isRefresh) it.copy(isRefreshing = true) else it.copy(isLoading = true, hasError = false)
        }
        loadJob = viewModelScope.launch {
            getStocks().fold(
                onSuccess = { data ->
                    allStocks = data.stocks
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            hasError = false,
                            stocks = sortedUi(it.sortOption),
                        )
                    }
                    if (data.isPartial) _events.send(StockListEvent.PartialData)
                },
                onFailure = {
                    val hasData = allStocks.isNotEmpty()
                    _state.update {
                        it.copy(isLoading = false, isRefreshing = false, hasError = !hasData)
                    }
                    if (hasData) _events.send(StockListEvent.RefreshFailed)
                },
            )
        }
    }

    private fun applySort(option: SortOption) {
        _state.update {
            it.copy(sortOption = option, isSortSheetVisible = false, stocks = sortedUi(option))
        }
    }

    private fun sortedUi(option: SortOption) = sortStocks(allStocks, option).map { it.toUi() }
}
