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
import com.example.mapboxtestapp.data.model.Volunteer
import com.example.mapboxtestapp.data.model.VolunteerSummary
import com.example.mapboxtestapp.ui.theme.PrimaryTeal

/**
 * Admin NGO tab: pending volunteer applications with view-KTP / approve / reject.
 *
 * @param queue Pending applications from `GET /api/volunteers?status=pending`.
 * @param summary Header counts (pending / approved / rejected).
 * @param isLoading True while the queue is being (re)loaded.
 * @param errorMessage Optional load error.
 * @param onRefresh Reloads the queue.
 * @param onViewKtp Opens the ID-card photo of an application.
 * @param onApprove Approves the application.
 * @param onReject Rejects the application with a reason.
 */
@Composable
fun AdminNgoSheetContent(
    queue: List<Volunteer>,
    summary: VolunteerSummary,
    isLoading: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onViewKtp: (Volunteer) -> Unit,
    onApprove: (Volunteer) -> Unit,
    onReject: (Volunteer, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var rejectTarget by remember { mutableStateOf<Volunteer?>(null) }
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
                text = "Menunggu ${summary.pending} • Disetujui ${summary.approved} • Ditolak ${summary.rejected}",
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
            Text(text = message, fontSize = 12.sp, color = Color(0xFFB3261E))
        }

        Spacer(modifier = Modifier.height(10.dp))

        when {
            queue.isEmpty() && isLoading -> SheetLoadingState()

            queue.isEmpty() -> Text(
                text = "Tidak ada pendaftaran volunteer yang menunggu verifikasi.",
                fontSize = 13.sp,
                color = Color(0xFF758584),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp),
            )

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(items = queue, key = { it.id }) { volunteer ->
                    AdminVolunteerCard(
                        volunteer = volunteer,
                        onViewKtp = { onViewKtp(volunteer) },
                        onApprove = { onApprove(volunteer) },
                        onReject = {
                            rejectionReason = ""
                            rejectTarget = volunteer
                        },
                    )
                }
            }
        }
    }

    rejectTarget?.let { volunteer ->
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            title = { Text(text = "Tolak pendaftaran?") },
            text = {
                Column {
                    Text(text = "Pendaftaran ${volunteer.fullName} akan ditolak dan ia akan melihat alasannya.")
                    Spacer(modifier = Modifier.height(10.dp))
                    FormFieldInput(
                        label = "Alasan penolakan *",
                        value = rejectionReason,
                        onValueChange = { rejectionReason = it },
                        placeholder = "e.g. Foto KTP buram",
                        singleLine = false,
                        minLines = 2,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onReject(volunteer, rejectionReason.trim())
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
fun AdminNgoSheetContentPreview() {
    AdminNgoSheetContent(
        queue = listOf(
            Volunteer(
                id = "vol_preview",
                userId = "usr_preview",
                fullName = "Budi Santoso",
                whatsapp = "+6281255500011",
                email = "budi@example.com",
                status = Volunteer.STATUS_PENDING,
                ktpUrl = "/api/volunteers/vol_preview/ktp",
            )
        ),
        summary = VolunteerSummary(total = 3, pending = 1, approved = 1, rejected = 1),
        isLoading = false,
        errorMessage = null,
        onRefresh = {},
        onViewKtp = {},
        onApprove = {},
        onReject = { _, _ -> },
        modifier = Modifier.padding(16.dp),
    )
}
