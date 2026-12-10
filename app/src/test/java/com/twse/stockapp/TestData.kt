package com.twse.stockapp

import com.twse.stockapp.model.Stock

fun stock(
    code: String,
    change: Double? = 0.0,
    volume: Long? = 0,
    close: Double? = 10.0,
    average: Double? = 10.0,
) = Stock(
    code = code, name = "name$code", openingPrice = 10.0, highestPrice = 11.0, lowestPrice = 9.0,
    closingPrice = close, change = change, monthlyAveragePrice = average, tradeVolume = volume,
    tradeValue = 1000, transactionCount = 10, peRatio = 12.3, dividendYield = 2.5, pbRatio = 1.8,
)
