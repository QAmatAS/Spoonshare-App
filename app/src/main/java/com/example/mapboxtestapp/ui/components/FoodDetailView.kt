package com.example.mapboxtestapp.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.FoodTag
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Detailed View component for a selected food listing matching the reference UI.
 * Designed to be displayed inside the bottom sheet.
 *
 * @param foodItem Food listing data model.
 * @param modifier Custom modifier for the detail view layout.
 */
@Composable
fun FoodDetailView(
    foodItem: FoodItem,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 540.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start,
    ) {
        // Title
        Text(
            text = foodItem.title,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Subtitle (Category • Portion)
        Text(
            text = "${foodItem.category} • ${foodItem.portionText}",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF757575),
        )

        // Contributor name, available once the detail endpoint has been fetched.
        foodItem.contributorName?.takeIf { it.isNotBlank() }?.let { name ->
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Dibagikan oleh $name",
                fontSize = 13.sp,
                color = Color(0xFF888888),
            )
        }

        // Offline write status, so the owner knows whether the server has accepted it.
        if (foodItem.hasPendingSync) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = if (foodItem.isSyncFailed) Color(0xFFFDECEA) else Color(0xFFFFF4E5),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = if (foodItem.isSyncFailed) {
                            "Gagal sinkron"
                        } else {
                            "Menunggu sinkron"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (foodItem.isSyncFailed) Color(0xFFB3261E) else Color(0xFF9A6700),
                    )
                    foodItem.syncError?.takeIf { it.isNotBlank() }?.let { message ->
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

        Spacer(modifier = Modifier.height(10.dp))

        // Primary Tags Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            foodItem.tags.forEach { tag ->
                DetailTagChip(tag = tag)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Image Box Container
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFF8F9FA),
            border = BorderStroke(1.dp, Color(0xFFE8E8E8)),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize(),
            ) {
                if (!foodItem.imageUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = foodItem.imageUrl,
                        contentDescription = foodItem.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text(
                        text = "Foto belum tersedia",
                        color = Color(0xFF888888),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Description
        Text(
            text = foodItem.description,
            fontSize = 14.sp,
            color = TextDark,
            lineHeight = 20.sp,
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Information Section Header
        Text(
            text = "Informasi",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Info Rows
        InfoItemRow(label = "Lokasi", value = foodItem.location)
        Spacer(modifier = Modifier.height(8.dp))
        InfoItemRow(label = "Alamat", value = foodItem.address)
        Spacer(modifier = Modifier.height(8.dp))
        InfoItemRow(label = "Koordinat", value = foodItem.coordinates)

        Spacer(modifier = Modifier.height(12.dp))

        // Pickup Instructions
        Text(
            text = "Petunjuk pengambilan",
            fontSize = 13.sp,
            color = Color(0xFF888888),
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = foodItem.pickupInstructions,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextDark,
            lineHeight = 20.sp,
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Status Tags Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            foodItem.statusTags.forEach { tag ->
                DetailTagChip(tag = tag)
            }
        }

        // Owner-facing rejection reason from the admin verification workflow.
        foodItem.rejectionReason?.takeIf { it.isNotBlank() }?.let { reason ->
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFFF1F1),
                border = BorderStroke(1.dp, Color(0xFFF5C2C7)),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = "Ditolak admin",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB3261E),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = reason,
                        fontSize = 13.sp,
                        color = Color(0xFF8C1D18),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Expiry Badge
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFF2F4F7))
                .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
            Text(
                text = foodItem.expiryText,
                color = Color(0xFF616161),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Action Buttons Row. WhatsApp only appears when the detail endpoint returned a
        // contributor phone; a blank Maps URL hides that button too.
        val whatsappNumber = foodItem.whatsappNumber.filter { it.isDigit() }
        val hasWhatsApp = whatsappNumber.isNotBlank()
        val hasMaps = foodItem.googleMapsUrl.isNotBlank()

        if (hasWhatsApp || hasMaps) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (hasMaps) {
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(foodItem.googleMapsUrl))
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
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                    ) {
                        Text(
                            text = "Buka di Google Maps",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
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
                                        Uri.parse("https://api.whatsapp.com/send?phone=$whatsappNumber"),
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
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

/**
 * Key-Value info row helper.
 */
@Composable
private fun InfoItemRow(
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
            modifier = Modifier.width(100.dp),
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

/**
 * Tag chip pill helper.
 */
@Composable
private fun DetailTagChip(
    tag: FoodTag,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (tag.isPrimary) Color(0xFFE0F2F1) else Color(0xFFF2F4F7)
    val textColor = if (tag.isPrimary) PrimaryTeal else Color(0xFF616161)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = tag.text,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FoodDetailViewPreview() {
    FoodDetailView(
        foodItem = FoodItem(
            id = "1",
            title = "Nasi Kotak Ayam Bakar (5 Porsi)",
            portionText = "5 porsi",
            category = "Makanan Berat",
            location = "Depan Pos Satpam Kompleks Asri",
            address = "Jl. Mawar No. 12, Lowokwaru, Malang",
            coordinates = "-7.9521, 112.6142",
            pickupInstructions = "Makanan ditaruh di meja pos satpam. Silakan ambil langsung tanpa perlu mengetuk rumah.",
            tags = listOf(
                FoodTag("Halal", isPrimary = true),
                FoodTag("Bebas Kacang", isPrimary = true),
            ),
            statusTags = listOf(
                FoodTag("Tersedia", isPrimary = true),
                FoodTag("Terverifikasi", isPrimary = true),
            ),
            expiryText = "Batas konsumsi: 9 Nov 2026, 03.00 WIB",
        ),
    )
}
