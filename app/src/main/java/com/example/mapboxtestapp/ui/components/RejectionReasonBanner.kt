package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Owner-facing banner showing why an admin rejected a listing.
 *
 * @param reason Rejection reason returned by the backend.
 * @param modifier Custom modifier for the banner container.
 * @param compact Use the smaller card typography instead of the detail typography.
 */
@Composable
fun RejectionReasonBanner(
    reason: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(if (compact) 10.dp else 12.dp),
        color = Color(0xFFFFF1F1),
        border = BorderStroke(1.dp, Color(0xFFF5C2C7)),
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = if (compact) 12.dp else 14.dp,
                vertical = if (compact) 8.dp else 10.dp,
            ),
        ) {
            Text(
                text = "Ditolak admin",
                fontSize = if (compact) 12.sp else 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB3261E),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = reason,
                fontSize = if (compact) 12.sp else 13.sp,
                color = Color(0xFF8C1D18),
            )
        }
    }
}
