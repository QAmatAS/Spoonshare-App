package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.data.mapper.parseIsoUtc
import com.example.mapboxtestapp.data.model.Volunteer
import com.example.mapboxtestapp.ui.theme.TextDark
import java.text.SimpleDateFormat
import java.util.Locale

private val BorderColor = Color(0xFFE8EEEE)
private val TextSecondary = Color(0xFF758584)
private val DarkTealAccent = Color(0xFF0D7C66)
private val RejectRed = Color(0xFFB3261E)

/**
 * Admin moderation card for one pending volunteer application.
 *
 * @param volunteer Pending application from `GET /api/volunteers?status=pending`.
 * @param onViewKtp Opens the ID-card photo (only offered when the application has one).
 * @param onApprove Approves the application.
 * @param onReject Opens the rejection flow (a reason is mandatory).
 */
@Composable
fun AdminVolunteerCard(
    volunteer: Volunteer,
    onViewKtp: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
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
            Text(
                text = volunteer.fullName,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${volunteer.whatsapp} • ${volunteer.email}",
                fontSize = 12.sp,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            formatSubmittedAt(volunteer.submittedAt)?.let { submitted ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Diajukan $submitted",
                    fontSize = 12.sp,
                    color = TextSecondary,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (volunteer.ktpUrl != null) {
                TextButton(
                    onClick = onViewKtp,
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "Lihat KTP",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkTealAccent,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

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
                    Text(text = "Setujui", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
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
                    )
                }
            }
        }
    }
}

/** "26 Nov 2026, 17:00" in the device time zone, or `null` when the date is unknown. */
private fun formatSubmittedAt(isoTimestamp: String?): String? {
    val date = isoTimestamp?.let(::parseIsoUtc) ?: return null

    return SimpleDateFormat("d MMM yyyy, HH:mm", Locale("id", "ID")).format(date)
}

@Preview(showBackground = true)
@Composable
fun AdminVolunteerCardPreview() {
    AdminVolunteerCard(
        volunteer = Volunteer(
            id = "vol_preview",
            userId = "usr_preview",
            fullName = "Budi Santoso",
            whatsapp = "+6281255500011",
            email = "budi@example.com",
            status = Volunteer.STATUS_PENDING,
            ktpUrl = "/api/volunteers/vol_preview/ktp",
            submittedAt = "2026-11-26T10:00:00.000Z",
        ),
        onViewKtp = {},
        onApprove = {},
        onReject = {},
        modifier = Modifier.padding(16.dp),
    )
}
