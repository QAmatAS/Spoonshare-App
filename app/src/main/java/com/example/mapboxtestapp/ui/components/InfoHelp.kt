package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

private val InfoFill = Color(0xFFE0F2F1)
private val BodyGray = Color(0xFF5F6B6A)

/** Content of one help dialog: what a feature is, how to use it and (optionally) a pin legend. */
data class HelpTopic(
    val emoji: String,
    val title: String,
    val summary: String,
    val steps: List<String>,
    val showPinLegend: Boolean = false,
)

/** Help texts, one per tab (user and admin variants). */
object HelpTopics {
    val Explore = HelpTopic(
        emoji = "🗺️",
        title = "Jelajah",
        summary = "Peta makanan dan minuman gratis yang dibagikan orang-orang di sekitarmu. " +
            "Setiap pin adalah satu donasi yang sudah diperiksa admin.",
        steps = listOf(
            "Geser peta atau ketik di kolom pencarian untuk menemukan donasi.",
            "Ketuk pin atau kartu untuk melihat foto, lokasi, dan batas waktu konsumsi.",
            "Hubungi donatur lewat WhatsApp, lalu ambil di lokasi sebelum batas waktu habis.",
        ),
        showPinLegend = true,
    )

    val DonationsUser = HelpTopic(
        emoji = "🎁",
        title = "Donasi Saya",
        summary = "Semua donasi yang kamu bagikan beserta statusnya. Tombol di tiap kartu hanya muncul untuk donasimu sendiri.",
        steps = listOf(
            "Menunggu verifikasi: admin sedang memeriksa, belum tampil di Jelajah.",
            "Tersedia + Terverifikasi: tampil di Jelajah dan bisa diambil orang.",
            "Tandai dipesan: ada orang yang sudah berjanji mengambil. Donasi disembunyikan dari Jelajah supaya tidak ada yang datang sia-sia. Bisa dikembalikan lewat Tersedia lagi.",
            "Sudah diambil: makanan sudah diterima. Donasi selesai.",
            "Batalkan donasi: donasi dihentikan dan tidak bisa diaktifkan lagi.",
            "Ditolak: baca alasannya, lalu perbaiki lewat Edit.",
        ),
    )

    val DonationsAdmin = HelpTopic(
        emoji = "✅",
        title = "Antrean Verifikasi",
        summary = "Donasi baru yang menunggu pemeriksaanmu. Hanya donasi yang disetujui yang tampil di peta pengguna.",
        steps = listOf(
            "Ketuk kartu untuk melihat detail dan foto.",
            "Setujui jika makanan layak konsumsi dan lokasinya jelas.",
            "Tolak disertai alasan agar donatur bisa memperbaikinya.",
        ),
    )

    val Contribute = HelpTopic(
        emoji = "🍱",
        title = "Bagikan Donasi",
        summary = "Bagikan makanan atau minuman layak konsumsi yang berlebih kepada orang di sekitarmu.",
        steps = listOf(
            "Ambil foto dengan kamera atau pilih dari galeri, lalu isi judul, kategori, dan jumlah porsi.",
            "Tentukan lokasi pengambilan: ketik koordinat, pakai lokasi saat ini, atau pilih langsung di peta.",
            "Kirim. Donasimu tampil di peta setelah diverifikasi admin.",
        ),
    )

    val Join = HelpTopic(
        emoji = "🤝",
        title = "Gabung Volunteer",
        summary = "Daftar sebagai relawan NGO. Admin memeriksa identitasmu; setelah disetujui, statusmu menjadi Volunteer terverifikasi.",
        steps = listOf(
            "Isi nama, nomor WhatsApp, dan email.",
            "Unggah foto KTP untuk verifikasi identitas. Hanya admin yang dapat melihatnya.",
            "Tunggu persetujuan admin. Statusnya (menunggu, terverifikasi, atau ditolak) tampil di tab ini.",
        ),
    )

    val NgoAdmin = HelpTopic(
        emoji = "🤝",
        title = "Verifikasi Volunteer",
        summary = "Pendaftar volunteer NGO yang menunggu keputusanmu.",
        steps = listOf(
            "Periksa foto KTP pendaftar.",
            "Setujui jika data valid.",
            "Tolak disertai alasan jika data belum sesuai.",
        ),
    )
}

/**
 * Small round "i" button for the sheet headers. The visible circle is 26 dp but the touch
 * target is 40 dp.
 */
@Composable
fun InfoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .semantics { contentDescription = "Info tentang fitur ini" }
            .clickable(onClickLabel = "Buka info", role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        InfoBadge()
    }
}

@Composable
private fun InfoBadge(size: Int = 26) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(InfoFill)
            .border(1.5.dp, PrimaryTeal, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "i",
            fontSize = (size * 0.58f).sp,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic,
            fontFamily = FontFamily.Serif,
            color = PrimaryTeal,
        )
    }
}

/** Dialog explaining a feature: what it is, how to use it, and the pin colours for Jelajah. */
@Composable
fun HelpDialog(
    topic: HelpTopic,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InfoBadge(size = 30)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "${topic.emoji} ${topic.title}",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                )
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = topic.summary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = TextDark,
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Cara pakai",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryTeal,
                )

                Spacer(modifier = Modifier.height(6.dp))

                topic.steps.forEachIndexed { index, step ->
                    Row(modifier = Modifier.padding(bottom = 6.dp)) {
                        Text(
                            text = "${index + 1}.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BodyGray,
                            modifier = Modifier.width(20.dp),
                        )
                        Text(
                            text = step,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = BodyGray,
                        )
                    }
                }

                if (topic.showPinLegend) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Arti warna pin",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTeal,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FoodKind.entries.forEach { kind ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(kind.color),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = kind.label,
                                    fontSize = 13.sp,
                                    color = BodyGray,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Mengerti",
                    color = PrimaryTeal,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
    )
}
