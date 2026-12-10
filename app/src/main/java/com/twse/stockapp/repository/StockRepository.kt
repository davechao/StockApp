package com.twse.stockapp.repository

import com.twse.stockapp.model.StockData

interface StockRepository {
    suspend fun getStocks(): StockData
}
