package com.twse.stockapp.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.time.Duration.Companion.milliseconds

private const val ENTRANCE_DURATION_MS = 350
private const val STAGGER_MS = 50
private val SLIDE_DISTANCE = 24.dp

/**
 * 進場動畫
 * enabled 為 false 時直接顯示, 不播放動畫
 */
@Composable
fun Modifier.entranceAnimation(enabled: Boolean, staggerIndex: Int): Modifier {
    if (!enabled) return this
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay((staggerIndex * STAGGER_MS.toLong()).milliseconds)
        progress.animateTo(1f, tween(ENTRANCE_DURATION_MS, easing = FastOutSlowInEasing))
    }
    val distancePx = with(androidx.compose.ui.platform.LocalDensity.current) { SLIDE_DISTANCE.toPx() }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * distancePx
    }
}
