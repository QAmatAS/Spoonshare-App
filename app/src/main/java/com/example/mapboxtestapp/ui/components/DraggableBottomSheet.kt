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

/**
 * Draggable bottom sheet with a header drag handle that snaps between expanded and
 * collapsed on release.
 *
 * The sheet only renders the drag handle and the text header; pass whatever content it
 * should host through [content]. Expansion state is hoisted so callers can open the
 * sheet programmatically (e.g. when a map pin or tab is selected).
 *
 * @param expanded Whether the sheet is snapped to the expanded position.
 * @param onExpandedChange Called with the requested state after a drag ends.
 * @param title Header title text.
 * @param subtitle Subtitle description text.
 * @param modifier Custom modifier for the surface container.
 * @param peekHeight Height left visible when collapsed: drag handle, title and subtitle
 *   stay on screen, so the sheet can always be dragged back up.
 * @param shadowElevation Elevation of the sheet surface.
 * @param useImePadding Whether to keep the content above the keyboard.
 * @param bottomContentSpacer Optional gap rendered below [content].
 * @param onDragOffsetFractionChanged Optional callback providing the normalized drag
 *   offset (0f = expanded, 1f = collapsed).
 * @param onInfoClick When set, the header shows a round "i" help button.
 * @param content Content displayed below the header.
 */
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

    // Collapse travel depends on the measured content height so the header always
    // stays on screen, even when the sheet hosts a short loading/error state.
    val maxDragPx = (sheetHeightPx - peekHeightPx).coerceAtLeast(0f)
    val targetOffsetPx = if (expanded) 0f else maxDragPx

    val animatedOffsetPx by animateFloatAsState(
        targetValue = targetOffsetPx,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "SheetOffsetAnimation",
    )

    // Current Y translation: 1-to-1 touch drag when active, spring animation when idle.
    val effectiveOffsetPx = if (isDragging) currentDragPx else animatedOffsetPx

    onDragOffsetFractionChanged?.let { onFractionChanged ->
        val offsetFraction = if (maxDragPx > 0f) {
            (effectiveOffsetPx / maxDragPx).coerceIn(0f, 1f)
        } else {
            if (expanded) 0f else 1f
        }

        // Report after composition: writing parent state mid-composition would make
        // the parent recompose during its own layout pass.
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
            // Header zone (drag handle + title/subtitle), free to drag.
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
