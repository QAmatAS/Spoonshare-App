package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CardBorderColor = Color(0xFFE8EEEE)
private val LightTealContainer = Color(0xFFE6F5F3)
private val DarkTealAccent = Color(0xFF0D7C66)
private val TextPrimary = Color(0xFF1E2D2C)
private val TextSecondary = Color(0xFF758584)

/**
 * Empty state shown when the user has no available or reserved listings.
 *
 * @param onCreateListingClick Callback when the "Buat listing" CTA is tapped.
 * @param modifier Custom modifier for the card container.
 */
@Composable
fun EmptyActiveListingCard(
    onCreateListingClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LightTealContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = rememberIsometricBoxPainter(tint = DarkTealAccent),
                    contentDescription = null,
                    tint = DarkTealAccent,
                    modifier = Modifier.size(26.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Belum ada donasi",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Bagikan makanan atau minuman lebihmu, mulai dari sini.",
                fontSize = 13.sp,
                color = TextSecondary,
            )

            Spacer(modifier = Modifier.height(16.dp))

            CreateListingButton(onClick = onCreateListingClick)
        }
    }
}

/** Primary CTA that opens the listing form from the Active Listing / Donations section. */
@Composable
fun CreateListingButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DarkTealAccent,
            contentColor = Color.White,
        ),
        contentPadding = PaddingValues(
            horizontal = 20.dp,
            vertical = 12.dp,
        ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "+",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Bagikan donasi",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

/** Painter helper for drawing the isometric box icon. */
@Composable
private fun rememberIsometricBoxPainter(tint: Color): VectorPainter {
    val imageVector = remember(tint) {
        ImageVector.Builder(
            name = "IsometricBox",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(
            pathData = addPathNodes("M12 3 L20 7 V17 L12 21 L4 17 V7 Z M12 11 V21 M12 11 L20 7 M12 11 L4 7"),
            stroke = SolidColor(tint),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ).build()
    }
    return rememberVectorPainter(imageVector)
}

@Preview(showBackground = true)
@Composable
fun EmptyActiveListingCardPreview() {
    EmptyActiveListingCard(
        onCreateListingClick = {},
        modifier = Modifier.padding(16.dp),
    )
}
