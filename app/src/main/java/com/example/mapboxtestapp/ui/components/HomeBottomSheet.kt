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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * Layer 2: Freely Draggable & Continuous Bottom Sheet component.
 * Allows smooth 1-to-1 touch dragging up and down, snapping to expanded or collapsed state on release.
 *
 * The sheet only renders the drag handle and the header; pass whatever content
 * it should host (for example [FoodListingList]) through [content].
 *
 * @param modifier Custom modifier for the surface container.
 * @param title Header title text.
 * @param subtitle Subtitle description text.
 * @param onDragOffsetFractionChanged Callback providing normalized drag offset (0f = expanded, 1f = collapsed).
 * @param content Content displayed below the header (e.g. a list of food listings).
 */
@Composable
fun HomeBottomSheet(
    modifier: Modifier = Modifier,
    title: String = "Makanan tersedia",
    subtitle: String = "3 listing di sekitar Malang",
    onDragOffsetFractionChanged: (Float) -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val density = LocalDensity.current
    val maxDragPx = with(density) { 480.dp.toPx() } // Maximum drag translation distance

    var isDragging by remember { mutableStateOf(false) }
    var isExpanded by remember { mutableStateOf(true) }
    var currentDragPx by remember { mutableFloatStateOf(0f) }

    val targetOffsetPx = if (isExpanded) 0f else maxDragPx

    val animatedOffsetPx by animateFloatAsState(
        targetValue = targetOffsetPx,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "SheetOffsetAnimation",
    )

    // Current Y translation: 1-to-1 touch drag when active, spring animation when idle
    val effectiveOffsetPx = if (isDragging) currentDragPx else animatedOffsetPx

    // Normalized fraction (0f = fully expanded, 1f = collapsed)
    val offsetFraction = (effectiveOffsetPx / maxDragPx).coerceIn(0f, 1f)
    onDragOffsetFractionChanged(offsetFraction)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(0, effectiveOffsetPx.toInt()) },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White,
        shadowElevation = 10.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            // Header zone (drag handle + title/subtitle), free to drag
            BottomSheetHeader(
                title = title,
                subtitle = subtitle,
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = {
                                isDragging = true
                                currentDragPx = if (isExpanded) 0f else maxDragPx
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                currentDragPx = (currentDragPx + dragAmount).coerceIn(0f, maxDragPx)
                            },
                            onDragEnd = {
                                isDragging = false
                                isExpanded = currentDragPx < maxDragPx / 2f
                            },
                            onDragCancel = {
                                isDragging = false
                                isExpanded = currentDragPx < maxDragPx / 2f
                            },
                        )
                    },
            )

            // Caller-provided content (list, empty state, filters, ...)
            content()

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
