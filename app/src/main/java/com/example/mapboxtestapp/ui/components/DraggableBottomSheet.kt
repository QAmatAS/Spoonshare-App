package com.example.mapboxtestapp.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

@Composable
fun DraggableBottomSheet(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    peekHeight: Dp = 140.dp,
    shadowElevation: Dp = 10.dp,
    useImePadding: Boolean = false,
    bottomContentSpacer: Dp = 0.dp,
    onDragOffsetFractionChanged: ((Float) -> Unit)? = null,
    onInfoClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    val peekHeightPx = with(density) { peekHeight.toPx() }

    var isDragging by remember { mutableStateOf(false) }
    var currentDragPx by remember { mutableFloatStateOf(0f) }
    var sheetHeightPx by remember { mutableFloatStateOf(0f) }

    val maxDragPx = (sheetHeightPx - peekHeightPx).coerceAtLeast(0f)
    val targetOffsetPx = if (expanded) 0f else maxDragPx

    val animatedOffsetPx by animateFloatAsState(
        targetValue = targetOffsetPx,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "SheetOffsetAnimation",
    )

    val effectiveOffsetPx = if (isDragging) currentDragPx else animatedOffsetPx

    onDragOffsetFractionChanged?.let { onFractionChanged ->
        val offsetFraction = if (maxDragPx > 0f) {
            (effectiveOffsetPx / maxDragPx).coerceIn(0f, 1f)
        } else {
            if (expanded) 0f else 1f
        }

        SideEffect { onFractionChanged(offsetFraction) }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { sheetHeightPx = it.height.toFloat() }
            .offset { IntOffset(0, effectiveOffsetPx.toInt()) }
            .then(if (useImePadding) Modifier.imePadding() else Modifier),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White,
        shadowElevation = shadowElevation,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            BottomSheetHeader(
                title = title,
                subtitle = subtitle,
                onInfoClick = onInfoClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(expanded, maxDragPx) {
                        detectVerticalDragGestures(
                            onDragStart = {
                                isDragging = true
                                currentDragPx = if (expanded) 0f else maxDragPx
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                currentDragPx = (currentDragPx + dragAmount).coerceIn(0f, maxDragPx)
                            },
                            onDragEnd = {
                                isDragging = false
                                onExpandedChange(currentDragPx < maxDragPx / 2f)
                            },
                            onDragCancel = {
                                isDragging = false
                                onExpandedChange(currentDragPx < maxDragPx / 2f)
                            },
                        )
                    },
            )

            content()

            if (bottomContentSpacer > 0.dp) {
                Spacer(modifier = Modifier.height(bottomContentSpacer))
            }
        }
    }
}
