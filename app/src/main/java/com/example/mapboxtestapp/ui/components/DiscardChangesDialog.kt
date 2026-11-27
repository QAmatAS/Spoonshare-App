package com.example.mapboxtestapp.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Asked when the user tries to leave a form (Back, another tab, dragging the sheet down)
 * while it still holds text or photos that were not submitted.
 *
 * @param onKeepEditing Close the dialog and stay in the form (the safe default).
 * @param onDiscard Leave the form; everything typed is lost.
 */
@Composable
fun DiscardChangesDialog(
    onKeepEditing: () -> Unit,
    onDiscard: () -> Unit,
    title: String = "Keluar tanpa menyimpan?",
    message: String = "Data yang sudah kamu isi belum disimpan dan akan hilang jika kamu keluar.",
    keepLabel: String = "Lanjut mengisi",
    discardLabel: String = "Keluar",
) {
    AlertDialog(
        onDismissRequest = onKeepEditing,
        title = { Text(text = title, fontWeight = FontWeight.Bold) },
        text = { Text(text = message, fontSize = 14.sp) },
        confirmButton = {
            AppButton(
                text = keepLabel,
                onClick = onKeepEditing,
                height = 40.dp,
            )
        },
        dismissButton = {
            TextButton(onClick = onDiscard) {
                Text(
                    text = discardLabel,
                    color = AppColors.Danger,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
    )
}
