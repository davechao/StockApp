package com.twse.stockapp.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush

/** 骨架屏用的流光效果：由左到右循環掃過 */
@Composable
fun Modifier.shimmer(): Modifier {
    val base = MaterialTheme.colorScheme.onSurface
    val transition = rememberInfiniteTransition(label = "shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1200, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerProgress",
    )
    return drawBehind {
        val width = size.width.coerceAtLeast(1f)
        // 高光寬度為元件寬度, 位置從 -width 掃到 +width
        val startX = -width + 2 * width * progress
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(base.copy(alpha = 0.08f), base.copy(alpha = 0.18f), base.copy(alpha = 0.08f)),
                start = Offset(startX, 0f),
                end = Offset(startX + width, 0f),
            ),
        )
    }
}
