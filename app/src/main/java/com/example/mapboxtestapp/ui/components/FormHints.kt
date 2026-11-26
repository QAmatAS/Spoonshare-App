package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.ui.theme.TextDark

private val RequiredRed = Color(0xFFD32F2F)
private val NoteGray = Color(0xFF5F6B6A)
private val DangerRed = Color(0xFFB3261E)

/**
 * One-line legend explaining the `*` mark used on form labels.
 *
 * @param extra Optional second note shown after the legend (e.g. a hint about the form).
 */
@Composable
fun RequiredFieldNote(
    modifier: Modifier = Modifier,
    extra: String? = null,
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = RequiredRed, fontWeight = FontWeight.Bold)) {
                append("*")
            }
            append(" wajib diisi")
            if (extra != null) append("  •  $extra")
        },
        fontSize = 12.sp,
        color = NoteGray,
        modifier = modifier,
    )
}

/**
 * Confirmation dialog that asks the admin for a rejection reason.
 *
 * Colors are set explicitly (white card, dark text) so it stays readable whatever the
 * phone's dark-mode setting is.
 */
@Composable
fun RejectReasonDialog(
    title: String,
    message: String,
    reason: String,
    onReasonChange: (String) -> Unit,
    reasonPlaceholder: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        titleContentColor = TextDark,
        textContentColor = TextDark,
        title = { Text(text = title, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(text = message, fontSize = 14.sp, color = TextDark)
                Spacer(modifier = Modifier.height(12.dp))
                FormFieldInput(
                    label = "Alasan penolakan *",
                    value = reason,
                    onValueChange = onReasonChange,
                    placeholder = reasonPlaceholder,
                    singleLine = false,
                    minLines = 2,
                )
                Spacer(modifier = Modifier.height(8.dp))
                RequiredFieldNote()
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = reason.isNotBlank()) {
                Text(
                    text = "Tolak",
                    fontWeight = FontWeight.Bold,
                    color = if (reason.isNotBlank()) DangerRed else Color(0xFF9E9E9E),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Batal", color = NoteGray)
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun RejectReasonDialogPreview() {
    RejectReasonDialog(
        title = "Tolak listing?",
        message = "\"Nasi Kotak Ayam Bakar\" akan ditolak dan contributor akan melihat alasannya.",
        reason = "",
        onReasonChange = {},
        reasonPlaceholder = "Contoh: Foto tidak jelas",
        onConfirm = {},
        onDismiss = {},
    )
}
