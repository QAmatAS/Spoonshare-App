package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Layer 2: draggable sheet that hosts the listing list, detail or donation content.
 *
 * Wraps [DraggableBottomSheet] with the Home screen's peek height and spacing.
 *
 * @param expanded Whether the sheet is snapped to the expanded position.
 * @param onExpandedChange Called with the requested state after a drag ends.
 * @param modifier Custom modifier for the surface container.
 * @param title Header title text.
 * @param subtitle Subtitle description text.
 * @param onDragOffsetFractionChanged Callback providing normalized drag offset (0f = expanded, 1f = collapsed).
 * @param onInfoClick When set, the header shows a round "i" help button.
 * @param content Content displayed below the header (e.g. a list of food listings).
 */
@Composable
fun HomeBottomSheet(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Makanan & minuman",
    subtitle: String = "3 donasi di sekitar Malang",
    onDragOffsetFractionChanged: (Float) -> Unit = {},
    onInfoClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    DraggableBottomSheet(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        title = title,
        subtitle = subtitle,
        modifier = modifier,
        peekHeight = 140.dp,
        shadowElevation = 10.dp,
        bottomContentSpacer = 8.dp,
        onDragOffsetFractionChanged = onDragOffsetFractionChanged,
        onInfoClick = onInfoClick,
        content = content,
    )
}
