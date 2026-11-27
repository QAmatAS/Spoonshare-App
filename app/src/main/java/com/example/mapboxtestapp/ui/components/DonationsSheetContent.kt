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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.OwnedListingsSummary
import com.example.mapboxtestapp.ui.theme.PrimaryTeal

/**
 * Donations tab: the signed-in user's listings with their verification summary and the
 * owner actions the backend allows (status, edit, delete, retry).
 */
@Composable
fun DonationsSheetContent(
    listings: List<FoodItem>,
    summary: OwnedListingsSummary,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onCreateListingClick: () -> Unit,
    onOpen: (FoodItem) -> Unit,
    onSetStatus: (FoodItem, String) -> Unit,
    onEdit: (FoodItem) -> Unit,
    onDelete: (FoodItem) -> Unit,
    onRetry: (FoodItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDelete by remember { mutableStateOf<FoodItem?>(null) }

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
                text = "Menunggu ${summary.pending} • Terverifikasi ${summary.approved} • " +
                    "Ditolak ${summary.rejected}",
                maxLines = 1,
                softWrap = false,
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
            EmptyActiveListingCard(
                onCreateListingClick = onCreateListingClick,
                modifier = Modifier.padding(vertical = 12.dp),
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
                    OwnerListingCard(
                        foodItem = item,
                        onClick = { onOpen(item) },
                        onSetStatus = { status -> onSetStatus(item, status) },
                        onEdit = { onEdit(item) },
                        onDelete = { pendingDelete = item },
                        onRetry = { onRetry(item) },
                    )
                }
            }
        }
    }

    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = Color.White,
            titleContentColor = Color(0xFF222222),
            textContentColor = Color(0xFF222222),
            title = { Text(text = "Hapus donasi?", fontWeight = FontWeight.Bold) },
            text = {
                Text(text = "\"${item.title}\" akan dihapus dari daftar dan dari server.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(item)
                        pendingDelete = null
                    },
                ) {
                    Text(text = "Hapus", color = Color(0xFFB3261E))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(text = "Batal", color = Color(0xFF5F6B6A))
                }
            },
        )
    }
}
