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

    private val _effects = Channel<StockListEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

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
            val loaded = it.content as? StockListContent.Loaded
            if (isRefresh && loaded != null) {
                it.copy(content = loaded.copy(isRefreshing = true))
            } else {
                it.copy(content = StockListContent.Loading)
            }
        }
        loadJob = viewModelScope.launch {
            getStocks().fold(
                onSuccess = { data ->
                    allStocks = data.stocks
                    _state.update {
                        it.copy(content = StockListContent.Loaded(sortedUi(it.sortOption)))
                    }
                    if (data.isPartial) _effects.send(StockListEffect.PartialData)
                },
                onFailure = {
                    val hasData = allStocks.isNotEmpty()
                    _state.update {
                        it.copy(
                            content = if (hasData) {
                                StockListContent.Loaded(sortedUi(it.sortOption))
                            } else {
                                StockListContent.Error
                            },
                        )
                    }
                    if (hasData) _effects.send(StockListEffect.RefreshFailed)
                },
            )
        }
    }

    private fun applySort(option: SortOption) {
        _state.update {
            val loaded = it.content as? StockListContent.Loaded
            it.copy(
                sortOption = option,
                isSortSheetVisible = false,
                content = loaded?.copy(stocks = sortedUi(option)) ?: it.content,
            )
        }
    }

    private fun sortedUi(option: SortOption) = sortStocks(allStocks, option).map { it.toUi() }
}
