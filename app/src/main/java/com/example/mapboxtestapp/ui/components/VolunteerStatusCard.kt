package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.data.model.Volunteer
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

private val ApprovedGreen = Color(0xFF0D7C66)
private val PendingAmber = Color(0xFFB26A00)
private val SecondaryText = Color(0xFF758584)

/**
 * The applicant's own application status ("Join" tab) once they have applied.
 *
 * - pending: waiting for an admin
 * - approved: "Volunteer terverifikasi" (the account role does not change)
 * - rejected: the admin's reason plus a button to apply again
 *
 * @param volunteer The user's application from `GET /api/volunteers/me`.
 * @param onRefresh Reloads the status (the admin may have decided in the meantime).
 * @param onReapply Opens the form again; only shown for a rejected application.
 */
@Composable
fun VolunteerStatusCard(
    volunteer: Volunteer,
    onRefresh: () -> Unit,
    onReapply: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (title, description, accent) = when {
        volunteer.isApproved -> Triple(
            "Volunteer terverifikasi",
            "Terima kasih! Pendaftaranmu sudah disetujui admin.",
            ApprovedGreen,
        )

        volunteer.isRejected -> Triple(
            "Pendaftaran ditolak",
            "Kamu bisa memperbaiki data lalu mendaftar ulang.",
            Color(0xFFB3261E),
        )

        else -> Triple(
            "Menunggu verifikasi admin",
            "Pendaftaranmu sudah terkirim. Admin akan memeriksa data dan foto KTP.",
            PendingAmber,
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = description, fontSize = 13.sp, color = SecondaryText)

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = volunteer.fullName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${volunteer.whatsapp} • ${volunteer.email}",
                    fontSize = 12.sp,
                    color = SecondaryText,
                )
            }
        }

        val reason = volunteer.rejectionReason
        if (volunteer.isRejected && !reason.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            RejectionReasonBanner(reason = reason)
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (volunteer.isRejected) {
            Button(
                onClick = onReapply,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryTeal,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text(text = "Daftar ulang", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Text(
                text = "Muat ulang status",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryTeal,
                modifier = Modifier
                    .clickable { onRefresh() }
                    .padding(vertical = 6.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VolunteerStatusCardPreview() {
    VolunteerStatusCard(
        volunteer = Volunteer(
            id = "vol_preview",
            userId = "usr_preview",
            fullName = "Maya Lin",
            whatsapp = "+6281234567890",
            email = "maya@example.com",
            status = Volunteer.STATUS_REJECTED,
            rejectionReason = "Foto KTP buram",
        ),
        onRefresh = {},
        onReapply = {},
        modifier = Modifier.padding(16.dp),
    )
}
