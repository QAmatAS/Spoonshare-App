package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Header section of a bottom sheet: the drag handle tip plus optional title and
 * subtitle texts.
 *
 * @param title Header title text. If empty, only the drag handle tip is rendered.
 * @param subtitle Subtitle description text.
 * @param modifier Custom modifier for the header container (e.g. to attach drag gestures).
 * @param onInfoClick When set, a round "i" button is shown next to the title (help dialog).
 */
@Composable
fun BottomSheetHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onInfoClick: (() -> Unit)? = null,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        // Drag Handle Bar Tip
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFCCCCCC)),
        )

        if (title.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))

            // Title & Subtitle (+ optional help button)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start,
                ) {
                    Text(
                        text = title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = subtitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF757575),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (onInfoClick != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    InfoButton(onClick = onInfoClick)
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(14.dp))
}

@Preview(showBackground = true)
@Composable
fun BottomSheetHeaderPreview() {
    BottomSheetHeader(
        title = "Makanan & minuman",
        subtitle = "3 donasi di sekitar Malang",
        modifier = Modifier.fillMaxWidth(),
    )
}
