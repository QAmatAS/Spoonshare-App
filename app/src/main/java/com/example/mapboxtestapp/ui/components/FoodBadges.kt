package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.data.model.FoodTag
import com.example.mapboxtestapp.ui.theme.PrimaryTeal

/**
 * Tag pill for a food listing (dietary, availability or verification tag).
 *
 * @param tag Tag text and whether it is a primary/accent tag.
 * @param modifier Custom modifier for the chip container.
 * @param compact Use the smaller card size instead of the larger detail size.
 */
@Composable
fun FoodTagChip(
    tag: FoodTag,
    modifier: Modifier = Modifier,
    compact: Boolean = true,
) {
    val backgroundColor = if (tag.isPrimary) Color(0xFFE0F2F1) else Color(0xFFF2F4F7)
    val textColor = if (tag.isPrimary) PrimaryTeal else Color(0xFF616161)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 3.dp else 4.dp,
            ),
    ) {
        Text(
            text = tag.text,
            color = textColor,
            fontSize = if (compact) 11.sp else 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

/**
 * Small chip telling the owner that a queued write has not reached the server yet.
 *
 * @param isError Whether the queued write failed instead of still pending.
 * @param modifier Custom modifier for the chip container.
 * @param compact Use the smaller card size instead of the larger detail size.
 */
@Composable
fun SyncStatusChip(
    isError: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = true,
) {
    val background = if (isError) Color(0xFFFDECEA) else Color(0xFFFFF4E5)
    val foreground = if (isError) Color(0xFFB3261E) else Color(0xFF9A6700)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 3.dp else 4.dp,
            ),
    ) {
        Text(
            text = if (isError) "Gagal sinkron" else "Menunggu sinkron",
            color = foreground,
            fontSize = if (compact) 11.sp else 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
