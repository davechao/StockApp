package com.twse.stockapp.datasource

import com.twse.stockapp.api.ApiService
import com.twse.stockapp.api.dto.StockDayAvgDto
import com.twse.stockapp.api.dto.StockDayDto
import com.twse.stockapp.api.dto.ValuationDto
import javax.inject.Inject

class StockRemoteDataSource @Inject constructor(
    private val apiService: ApiService,
) {
    suspend fun getStockDay(): List<StockDayDto> = apiService.getStockDayAll()

    suspend fun getStockDayAvg(): List<StockDayAvgDto> = apiService.getStockDayAvgAll()

    suspend fun getValuation(): List<ValuationDto> = apiService.getValuationAll()
}
