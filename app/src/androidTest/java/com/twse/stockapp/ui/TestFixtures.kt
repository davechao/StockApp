package com.twse.stockapp.ui

import androidx.test.platform.app.InstrumentationRegistry
import com.twse.stockapp.ui.stocklist.StockUi
import com.twse.stockapp.ui.stocklist.Trend

fun string(id: Int, vararg args: Any): String {
    val context = InstrumentationRegistry.getInstrumentation().targetContext
    return if (args.isEmpty()) context.getString(id) else context.getString(id, *args)
}

fun stockUi(
    code: String = "2330",
    name: String = "台積電",
) = StockUi(
    code = code, name = name,
    openingPrice = "1,000.00", closingPrice = "1,010.00", closingTrend = Trend.UP,
    highestPrice = "1,015.00", lowestPrice = "998.00",
    change = "+10.00", changeTrend = Trend.UP, monthlyAveragePrice = "990.50",
    transactionCount = "52,310", tradeVolume = "30,123,456", tradeValue = "30,420,000,000",
    peRatio = "22.10", dividendYield = "1.50", pbRatio = "6.30",
)
