package com.twse.stockapp.model

/**
 * 一次載入的結果。
 * [isPartial] 為 true 代表月平均價或估值 API 失敗，列表仍可顯示，但部分欄位會缺值。
 */
data class StockData(
    val stocks: List<Stock>,
    val isPartial: Boolean = false,
)
