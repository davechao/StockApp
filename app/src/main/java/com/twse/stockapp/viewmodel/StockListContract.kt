package com.twse.stockapp.viewmodel

import com.twse.stockapp.model.SortOption
import com.twse.stockapp.ui.stocklist.StockUi

data class StockListState(
    val content: StockListContent = StockListContent.Loading,
    val sortOption: SortOption = SortOption.Default,
    val isSortSheetVisible: Boolean = false,
    val selectedStock: StockUi? = null,
)

sealed interface StockListContent {
    data object Loading : StockListContent
    data object Error : StockListContent
    data class Loaded(
        val stocks: List<StockUi>,
        val isRefreshing: Boolean = false,
    ) : StockListContent
}

sealed interface StockListIntent {
    data object Load : StockListIntent
    data object Refresh : StockListIntent
    data object OpenSortSheet : StockListIntent
    data object DismissSortSheet : StockListIntent
    data class SelectSort(val option: SortOption) : StockListIntent
    data class SelectStock(val stock: StockUi) : StockListIntent
    data object DismissStockDetail : StockListIntent
}

sealed interface StockListEffect {
    data object RefreshFailed : StockListEffect

    /** 載入成功, 但月平均價或估值 API 失敗, 部分欄位會顯示 -- */
    data object PartialData : StockListEffect
}
