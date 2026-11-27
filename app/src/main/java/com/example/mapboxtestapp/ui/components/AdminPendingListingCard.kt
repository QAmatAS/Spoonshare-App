package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.FoodTag
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

private val BorderColor = Color(0xFFE8EEEE)
private val TextSecondary = Color(0xFF758584)
private val DarkTealAccent = Color(0xFF0D7C66)
private val RejectRed = Color(0xFFB3261E)

/**
 * Admin moderation card for a pending listing. Mirrors the owner card layout and adds
 * approve/reject actions.
 *
 * @param foodItem Pending listing from `GET /api/foods?verification_status=pending`.
 * @param onClick Opens the listing detail.
 * @param onApprove Approves the listing.
 * @param onReject Opens the rejection flow.
 * @param modifier Custom modifier for the card.
 */
@Composable
fun AdminPendingListingCard(
    foodItem: FoodItem,
    onClick: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = androidx.compose.ui.Alignment.Top) {
                FoodPhoto(
                    imageUrl = foodItem.imageUrl,
                    category = foodItem.category,
                    contentDescription = foodItem.title,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = foodItem.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${foodItem.category} • ${foodItem.portionText} • ${foodItem.location}",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    foodItem.contributorName?.takeIf { it.isNotBlank() }?.let { name ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Dibagikan oleh $name",
                            fontSize = 12.sp,
                            color = TextSecondary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // The queue only holds pending listings; skip any status chip that repeats it.
                (listOf(FoodTag("Menunggu verifikasi", isPrimary = false)) + foodItem.statusTags)
                    .distinctBy { it.text }
                    .forEach { tag ->
                        FoodTagChip(tag = tag)
                    }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onApprove,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkTealAccent,
                        contentColor = Color.White,
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.height(38.dp),
                ) {
                    Text(
                        text = "Setujui",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                OutlinedButton(
                    onClick = onReject,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, RejectRed),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.height(38.dp),
                ) {
                    Text(
                        text = "Tolak",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RejectRed,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdminPendingListingCardPreview() {
    AdminPendingListingCard(
        foodItem = FoodItem(
            id = "food_preview",
            title = "Nasi Kotak Ayam Bakar",
            portionText = "5 porsi",
            category = "Makanan Berat",
            location = "Kantin Pusat",
            contributorName = "Maya Lin",
            verificationStatus = "pending",
        ),
        onClick = {},
        onApprove = {},
        onReject = {},
        modifier = Modifier.padding(16.dp),
    )
}
