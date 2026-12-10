package com.twse.stockapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.twse.stockapp.ui.stocklist.Trend

@Composable
fun Trend.color(): Color {
    val dark = isSystemInDarkTheme()
    return when (this) {
        Trend.UP -> if (dark) TrendUpDark else TrendUpLight
        Trend.DOWN -> if (dark) TrendDownDark else TrendDownLight
        Trend.FLAT -> MaterialTheme.colorScheme.onSurface
    }
}
