package com.twse.stockapp.repository

import com.twse.stockapp.api.dto.StockDayAvgDto
import com.twse.stockapp.api.dto.StockDayDto
import com.twse.stockapp.api.dto.ValuationDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StockMapperTest {

    private fun day(code: String?, close: String? = "100.5", change: String? = "+1.50") = StockDayDto(
        code = code, name = " 台積電 ", tradeVolume = "1,234,567", tradeValue = "9,999", openingPrice = "99",
        highestPrice = "101", lowestPrice = "98", closingPrice = close, change = change, transaction = "88",
    )

    @Test
    fun `merges the three sources by code`() {
        val result = mergeStocks(
            days = listOf(day("2330")),
            averages = listOf(StockDayAvgDto("2330", "台積電", "100.5", "95.25")),
            valuations = listOf(ValuationDto("2330", "台積電", "20.1", "1.9", "5.5")),
        ).single()

        assertEquals("台積電", result.name)
        assertEquals(1_234_567L, result.tradeVolume)
        assertEquals(1.5, result.change!!, 0.0)
        assertEquals(95.25, result.monthlyAveragePrice!!, 0.0)
        assertEquals(20.1, result.peRatio!!, 0.0)
        assertEquals(1.9, result.dividendYield!!, 0.0)
        assertEquals(5.5, result.pbRatio!!, 0.0)
    }

    @Test
    fun `missing or unparsable values become null`() {
        val result = mergeStocks(
            days = listOf(day("0050", close = "--", change = "")),
            averages = emptyList(),
            valuations = listOf(ValuationDto("0050", "x", "", "-", "")),
        ).single()

        assertNull(result.closingPrice)
        assertNull(result.change)
        assertNull(result.monthlyAveragePrice)
        assertNull(result.peRatio)
        assertNull(result.dividendYield)
    }

    @Test
    fun `rows without a code are dropped and extra rows in other sources are ignored`() {
        val result = mergeStocks(
            days = listOf(day(null), day("  "), day("1101")),
            averages = listOf(StockDayAvgDto("9999", "x", "1", "1")),
            valuations = emptyList(),
        )

        assertEquals(listOf("1101"), result.map { it.code })
    }
}
