package com.example.mapboxtestapp.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Layer 2: Freely Draggable & Continuous Bottom Sheet component.
 * Allows smooth 1-to-1 touch dragging up and down, snapping to expanded or collapsed state on release.
 *
 * @param modifier Custom modifier for the surface container.
 * @param title Header title text.
 * @param subtitle Subtitle description text.
 * @param foodItems Full list of food item models.
 * @param onItemClick Callback when a food item card is tapped.
 * @param onDragOffsetFractionChanged Callback providing normalized drag offset (0f = expanded, 1f = collapsed).
 */
@Composable
fun HomeBottomSheet(
    modifier: Modifier = Modifier,
    title: String = "Makanan tersedia",
    subtitle: String = "3 listing di sekitar Malang",
    foodItems: List<FoodItem> = emptyList(),
    onItemClick: (FoodItem) -> Unit = {},
    onDragOffsetFractionChanged: (Float) -> Unit = {},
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
            // Drag Handle Tip & Header Zone (Freely Draggable)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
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
            ) {
                // Drag Handle Bar Tip
                Box(
                    modifier = Modifier
                        .width(50.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFCCCCCC)),
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Title & Subtitle Header
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start,
                ) {
                    Text(
                        text = title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = subtitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF757575),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // List of Food Item Cards
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                foodItems.forEach { item ->
                    FoodItemCard(
                        foodItem = item,
                        onClick = { onItemClick(item) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
