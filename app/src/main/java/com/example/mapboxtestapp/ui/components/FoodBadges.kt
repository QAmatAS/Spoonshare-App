package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.data.model.FoodTag
import java.util.Locale

/** Meaning of a status pill; each tone has one fixed colour pair (see [AppColors]). */
enum class ChipTone(val background: Color, val foreground: Color) {
    Success(AppColors.SuccessSoft, AppColors.Success),
    Info(AppColors.InfoSoft, AppColors.Info),
    Warning(AppColors.WarningSoft, AppColors.Warning),
    Danger(AppColors.DangerSoft, AppColors.Danger),
    Neutral(AppColors.NeutralSoft, AppColors.Neutral),
}

/**
 * Picks the tone from the label text, so the same word always has the same colour on every
 * screen: green = available/ok, blue = reserved or verified, amber = waiting, red = rejected,
 * grey = over (expired, cancelled, done).
 */
internal fun chipToneOf(text: String, isPrimary: Boolean = true): ChipTone {
    val label = text.lowercase(Locale.ROOT)
    return when {
        "tolak" in label || "gagal" in label -> ChipTone.Danger
        "menunggu" in label -> ChipTone.Warning
        "tersedia" in label -> ChipTone.Success
        "terverifikasi" in label || "dipesan" in label || "diklaim" in label -> ChipTone.Info
        "kedaluwarsa" in label || "dibatalkan" in label || "selesai" in label || "diambil" in label -> ChipTone.Neutral
        isPrimary -> ChipTone.Info
        else -> ChipTone.Neutral
    }
}

/**
 * Tag pill for a food listing (availability or verification tag). Its colour follows the
 * meaning of the text, see [chipToneOf].
 *
 * @param tag Tag text.
 * @param modifier Custom modifier for the chip container.
 * @param compact Use the smaller card size instead of the larger detail size.
 */
@Composable
fun FoodTagChip(
    tag: FoodTag,
    modifier: Modifier = Modifier,
    compact: Boolean = true,
) {
    val tone = chipToneOf(tag.text, tag.isPrimary)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(tone.background)
            .padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 3.dp else 4.dp,
            ),
    ) {
        Text(
            text = tag.text,
            color = tone.foreground,
            fontSize = if (compact) 11.sp else 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/**
 * Small chip telling the owner that a queued write has not reached the server yet.
 *
 * @param isError Whether the queued write failed instead of still pending.
 * @param modifier Custom modifier for the chip container.
 * @param compact Use the smaller card size instead of the larger detail size.
 */
@Composable
fun SyncStatusChip(
    isError: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = true,
) {
    val tone = if (isError) ChipTone.Danger else ChipTone.Warning

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(tone.background)
            .padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 3.dp else 4.dp,
            ),
    ) {
        Text(
            text = if (isError) "Gagal sinkron" else "Menunggu sinkron",
            color = tone.foreground,
            fontSize = if (compact) 11.sp else 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
