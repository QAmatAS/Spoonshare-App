package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    val isApproved = foodItem.verificationStatus == "approved"
    var confirmCancel by remember { mutableStateOf(false) }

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
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                foodItem.statusTags.distinctBy { it.text }.forEach { tag ->
                    FoodTagChip(tag = tag)
                }

                if (foodItem.hasPendingSync) {
                    SyncStatusChip(isError = foodItem.isSyncFailed)
                }
            }

            foodItem.rejectionReason?.takeIf { it.isNotBlank() }?.let { reason ->
                Spacer(modifier = Modifier.height(10.dp))
                RejectionReasonBanner(reason = reason, compact = true)
            }

            if (foodItem.isSyncFailed) {
                Spacer(modifier = Modifier.height(10.dp))
                AppButton(
                    text = "Coba lagi",
                    onClick = onRetry,
                )
            }

            // What the status buttons mean, in one line (only for approved, still open listings).
            if (isApproved && (isAvailable || isReserved)) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isAvailable) {
                        "Tampil di Jelajah. Tandai \"Dipesan\" jika sudah ada yang berjanji mengambil."
                    } else {
                        "Disembunyikan dari Jelajah. Tandai \"Sudah diambil\" setelah makanan diambil."
                    },
                    fontSize = 12.sp,
                    color = TextSecondary,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Status actions of the donor (the backend only lets the owner change these).
            if (isAvailable || isReserved) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isAvailable) {
                        AppButton(
                            text = "Tandai dipesan",
                            onClick = { onSetStatus("reserved") },
                        )
                    }
                    if (isReserved) {
                        AppButton(
                            text = "Sudah diambil",
                            onClick = { onSetStatus("picked_up") },
                        )
                        AppButton(
                            text = "Tersedia lagi",
                            onClick = { onSetStatus("available") },
                            style = AppButtonStyle.Secondary,
                        )
                    }
                    AppButton(
                        text = "Batalkan donasi",
                        onClick = { confirmCancel = true },
                        style = AppButtonStyle.Danger,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppButton(
                    text = "Edit",
                    onClick = onEdit,
                    style = AppButtonStyle.Secondary,
                )

                Spacer(modifier = Modifier.width(8.dp))

                AppButton(
                    text = "Hapus",
                    onClick = onDelete,
                    style = AppButtonStyle.Danger,
                )
            }
        }
    }

    if (confirmCancel) {
        AlertDialog(
            onDismissRequest = { confirmCancel = false },
            title = { Text(text = "Batalkan donasi ini?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Donasi \"${foodItem.title}\" tidak akan tampil lagi di Jelajah dan " +
                        "tidak bisa diaktifkan kembali.",
                    fontSize = 14.sp,
                )
            },
            confirmButton = {
                AppButton(
                    text = "Ya, batalkan",
                    onClick = {
                        confirmCancel = false
                        onSetStatus("cancelled")
                    },
                    style = AppButtonStyle.DangerFilled,
                    height = 40.dp,
                )
            },
            dismissButton = {
                TextButton(onClick = { confirmCancel = false }) {
                    Text(text = "Kembali", color = AppColors.BrandDark, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }
}
