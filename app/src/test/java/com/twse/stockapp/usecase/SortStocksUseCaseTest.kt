package com.twse.stockapp.usecase

import com.twse.stockapp.model.SortField
import com.twse.stockapp.model.SortOption
import com.twse.stockapp.model.SortOrder
import com.twse.stockapp.stock
import org.junit.Assert.assertEquals
import org.junit.Test

class SortStocksUseCaseTest {

    private val sort = SortStocksUseCase()
    private val stocks = listOf(stock("1101"), stock("2330"), stock("0050"))

    @Test
    fun `default option sorts by code descending`() {
        val result = sort(stocks, SortOption.Default)
        assertEquals(listOf("2330", "1101", "0050"), result.map { it.code })
    }

    @Test
    fun `code ascending`() {
        val result = sort(stocks, SortOption(SortField.CODE, SortOrder.ASCENDING))
        assertEquals(listOf("0050", "1101", "2330"), result.map { it.code })
    }

    @Test
    fun `null values are last in both directions`() {
        val list = listOf(stock("A", change = null), stock("B", change = 1.0), stock("C", change = -2.0))

        val desc = sort(list, SortOption(SortField.CHANGE, SortOrder.DESCENDING))
        val asc = sort(list, SortOption(SortField.CHANGE, SortOrder.ASCENDING))

        assertEquals(listOf("B", "C", "A"), desc.map { it.code })
        assertEquals(listOf("C", "B", "A"), asc.map { it.code })
    }

    @Test
    fun `trade volume descending`() {
        val list = listOf(stock("A", volume = 5), stock("B", volume = 50), stock("C", volume = 1))
        val result = sort(list, SortOption(SortField.TRADE_VOLUME, SortOrder.DESCENDING))
        assertEquals(listOf("B", "A", "C"), result.map { it.code })
    }
}
