package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

private val BorderColor = Color(0xFFE8EEEE)
private val TextSecondary = Color(0xFF758584)
private val DarkTealAccent = Color(0xFF0D7C66)

/**
 * Owner-facing card used in the Donations tab.
 *
 * Unlike [FoodItemCard] it exposes the actions the backend allows for the owner:
 * availability transitions (`PATCH /:id/status`), edit (`PATCH /:id`), delete
 * (`DELETE /:id`) and retry for a failed queued write. Rejection reasons and sync state
 * are shown inline.
 */
@Composable
fun OwnerListingCard(
    foodItem: FoodItem,
    onClick: () -> Unit,
    onSetStatus: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isAvailable = foodItem.status == "available"
    val isReserved = foodItem.status == "reserved"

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
            Row(verticalAlignment = Alignment.Top) {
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
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                foodItem.statusTags.forEach { tag ->
                    OwnerChip(
                        text = tag.text,
                        color = if (tag.isPrimary) PrimaryTeal else Color(0xFF616161),
                        background = if (tag.isPrimary) Color(0xFFE0F2F1) else Color(0xFFF2F4F7),
                    )
                }

                if (foodItem.hasPendingSync) {
                    OwnerChip(
                        text = if (foodItem.isSyncFailed) "Gagal sinkron" else "Menunggu sinkron",
                        color = if (foodItem.isSyncFailed) Color(0xFFB3261E) else Color(0xFF9A6700),
                        background = if (foodItem.isSyncFailed) Color(0xFFFDECEA) else Color(0xFFFFF4E5),
                    )
                }
            }

            foodItem.rejectionReason?.takeIf { it.isNotBlank() }?.let { reason ->
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFF1F1),
                    border = BorderStroke(1.dp, Color(0xFFF5C2C7)),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            text = "Ditolak admin",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB3261E),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = reason, fontSize = 12.sp, color = Color(0xFF8C1D18))
                    }
                }
            }

            if (foodItem.isSyncFailed) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9A6700),
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.height(36.dp),
                ) {
                    Text(text = "Coba lagi", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isAvailable) {
                    OwnerAction("Reservasi", onClick = { onSetStatus("reserved") })
                }
                if (isReserved) {
                    OwnerAction("Diambil", onClick = { onSetStatus("picked_up") })
                }
                if (isAvailable || isReserved) {
                    OwnerAction("Batalkan", onClick = { onSetStatus("cancelled") })
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(36.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 12.dp,
                    ),
                ) {
                    Text(text = "Edit", fontSize = 13.sp, color = DarkTealAccent)
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(36.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 12.dp,
                    ),
                ) {
                    Text(text = "Hapus", fontSize = 13.sp, color = Color(0xFFB3261E))
                }
            }
        }
    }
}

@Composable
private fun OwnerAction(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DarkTealAccent,
            contentColor = Color.White,
        ),
        modifier = Modifier.height(36.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
    ) {
        Text(text = text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun OwnerChip(text: String, color: Color, background: Color) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
