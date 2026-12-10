package com.twse.stockapp.repository

import com.twse.stockapp.api.dto.StockDayAvgDto
import com.twse.stockapp.api.dto.StockDayDto
import com.twse.stockapp.api.dto.ValuationDto
import com.twse.stockapp.model.Stock

internal fun String?.toDoubleOrNullSafe(): Double? =
    this?.trim()?.replace(",", "")?.toDoubleOrNull()

internal fun String?.toLongOrNullSafe(): Long? =
    this?.trim()?.replace(",", "")?.toLongOrNull()

internal fun mergeStocks(
    days: List<StockDayDto>,
    averages: List<StockDayAvgDto>,
    valuations: List<ValuationDto>,
): List<Stock> {
    val averageByCode = averages.mapNotNull { dto -> dto.code?.trim()?.let { it to dto } }.toMap()
    val valuationByCode = valuations.mapNotNull { dto -> dto.code?.trim()?.let { it to dto } }.toMap()

    return days.mapNotNull { day ->
        val code = day.code?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
        val average = averageByCode[code]
        val valuation = valuationByCode[code]
        Stock(
            code = code,
            name = day.name?.trim().orEmpty(),
            openingPrice = day.openingPrice.toDoubleOrNullSafe(),
            highestPrice = day.highestPrice.toDoubleOrNullSafe(),
            lowestPrice = day.lowestPrice.toDoubleOrNullSafe(),
            closingPrice = day.closingPrice.toDoubleOrNullSafe(),
            change = day.change.toDoubleOrNullSafe(),
            monthlyAveragePrice = average?.monthlyAveragePrice.toDoubleOrNullSafe(),
            tradeVolume = day.tradeVolume.toLongOrNullSafe(),
            tradeValue = day.tradeValue.toLongOrNullSafe(),
            transactionCount = day.transaction.toLongOrNullSafe(),
            peRatio = valuation?.peRatio.toDoubleOrNullSafe(),
            dividendYield = valuation?.dividendYield.toDoubleOrNullSafe(),
            pbRatio = valuation?.pbRatio.toDoubleOrNullSafe(),
        )
    }
}
