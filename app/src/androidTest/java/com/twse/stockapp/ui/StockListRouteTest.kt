package com.twse.stockapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.DpRect
import com.twse.stockapp.R
import com.twse.stockapp.model.StockData
import com.twse.stockapp.ui.stocklist.SKELETON_TEST_TAG
import com.twse.stockapp.ui.stocklist.StockListRoute
import com.twse.stockapp.ui.theme.StockAppTheme
import com.twse.stockapp.usecase.GetStocksUseCase
import com.twse.stockapp.usecase.SortStocksUseCase
import com.twse.stockapp.viewmodel.StockListViewModel
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

/** 整合測試: Mock Repository -> UseCase -> ViewModel -> StockListRoute -> UI */
class StockListRouteTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val stocks = listOf(domainStock("1101", "台泥"), domainStock("2330", "台積電"))

    private fun show(repository: FakeStockRepository) {
        val viewModel = StockListViewModel(GetStocksUseCase(repository), SortStocksUseCase())
        composeRule.setContent { StockAppTheme { StockListRoute(viewModel) } }
    }

    private fun ComposeContentTestRule.waitForText(text: String) =
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    private fun ComposeContentTestRule.waitForTextGone(text: String) =
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithText(text).fetchSemanticsNodes().isEmpty() }

    private fun isBefore(first: String, second: String): Boolean {
        fun bounds(text: String): DpRect = composeRule.onNodeWithText(text).getBoundsInRoot().let {
            DpRect(it.left, it.top, it.right, it.bottom)
        }
        val a = bounds(first)
        val b = bounds(second)
        return a.top < b.top || (a.top == b.top && a.left < b.left)
    }

    @Test
    fun showsSkeletonWhileLoading_thenList() {
        val repository = FakeStockRepository { StockData(stocks) }
        val gate = CompletableDeferred<Unit>().also { repository.gate = it }
        show(repository)

        composeRule.onNodeWithTag(SKELETON_TEST_TAG).assertIsDisplayed()

        gate.complete(Unit)
        composeRule.waitForText("台積電")
        composeRule.onNodeWithText("台泥").assertIsDisplayed()
    }

    @Test
    fun mainApiFails_showsError_thenRetrySucceeds() {
        val repository = FakeStockRepository { throw IOException("offline") }
        show(repository)

        composeRule.waitForText(string(R.string.error_load_failed))

        repository.result = { StockData(stocks) }
        composeRule.onNodeWithText(string(R.string.action_retry)).performClick()

        composeRule.waitForText("台積電")
    }

    @Test
    fun partialData_showsSnackbarAndStillShowsList() {
        show(FakeStockRepository { StockData(stocks, isPartial = true) })

        composeRule.waitForText("台積電")
        composeRule.waitForText(string(R.string.warning_partial_data))
    }

    @Test
    fun emptyResponse_showsEmptyState() {
        show(FakeStockRepository { StockData(emptyList()) })

        composeRule.waitForText(string(R.string.empty_stock_list))
    }

    @Test
    fun defaultOrderIsCodeDescending_andSortSheetReorders() {
        show(FakeStockRepository { StockData(stocks) })
        composeRule.waitForText("台積電")
        assertTrue("預設應為代號降序（2330 在 1101 之前）", isBefore("台積電", "台泥"))

        composeRule.onNodeWithContentDescription(string(R.string.action_sort)).performClick()
        composeRule.onNodeWithText(string(R.string.sort_code_asc)).performClick()

        composeRule.waitForIdle()
        composeRule.waitForTextGone(string(R.string.sort_code_asc))
        assertTrue("升序後 1101 應在 2330 之前", isBefore("台泥", "台積電"))
    }

    @Test
    fun clickingCard_showsValuationDialog() {
        show(FakeStockRepository { StockData(stocks) })
        composeRule.waitForText("台積電")

        composeRule.onNodeWithText("台積電").performClick()

        composeRule.onNodeWithText(string(R.string.label_pe_ratio)).assertIsDisplayed()
        composeRule.onNodeWithText("22.10").assertIsDisplayed()
        composeRule.onNodeWithText("1.50").assertIsDisplayed()
        composeRule.onNodeWithText("6.30").assertIsDisplayed()
    }
}
