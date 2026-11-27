package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * SpoonShare design tokens shared by buttons, chips and dialogs, so every screen speaks the
 * same visual language: one brand colour, one danger colour, one corner radius.
 */
object AppColors {
    /** Brand teal for large surfaces (nav, headers). */
    val Brand = Color(0xFF1FB9AA)

    /** Darker brand teal: text and filled buttons (white text on it stays readable). */
    val BrandDark = Color(0xFF0D7C66)

    /** Destructive actions: reject, delete, cancel donation. */
    val Danger = Color(0xFFB3261E)
    val DangerSoft = Color(0xFFFDECEA)

    val Success = Color(0xFF1B7F3B)
    val SuccessSoft = Color(0xFFE6F4EA)
    val Warning = Color(0xFF9A6700)
    val WarningSoft = Color(0xFFFFF4E5)
    val Info = Color(0xFF1565C0)
    val InfoSoft = Color(0xFFE8F1FB)
    val Neutral = Color(0xFF5F6B6A)
    val NeutralSoft = Color(0xFFF2F4F7)
}

/** Corner radius of buttons and small cards. */
private val AppButtonShape = RoundedCornerShape(10.dp)

/**
 * The four button styles of the app:
 * - [Primary]: the main action of a card or form (filled, dark teal).
 * - [Secondary]: a safe, less important action (outlined, teal): Edit, Batal, Simpan nanti.
 * - [Danger]: a destructive action (outlined, red): Hapus, Tolak, Batalkan donasi.
 * - [DangerFilled]: the confirm button of a destructive dialog (filled, red).
 */
enum class AppButtonStyle { Primary, Secondary, Danger, DangerFilled }

/**
 * One consistent button for cards and dialogs.
 *
 * @param text Label; always one line.
 * @param style See [AppButtonStyle].
 * @param height 36 dp on cards, 44-48 dp for the main button of a form.
 */
@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AppButtonStyle = AppButtonStyle.Primary,
    enabled: Boolean = true,
    height: androidx.compose.ui.unit.Dp = 36.dp,
) {
    val padding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)

    when (style) {
        AppButtonStyle.Primary, AppButtonStyle.DangerFilled -> {
            val container = if (style == AppButtonStyle.Primary) AppColors.BrandDark else AppColors.Danger
            Button(
                onClick = onClick,
                enabled = enabled,
                shape = AppButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = container,
                    contentColor = Color.White,
                ),
                contentPadding = padding,
                modifier = modifier.height(height),
            ) {
                ButtonLabel(text)
            }
        }

        AppButtonStyle.Secondary, AppButtonStyle.Danger -> {
            val tint = if (style == AppButtonStyle.Secondary) AppColors.BrandDark else AppColors.Danger
            OutlinedButton(
                onClick = onClick,
                enabled = enabled,
                shape = AppButtonShape,
                border = BorderStroke(1.dp, tint),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = tint),
                contentPadding = padding,
                modifier = modifier.height(height),
            ) {
                ButtonLabel(text)
            }
        }
    }
}

@Composable
private fun ButtonLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        softWrap = false,
    )
}
