package com.twse.stockapp.ui

import com.twse.stockapp.model.Stock
import com.twse.stockapp.model.StockData
import com.twse.stockapp.repository.StockRepository
import kotlinx.coroutines.CompletableDeferred

/** 可控制 何時完成 與 回傳什麼 的 mock repository, 供整合測試使用 */
class FakeStockRepository(var result: () -> StockData) : StockRepository {

    /** 非 null 時, [getStocks] 會等待它完成才回傳, 用來停留在載入中狀態 */
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun getStocks(): StockData {
        gate?.await()
        return result()
    }
}

fun domainStock(code: String, name: String) = Stock(
    code = code, name = name, openingPrice = 10.0, highestPrice = 11.0, lowestPrice = 9.0,
    closingPrice = 10.5, change = 0.5, monthlyAveragePrice = 10.0, tradeVolume = 1000,
    tradeValue = 10_500, transactionCount = 10, peRatio = 22.1, dividendYield = 1.5, pbRatio = 6.3,
)
