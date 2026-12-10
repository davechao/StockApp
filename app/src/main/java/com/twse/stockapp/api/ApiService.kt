package com.twse.stockapp.api

import com.twse.stockapp.api.dto.StockDayAvgDto
import com.twse.stockapp.api.dto.StockDayDto
import com.twse.stockapp.api.dto.ValuationDto
import retrofit2.http.GET

interface ApiService {

    /** 上市個股日成交資訊 */
    @GET("/v1/exchangeReport/STOCK_DAY_ALL")
    suspend fun getStockDayAll(): List<StockDayDto>

    /** 上市個股日收盤價及月平均價 */
    @GET("/v1/exchangeReport/STOCK_DAY_AVG_ALL")
    suspend fun getStockDayAvgAll(): List<StockDayAvgDto>

    /** 上市個股日本益比、殖利率及股價淨值比 */
    @GET("/v1/exchangeReport/BWIBBU_ALL")
    suspend fun getValuationAll(): List<ValuationDto>
}
