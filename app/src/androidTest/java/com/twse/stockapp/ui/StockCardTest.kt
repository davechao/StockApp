package com.twse.stockapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.twse.stockapp.ui.components.StockCard
import com.twse.stockapp.ui.theme.StockAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class StockCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsStockInformation() {
        composeRule.setContent { StockAppTheme { StockCard(stock = stockUi(), onClick = {}) } }

        listOf("2330", "台積電", "1,000.00", "1,010.00", "1,015.00", "998.00", "+10.00", "990.50", "52,310", "30,123,456")
            .forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun clickInvokesCallback() {
        var clicks = 0
        composeRule.setContent { StockAppTheme { StockCard(stock = stockUi(), onClick = { clicks++ }) } }

        composeRule.onNodeWithText("台積電").performClick()

        assertEquals(1, clicks)
    }
}
