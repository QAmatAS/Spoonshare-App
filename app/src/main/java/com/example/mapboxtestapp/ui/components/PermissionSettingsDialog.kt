package com.example.mapboxtestapp.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

/**
 * "Pengaturan izin" dialog opened from the sliders button on the profile.
 *
 * It shows, in plain words, which permissions the app uses and whether each is granted:
 * - Lokasi and Notifikasi are real runtime permissions; they are asked once, at the moment
 *   the feature is first used ("Lokasi saya", the notification switch). If the user says no,
 *   only that feature stops working; the rest of the app keeps running.
 * - Kamera and Foto need no permission at all: the camera opens the phone's own camera app
 *   and the gallery uses Android's photo picker.
 *
 * The status is read when the dialog opens. The buttons open the Android settings page, where
 * a permission can be switched on again after it was denied.
 */
@Composable
fun PermissionSettingsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current

    val locationGranted = hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ||
        hasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
    val notificationsGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        hasPermission(context, Manifest.permission.POST_NOTIFICATIONS)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Pengaturan Izin", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                PermissionRow(
                    title = "Lokasi",
                    description = "Dipakai tombol \"Lokasi saya\" saat membagikan donasi. " +
                        "Tanpa izin, kamu tetap bisa mengetik koordinat atau memilih titik di peta.",
                    statusText = if (locationGranted) "Diizinkan" else "Belum diizinkan",
                    tone = if (locationGranted) ChipTone.Success else ChipTone.Warning,
                )
                PermissionRow(
                    title = "Notifikasi",
                    description = "Pemberitahuan donasi baru dan status donasimu. " +
                        "Bisa dimatikan juga lewat saklar di halaman Profil.",
                    statusText = if (notificationsGranted) "Diizinkan" else "Belum diizinkan",
                    tone = if (notificationsGranted) ChipTone.Success else ChipTone.Warning,
                )
                PermissionRow(
                    title = "Kamera",
                    description = "Tombol \"Ambil foto\" membuka aplikasi kamera bawaan HP-mu, " +
                        "jadi SpoonShare tidak butuh izin kamera.",
                    statusText = "Tanpa izin",
                    tone = ChipTone.Neutral,
                )
                PermissionRow(
                    title = "Foto dan galeri",
                    description = "Kamu hanya membagikan foto yang kamu pilih sendiri lewat " +
                        "pemilih foto Android. Aplikasi tidak membaca galeri lainnya.",
                    statusText = "Tanpa izin",
                    tone = ChipTone.Neutral,
                )
            }
        },
        confirmButton = {
            AppButton(
                text = "Buka pengaturan aplikasi",
                onClick = {
                    onDismiss()
                    openAppSettings(context)
                },
                height = 40.dp,
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Tutup", color = AppColors.BrandDark, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

@Composable
private fun PermissionRow(
    title: String,
    description: String,
    statusText: String,
    tone: ChipTone,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(tone.background)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = statusText,
                    color = tone.foreground,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = description,
            fontSize = 12.sp,
            color = AppColors.Neutral,
        )
    }
}

private fun hasPermission(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

/** Opens the Android page of this app, where every permission can be switched on or off. */
private fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    runCatching { context.startActivity(intent) }
}
