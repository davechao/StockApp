package com.twse.stockapp.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.twse.stockapp.R
import com.twse.stockapp.model.SortField
import com.twse.stockapp.model.SortOption
import com.twse.stockapp.model.SortOrder
import com.twse.stockapp.ui.stocklist.SKELETON_TEST_TAG
import com.twse.stockapp.ui.stocklist.StockListScreen
import com.twse.stockapp.ui.theme.StockAppTheme
import com.twse.stockapp.viewmodel.StockListIntent
import com.twse.stockapp.viewmodel.StockListContent
import com.twse.stockapp.viewmodel.StockListState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class StockListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val intents = mutableListOf<StockListIntent>()
    private val tsmc = stockUi("2330", "台積電")
    private val foxconn = stockUi("2317", "鴻海")

    private fun show(state: StockListState) {
        intents.clear()
        composeRule.setContent {
            StockAppTheme {
                StockListScreen(
                    state = state,
                    snackbarHostState = SnackbarHostState(),
                    onIntent = { intents += it },
                )
            }
        }
    }

    @Test
    fun loading_showsSkeletonInsteadOfCards() {
        show(StockListState(content = StockListContent.Loading))

        composeRule.onNodeWithTag(SKELETON_TEST_TAG).assertIsDisplayed()
        composeRule.onAllNodesWithText("台積電").assertCountEquals(0)
    }

    @Test
    fun error_showsMessageAndRetrySendsLoadIntent() {
        show(StockListState(content = StockListContent.Error))

        composeRule.onNodeWithText(string(R.string.error_load_failed)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.action_retry)).performClick()

        assertEquals(listOf<StockListIntent>(StockListIntent.Load), intents)
    }

    @Test
    fun emptyList_showsEmptyStateAndReloadSendsLoadIntent() {
        show(StockListState(content = StockListContent.Loaded(emptyList())))

        composeRule.onNodeWithText(string(R.string.empty_stock_list)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.action_reload)).performClick()

        assertEquals(listOf<StockListIntent>(StockListIntent.Load), intents)
    }

    @Test
    fun list_showsStocksAndClickSendsSelectIntent() {
        show(StockListState(content = StockListContent.Loaded(listOf(tsmc, foxconn))))

        composeRule.onNodeWithText("台積電").assertIsDisplayed()
        composeRule.onNodeWithText("鴻海").performClick()

        assertEquals(listOf<StockListIntent>(StockListIntent.SelectStock(foxconn)), intents)
    }

    @Test
    fun sortIcon_sendsOpenSortSheetIntent() {
        show(StockListState(content = StockListContent.Loaded(listOf(tsmc))))

        composeRule.onNodeWithContentDescription(string(R.string.action_sort)).performClick()

        assertEquals(listOf<StockListIntent>(StockListIntent.OpenSortSheet), intents)
    }

    @Test
    fun sortSheet_listsOptionsAndSelectSendsIntent() {
        show(StockListState(content = StockListContent.Loaded(listOf(tsmc)), isSortSheetVisible = true))

        composeRule.onNodeWithText(string(R.string.sort_code_desc)).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.sort_code_asc)).performClick()

        val expected = SortOption(SortField.CODE, SortOrder.ASCENDING)
        assertEquals(listOf<StockListIntent>(StockListIntent.SelectSort(expected)), intents)
    }

    @Test
    fun detailDialog_showsValuationAndCloseSendsDismissIntent() {
        show(StockListState(content = StockListContent.Loaded(listOf(tsmc)), selectedStock = tsmc))

        composeRule.onNodeWithText(string(R.string.stock_title_format, "2330", "台積電")).assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.label_pe_ratio)).assertIsDisplayed()
        composeRule.onNodeWithText("22.10").assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.label_dividend_yield)).assertIsDisplayed()
        composeRule.onNodeWithText("1.50").assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.label_pb_ratio)).assertIsDisplayed()
        composeRule.onNodeWithText("6.30").assertIsDisplayed()

        composeRule.onNodeWithText(string(R.string.action_close)).performClick()

        assertEquals(listOf<StockListIntent>(StockListIntent.DismissStockDetail), intents)
    }
}
