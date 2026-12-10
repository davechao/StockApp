package com.twse.stockapp.repository

import com.twse.stockapp.datasource.StockRemoteDataSource
import com.twse.stockapp.model.StockData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import timber.log.Timber
import javax.inject.Inject

class StockRepositoryImpl @Inject constructor(
    private val remote: StockRemoteDataSource,
) : StockRepository {

    override suspend fun getStocks(): StockData = coroutineScope {
        val days = async { remote.getStockDay() }
        // 月平均價與估值為輔助資料，失敗時降級為 null，不影響主列表顯示，但要標記為 partial 讓 UI 提示
        val averages = async { runOptional { remote.getStockDayAvg() } }
        val valuations = async { runOptional { remote.getValuation() } }

        val averageResult = averages.await()
        val valuationResult = valuations.await()
        StockData(
            stocks = mergeStocks(
                days = days.await(),
                averages = averageResult ?: emptyList(),
                valuations = valuationResult ?: emptyList(),
            ),
            isPartial = averageResult == null || valuationResult == null,
        )
    }

    /** 失敗時回傳 null；取消例外仍須往外拋。 */
    private suspend fun <T> runOptional(block: suspend () -> List<T>): List<T>? =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.w(e, "Optional request failed")
            null
        }
}
