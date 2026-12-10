package com.twse.stockapp.ui

import com.twse.stockapp.stock
import com.twse.stockapp.ui.stocklist.EMPTY_VALUE
import com.twse.stockapp.ui.stocklist.Trend
import com.twse.stockapp.ui.stocklist.toUi
import org.junit.Assert.assertEquals
import org.junit.Test

class StockUiTest {

    @Test
    fun `closing above monthly average is UP, below is DOWN, equal is FLAT`() {
        assertEquals(Trend.UP, stock("A", close = 11.0, average = 10.0).toUi().closingTrend)
        assertEquals(Trend.DOWN, stock("A", close = 9.0, average = 10.0).toUi().closingTrend)
        assertEquals(Trend.FLAT, stock("A", close = 10.0, average = 10.0).toUi().closingTrend)
        assertEquals(Trend.FLAT, stock("A", close = 10.0, average = null).toUi().closingTrend)
    }

    @Test
    fun `positive change is UP, negative is DOWN`() {
        assertEquals(Trend.UP, stock("A", change = 0.5).toUi().changeTrend)
        assertEquals(Trend.DOWN, stock("A", change = -0.5).toUi().changeTrend)
        assertEquals(Trend.FLAT, stock("A", change = 0.0).toUi().changeTrend)
    }

    @Test
    fun `formats numbers and falls back for null`() {
        val ui = stock("A", change = 1.5, volume = 1234567, close = null).toUi()
        assertEquals("+1.50", ui.change)
        assertEquals("1,234,567", ui.tradeVolume)
        assertEquals(EMPTY_VALUE, ui.closingPrice)
    }
}
