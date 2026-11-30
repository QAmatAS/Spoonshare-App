package com.example.mapboxtestapp.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import com.example.mapboxtestapp.data.permission.AppPermissions
import com.example.mapboxtestapp.data.permission.LocationAccess
import com.example.mapboxtestapp.data.permission.MediaAccess

@Composable
fun PermissionSettingsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current

    val locationAccess = AppPermissions.locationAccess(context)
    val notificationsGranted = AppPermissions.isNotificationGranted(context)
    val cameraGranted = AppPermissions.isCameraGranted(context)
    val mediaAccess = AppPermissions.mediaAccess(context)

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
                        when (locationAccess) {
                            LocationAccess.Precise -> "Akses presisi aktif, titik diambil dari GPS."
                            LocationAccess.Approximate ->
                                "Akses perkiraan aktif, titik bisa meleset beberapa ratus meter. " +
                                    "Aktifkan lokasi presisi di pengaturan aplikasi untuk hasil lebih tepat."
                            LocationAccess.None ->
                                "Tanpa izin, kamu tetap bisa mengetik koordinat atau memilih titik di peta."
                        },
                    statusText = when (locationAccess) {
                        LocationAccess.Precise -> "Presisi"
                        LocationAccess.Approximate -> "Perkiraan"
                        LocationAccess.None -> "Belum diizinkan"
                    },
                    tone = when (locationAccess) {
                        LocationAccess.Precise -> ChipTone.Success
                        LocationAccess.Approximate -> ChipTone.Info
                        LocationAccess.None -> ChipTone.Warning
                    },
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
                    description = "Dipakai tombol \"Ambil foto\" untuk memotret makanan. " +
                        "Tanpa izin, kamu tetap bisa memilih foto dari galeri.",
                    statusText = if (cameraGranted) "Diizinkan" else "Belum diizinkan",
                    tone = if (cameraGranted) ChipTone.Success else ChipTone.Warning,
                )
                PermissionRow(
                    title = "Foto dan galeri",
                    description = "Memilih foto makanan dari galeri lewat pemilih foto Android. " +
                        "Hanya foto yang kamu pilih yang dibagikan.",
                    statusText = when (mediaAccess) {
                        MediaAccess.Full -> "Diizinkan"
                        MediaAccess.Partial -> "Sebagian"
                        MediaAccess.None -> "Belum diizinkan"
                    },
                    tone = when (mediaAccess) {
                        MediaAccess.Full -> ChipTone.Success
                        MediaAccess.Partial -> ChipTone.Info
                        MediaAccess.None -> ChipTone.Warning
                    },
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

private fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    runCatching { context.startActivity(intent) }
}
