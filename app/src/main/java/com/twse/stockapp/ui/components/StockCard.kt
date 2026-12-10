package com.twse.stockapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.twse.stockapp.R
import com.twse.stockapp.ui.stocklist.StockUi
import com.twse.stockapp.ui.stocklist.Trend
import com.twse.stockapp.ui.theme.StockAppTheme
import com.twse.stockapp.ui.theme.color

@Composable
fun StockCard(
    stock: StockUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column {
                Text(text = stock.code, style = MaterialTheme.typography.labelMedium)
                Text(text = stock.name, style = MaterialTheme.typography.titleLarge)
            }
            PriceRow(
                first = LabeledValue(stringResource(R.string.label_opening_price), stock.openingPrice),
                second = LabeledValue(
                    stringResource(R.string.label_closing_price), stock.closingPrice, stock.closingTrend,
                ),
            )
            PriceRow(
                first = LabeledValue(stringResource(R.string.label_highest_price), stock.highestPrice),
                second = LabeledValue(stringResource(R.string.label_lowest_price), stock.lowestPrice),
            )
            PriceRow(
                first = LabeledValue(stringResource(R.string.label_change), stock.change, stock.changeTrend),
                second = LabeledValue(stringResource(R.string.label_monthly_average), stock.monthlyAveragePrice),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryItem(stringResource(R.string.label_transaction_count), stock.transactionCount, Modifier.weight(1f))
                SummaryItem(stringResource(R.string.label_trade_volume), stock.tradeVolume, Modifier.weight(1f))
                SummaryItem(stringResource(R.string.label_trade_value), stock.tradeValue, Modifier.weight(1.3f))
            }
        }
    }
}

private data class LabeledValue(val label: String, val value: String, val trend: Trend = Trend.FLAT)

@Composable
private fun PriceRow(first: LabeledValue, second: LabeledValue) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        PriceItem(first, Modifier.weight(1f))
        PriceItem(second, Modifier.weight(1f))
    }
}

@Composable
private fun PriceItem(item: LabeledValue, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(text = item.label, style = MaterialTheme.typography.bodySmall)
        Text(
            text = item.value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = item.trend.color(),
        )
    }
}

@Composable
private fun SummaryItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelSmall)
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview
@Composable
private fun StockCardPreview() {
    StockAppTheme {
        StockCard(
            stock = StockUi(
                code = "2330", name = "台積電", openingPrice = "1,000.00", closingPrice = "1,010.00",
                closingTrend = Trend.UP, highestPrice = "1,015.00", lowestPrice = "998.00",
                change = "+10.00", changeTrend = Trend.UP, monthlyAveragePrice = "990.50",
                transactionCount = "52,310", tradeVolume = "30,123,456", tradeValue = "30,420,000,000",
                peRatio = "22.10", dividendYield = "1.50", pbRatio = "6.30",
            ),
            onClick = {},
        )
    }
}
