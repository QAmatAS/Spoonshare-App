package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.FoodTag
import com.example.mapboxtestapp.ui.theme.PrimaryTeal

/**
 * Admin Donations tab: pending listings from
 * `GET /api/foods?verification_status=pending` with approve/reject actions.
 *
 * @param listings Pending listings returned by the API.
 * @param errorMessage Optional request error.
 * @param onRefresh Reloads the pending queue.
 * @param onOpen Opens the listing detail.
 * @param onApprove Approves the listing.
 * @param onReject Rejects the listing with a reason.
 * @param modifier Custom modifier for the section.
 */
@Composable
fun AdminDonationsSheetContent(
    listings: List<FoodItem>,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onOpen: (FoodItem) -> Unit,
    onApprove: (FoodItem) -> Unit,
    onReject: (FoodItem, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var rejectTarget by remember { mutableStateOf<FoodItem?>(null) }
    var rejectionReason by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Total ${listings.size} • Menunggu verifikasi ${listings.size}",
                fontSize = 12.sp,
                color = Color(0xFF758584),
                modifier = Modifier.weight(1f),
            )

            Text(
                text = "Muat ulang",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryTeal,
                modifier = Modifier
                    .clickable { onRefresh() }
                    .padding(6.dp),
            )
        }

        errorMessage?.let { message ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                fontSize = 12.sp,
                color = Color(0xFFB3261E),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (listings.isEmpty()) {
            Text(
                text = "Tidak ada listing yang menunggu verifikasi.",
                fontSize = 13.sp,
                color = Color(0xFF758584),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(items = listings, key = { it.id }) { item ->
                    AdminPendingListingCard(
                        foodItem = item,
                        onClick = { onOpen(item) },
                        onApprove = { onApprove(item) },
                        onReject = {
                            rejectionReason = ""
                            rejectTarget = item
                        },
                    )
                }
            }
        }
    }

    rejectTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            title = { Text(text = "Tolak listing?") },
            text = {
                Column {
                    Text(text = "\"${item.title}\" akan ditolak dan contributor akan melihat alasannya.")
                    Spacer(modifier = Modifier.height(10.dp))
                    FormFieldInput(
                        label = "Alasan penolakan *",
                        value = rejectionReason,
                        onValueChange = { rejectionReason = it },
                        placeholder = "e.g. Foto tidak jelas",
                        singleLine = false,
                        minLines = 2,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onReject(item, rejectionReason.trim())
                        rejectTarget = null
                    },
                    enabled = rejectionReason.isNotBlank(),
                ) {
                    Text(text = "Tolak", color = Color(0xFFB3261E))
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectTarget = null }) {
                    Text(text = "Batal")
                }
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AdminDonationsSheetContentPreview() {
    AdminDonationsSheetContent(
        listings = listOf(
            FoodItem(
                id = "food_preview",
                title = "Nasi Kotak Ayam Bakar",
                portionText = "5 porsi",
                category = "Makanan Berat",
                location = "Kantin Pusat",
                contributorName = "Maya Lin",
                tags = listOf(FoodTag("Tersedia", isPrimary = true)),
                verificationStatus = "pending",
            )
        ),
        errorMessage = null,
        onRefresh = {},
        onOpen = {},
        onApprove = {},
        onReject = { _, _ -> },
        modifier = Modifier.padding(16.dp),
    )
}
