package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PermissionIntroDialog(
    onContinue: () -> Unit,
    onSkip: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onSkip,
        title = { Text(text = "Izinkan akses SpoonShare", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Agar SpoonShare berjalan maksimal, kami akan meminta empat izin sekali saja:",
                    fontSize = 13.sp,
                    color = AppColors.Neutral,
                )
                IntroItem(
                    title = "Lokasi",
                    description = "Mengisi titik donasi dari posisimu. Di Android 12 ke atas kamu bisa memilih lokasi presisi atau perkiraan.",
                )
                IntroItem(
                    title = "Notifikasi",
                    description = "Kabar donasi baru di sekitarmu dan status donasimu.",
                )
                IntroItem(
                    title = "Kamera",
                    description = "Memotret makanan langsung dari tombol \"Ambil foto\".",
                )
                IntroItem(
                    title = "Foto dan galeri",
                    description = "Memilih foto makanan yang sudah ada di HP-mu.",
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Semua izin bersifat pilihan. Kalau ditolak, aplikasi tetap bisa dipakai, " +
                        "dan kamu bisa mengubahnya kapan saja lewat Profil > Pengaturan izin.",
                    fontSize = 12.sp,
                    color = AppColors.Neutral,
                )
            }
        },
        confirmButton = {
            AppButton(text = "Lanjutkan", onClick = onContinue, height = 40.dp)
        },
        dismissButton = {
            TextButton(onClick = onSkip) {
                Text(text = "Nanti saja", color = AppColors.BrandDark, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

@Composable
private fun IntroItem(title: String, description: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(text = description, fontSize = 12.sp, color = AppColors.Neutral)
    }
}
