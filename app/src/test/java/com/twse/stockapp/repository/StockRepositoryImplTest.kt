package com.twse.stockapp.repository

import com.twse.stockapp.api.ApiService
import com.twse.stockapp.api.dto.StockDayAvgDto
import com.twse.stockapp.api.dto.StockDayDto
import com.twse.stockapp.api.dto.ValuationDto
import com.twse.stockapp.datasource.StockRemoteDataSource
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

class StockRepositoryImplTest {

    private class FakeApi(
        val day: () -> List<StockDayDto> = { listOf(DAY) },
        val avg: () -> List<StockDayAvgDto> = { listOf(AVG) },
        val valuation: () -> List<ValuationDto> = { listOf(VALUATION) },
    ) : ApiService {
        override suspend fun getStockDayAll() = day()
        override suspend fun getStockDayAvgAll() = avg()
        override suspend fun getValuationAll() = valuation()
    }

    private fun repo(api: ApiService) = StockRepositoryImpl(StockRemoteDataSource(api))

    @Test
    fun `all sources succeed - complete data`() = runTest {
        val data = repo(FakeApi()).getStocks()

        assertFalse(data.isPartial)
        assertEquals(95.0, data.stocks.single().monthlyAveragePrice!!, 0.0)
    }

    @Test
    fun `average source fails - partial data, list still returned`() = runTest {
        val data = repo(FakeApi(avg = { throw IOException("down") })).getStocks()

        assertTrue(data.isPartial)
        assertNull(data.stocks.single().monthlyAveragePrice)
        assertEquals(20.0, data.stocks.single().peRatio!!, 0.0)
    }

    @Test
    fun `valuation source fails - partial data`() = runTest {
        val data = repo(FakeApi(valuation = { throw IOException("down") })).getStocks()

        assertTrue(data.isPartial)
        assertNull(data.stocks.single().peRatio)
    }

    @Test
    fun `main source fails - exception propagates`() = runTest {
        try {
            repo(FakeApi(day = { throw IOException("down") })).getStocks()
            fail("expected IOException")
        } catch (e: IOException) {
            assertEquals("down", e.message)
        }
    }

    @Test
    fun `empty main response is not partial`() = runTest {
        val data = repo(FakeApi(day = { emptyList() })).getStocks()

        assertTrue(data.stocks.isEmpty())
        assertFalse(data.isPartial)
    }

    private companion object {
        val DAY = StockDayDto("2330", "台積電", "1000", "2000", "10", "11", "9", "10", "0.5", "5")
        val AVG = StockDayAvgDto("2330", "台積電", "10", "95")
        val VALUATION = ValuationDto("2330", "台積電", "20", "2", "3")
    }
}
