package com.example.mapboxtestapp.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Fades its content in while sliding it up a little. Several of them with growing
 * [delayMillis] give a staggered entrance (illustration, title, buttons, ...).
 */
@Composable
fun FadeSlideIn(
    modifier: Modifier = Modifier,
    delayMillis: Int = 0,
    durationMillis: Int = 520,
    offsetY: Dp = 24.dp,
    content: @Composable () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    val offsetPx = with(LocalDensity.current) { offsetY.toPx() }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = durationMillis,
                delayMillis = delayMillis,
                easing = FastOutSlowInEasing,
            ),
        )
    }

    Box(
        modifier = modifier.graphicsLayer {
            alpha = progress.value
            translationY = (1f - progress.value) * offsetPx
        },
    ) {
        content()
    }
}
