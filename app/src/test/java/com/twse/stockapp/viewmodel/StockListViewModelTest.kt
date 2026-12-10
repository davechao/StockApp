package com.twse.stockapp.viewmodel

import com.twse.stockapp.model.SortField
import com.twse.stockapp.model.SortOption
import com.twse.stockapp.model.SortOrder
import com.twse.stockapp.model.StockData
import com.twse.stockapp.repository.StockRepository
import com.twse.stockapp.stock
import com.twse.stockapp.usecase.GetStocksUseCase
import com.twse.stockapp.usecase.SortStocksUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class StockListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    private class FakeRepository(var result: () -> StockData) : StockRepository {
        override suspend fun getStocks(): StockData = result()
    }

    private fun data(vararg stocks: com.twse.stockapp.model.Stock, partial: Boolean = false) =
        StockData(stocks.toList(), partial)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(repo: FakeRepository) =
        StockListViewModel(GetStocksUseCase(repo), SortStocksUseCase())

    @Test
    fun `initial load shows stocks sorted by code descending`() = runTest(dispatcher) {
        val vm = viewModel(FakeRepository { data(stock("1101"), stock("2330")) })
        assertTrue(vm.state.value.isLoading)

        advanceUntilIdle()

        val state = vm.state.value
        assertFalse(state.isLoading)
        assertEquals(listOf("2330", "1101"), state.stocks.map { it.code })
    }

    @Test
    fun `selecting a sort option re-sorts and closes the sheet`() = runTest(dispatcher) {
        val vm = viewModel(FakeRepository { data(stock("1101"), stock("2330")) })
        advanceUntilIdle()
        vm.onIntent(StockListIntent.OpenSortSheet)
        assertTrue(vm.state.value.isSortSheetVisible)

        vm.onIntent(StockListIntent.SelectSort(SortOption(SortField.CODE, SortOrder.ASCENDING)))

        val state = vm.state.value
        assertFalse(state.isSortSheetVisible)
        assertEquals(listOf("1101", "2330"), state.stocks.map { it.code })
    }

    @Test
    fun `initial failure shows error and retry succeeds`() = runTest(dispatcher) {
        val repo = FakeRepository { throw IOException("offline") }
        val vm = viewModel(repo)
        advanceUntilIdle()
        assertTrue(vm.state.value.hasError)

        repo.result = { data(stock("2330")) }
        vm.onIntent(StockListIntent.Load)
        advanceUntilIdle()

        assertFalse(vm.state.value.hasError)
        assertEquals(1, vm.state.value.stocks.size)
    }

    @Test
    fun `refresh failure keeps old data and emits event`() = runTest(dispatcher) {
        val repo = FakeRepository { data(stock("2330")) }
        val vm = viewModel(repo)
        advanceUntilIdle()

        repo.result = { throw IOException("offline") }
        vm.onIntent(StockListIntent.Refresh)
        advanceUntilIdle()

        assertFalse(vm.state.value.hasError)
        assertEquals(1, vm.state.value.stocks.size)
        assertEquals(StockListEvent.RefreshFailed, vm.events.first())
    }

    @Test
    fun `select and dismiss stock detail`() = runTest(dispatcher) {
        val vm = viewModel(FakeRepository { data(stock("2330")) })
        advanceUntilIdle()
        val ui = vm.state.value.stocks.first()

        vm.onIntent(StockListIntent.SelectStock(ui))
        assertEquals(ui, vm.state.value.selectedStock)

        vm.onIntent(StockListIntent.DismissStockDetail)
        assertNull(vm.state.value.selectedStock)
    }

    @Test
    fun `partial data emits PartialData event and still shows the list`() = runTest(dispatcher) {
        val vm = viewModel(FakeRepository { data(stock("2330"), partial = true) })
        advanceUntilIdle()

        assertEquals(1, vm.state.value.stocks.size)
        assertFalse(vm.state.value.hasError)
        assertEquals(StockListEvent.PartialData, vm.events.first())
    }

    @Test
    fun `complete data does not emit PartialData`() = runTest(dispatcher) {
        val vm = viewModel(FakeRepository { data(stock("2330")) })
        advanceUntilIdle()

        val received = mutableListOf<StockListEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(received) }
        advanceUntilIdle()
        job.cancel()

        assertTrue(received.isEmpty())
    }

    @Test
    fun `empty response is a successful load with an empty list`() = runTest(dispatcher) {
        val vm = viewModel(FakeRepository { data() })
        advanceUntilIdle()

        val state = vm.state.value
        assertFalse(state.isLoading)
        assertFalse(state.hasError)
        assertTrue(state.stocks.isEmpty())
    }
}
