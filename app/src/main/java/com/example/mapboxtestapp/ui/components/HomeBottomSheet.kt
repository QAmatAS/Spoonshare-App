package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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
