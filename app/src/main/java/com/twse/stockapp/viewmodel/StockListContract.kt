package com.twse.stockapp.viewmodel

import com.twse.stockapp.model.SortOption
import com.twse.stockapp.ui.stocklist.StockUi

data class StockListState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val stocks: List<StockUi> = emptyList(),
    val sortOption: SortOption = SortOption.Default,
    val isSortSheetVisible: Boolean = false,
    val selectedStock: StockUi? = null,
    val hasError: Boolean = false,
)

sealed interface StockListIntent {
    data object Load : StockListIntent
    data object Refresh : StockListIntent
    data object OpenSortSheet : StockListIntent
    data object DismissSortSheet : StockListIntent
    data class SelectSort(val option: SortOption) : StockListIntent
    data class SelectStock(val stock: StockUi) : StockListIntent
    data object DismissStockDetail : StockListIntent
}

sealed interface StockListEvent {
    data object RefreshFailed : StockListEvent

    /** 載入成功，但月平均價或估值 API 失敗，部分欄位會顯示 --。 */
    data object PartialData : StockListEvent
}
