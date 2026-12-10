package com.twse.stockapp.ui.stocklist

import com.twse.stockapp.model.Stock
import java.util.Locale

/** 漲跌趨勢, 台股：紅漲綠跌。 */
enum class Trend { UP, DOWN, FLAT }

data class StockUi(
    val code: String,
    val name: String,
    val openingPrice: String,
    val closingPrice: String,
    val closingTrend: Trend,
    val highestPrice: String,
    val lowestPrice: String,
    val change: String,
    val changeTrend: Trend,
    val monthlyAveragePrice: String,
    val transactionCount: String,
    val tradeVolume: String,
    val tradeValue: String,
    val peRatio: String,
    val dividendYield: String,
    val pbRatio: String,
)

const val EMPTY_VALUE = "--"

fun Stock.toUi(): StockUi = StockUi(
    code = code,
    name = name,
    openingPrice = openingPrice.formatDecimal(),
    closingPrice = closingPrice.formatDecimal(),
    closingTrend = trendOf(closingPrice, monthlyAveragePrice),
    highestPrice = highestPrice.formatDecimal(),
    lowestPrice = lowestPrice.formatDecimal(),
    change = change.formatDecimal(showSign = true),
    changeTrend = trendOf(change, 0.0),
    monthlyAveragePrice = monthlyAveragePrice.formatDecimal(),
    transactionCount = transactionCount.formatInteger(),
    tradeVolume = tradeVolume.formatInteger(),
    tradeValue = tradeValue.formatInteger(),
    peRatio = peRatio.formatDecimal(),
    dividendYield = dividendYield.formatDecimal(),
    pbRatio = pbRatio.formatDecimal(),
)

internal fun trendOf(value: Double?, base: Double?): Trend = when {
    value == null || base == null -> Trend.FLAT
    value > base -> Trend.UP
    value < base -> Trend.DOWN
    else -> Trend.FLAT
}

internal fun Double?.formatDecimal(showSign: Boolean = false): String = when {
    this == null -> EMPTY_VALUE
    showSign -> String.format(Locale.US, "%+,.2f", this)
    else -> String.format(Locale.US, "%,.2f", this)
}

internal fun Long?.formatInteger(): String =
    this?.let { String.format(Locale.US, "%,d", it) } ?: EMPTY_VALUE
