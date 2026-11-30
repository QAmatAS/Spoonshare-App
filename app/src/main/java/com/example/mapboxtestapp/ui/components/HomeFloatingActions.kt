package com.example.mapboxtestapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.ui.theme.PrimaryTeal

@Composable
fun HomeFloatingActions(
    sheetOffsetFraction: Float,
    modifier: Modifier = Modifier,
    bottomInset: Dp = 68.dp,
    onCompassClick: () -> Unit = {},
) {
    val isVisible = sheetOffsetFraction > 0.65f
    val fabAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "FabAlphaAnimation",
    )

    if (fabAlpha <= 0f) return

    val bottomPadding = (bottomInset + 182.dp) + (240.dp * (1f - sheetOffsetFraction))

    Column(
        modifier = modifier
            .padding(end = 20.dp, bottom = bottomPadding)
            .graphicsLayer { alpha = fabAlpha },
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            onClick = onCompassClick,
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 6.dp,
            modifier = Modifier.size(48.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize(),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_compass),
                    contentDescription = "Arahkan peta ke utara",
                    tint = PrimaryTeal,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 120, heightDp = 500)
@Composable
fun HomeFloatingActionsPreview() {
    HomeFloatingActions(sheetOffsetFraction = 0.8f)
}
