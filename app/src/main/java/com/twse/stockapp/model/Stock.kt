package com.twse.stockapp.model

/**
 * 合併三支 API 後的個股資訊
 * 數值欄位在來源缺值（空字串、"--"）時為 null, 由 UI 決定如何顯示
 */
data class Stock(
    val code: String,
    val name: String,
    val openingPrice: Double?,
    val highestPrice: Double?,
    val lowestPrice: Double?,
    val closingPrice: Double?,
    val change: Double?,
    val monthlyAveragePrice: Double?,
    val tradeVolume: Long?,
    val tradeValue: Long?,
    val transactionCount: Long?,
    val peRatio: Double?,
    val dividendYield: Double?,
    val pbRatio: Double?,
)
