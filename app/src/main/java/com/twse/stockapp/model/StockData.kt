package com.twse.stockapp.model

/**
 * 一次載入的結果
 */
data class StockData(
    val stocks: List<Stock>,
    val isPartial: Boolean = false,
)
