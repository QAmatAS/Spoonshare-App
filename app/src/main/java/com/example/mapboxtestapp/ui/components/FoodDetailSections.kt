package com.example.mapboxtestapp.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Offline write status banner shown on the detail view, so the owner knows whether the
 * server has accepted the change.
 */
@Composable
fun SyncStatusBanner(
    isError: Boolean,
    syncError: String?,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = if (isError) Color(0xFFFDECEA) else Color(0xFFFFF4E5),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = if (isError) "Gagal sinkron" else "Menunggu sinkron",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isError) Color(0xFFB3261E) else Color(0xFF9A6700),
            )
            syncError?.takeIf { it.isNotBlank() }?.let { message ->
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message,
                    fontSize = 12.sp,
                    color = Color(0xFF8C1D18),
                )
            }
        }
    }
}

/**
 * Listing photo. Without a photo (or while it loads / fails) the category illustration is
 * shown instead of an empty box.
 */
@Composable
fun FoodDetailPhoto(
    imageUrl: String?,
    contentDescription: String,
    category: String = "",
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF8F9FA),
        border = BorderStroke(1.dp, Color(0xFFE8E8E8)),
    ) {
        FoodPhoto(
            imageUrl = imageUrl,
            category = category,
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/**
 * Contact actions for the detail view. WhatsApp only appears when the detail endpoint
 * returned a contributor phone; a blank Maps URL hides that button too.
 */
@Composable
fun FoodDetailActions(
    googleMapsUrl: String,
    whatsappNumber: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val digitsOnlyNumber = whatsappNumber.filter { it.isDigit() }
    val hasWhatsApp = digitsOnlyNumber.isNotBlank()
    val hasMaps = googleMapsUrl.isNotBlank()

    if (!hasWhatsApp && !hasMaps) return

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (hasMaps) {
            Button(
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(googleMapsUrl))
                        )
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryTeal,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
            ) {
                // Short label + one line: "Buka di Google Maps" used to wrap onto two lines.
                Text(
                    text = "Buka Maps",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        if (hasWhatsApp) {
            Button(
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://api.whatsapp.com/send?phone=$digitsOnlyNumber"),
                            )
                        )
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF25D366),
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_whatsapp),
                        contentDescription = "WhatsApp",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "WhatsApp",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

/** Key-value info row used by the detail view. */
@Composable
fun FoodDetailInfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = Color(0xFF888888),
            modifier = Modifier.width(104.dp),
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            modifier = Modifier.weight(1f),
        )
    }
}
