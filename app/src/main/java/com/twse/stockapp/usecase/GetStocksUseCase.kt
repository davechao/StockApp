package com.twse.stockapp.usecase

import com.twse.stockapp.model.StockData
import com.twse.stockapp.repository.StockRepository
import javax.inject.Inject

class GetStocksUseCase @Inject constructor(
    private val repository: StockRepository,
) {
    suspend operator fun invoke(): Result<StockData> = runCatching { repository.getStocks() }
        .onFailure {
            when (it) {
                is kotlin.coroutines.cancellation.CancellationException -> throw it
            }
        }
}
