package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Photo picker summary; the dashed "add" surface opens the system photo picker.
 *
 * @param photoCount Number of photos currently selected.
 * @param onAddPhotoClick Callback when the user taps the add surface.
 * @param onClearPhotos Callback when the user taps "Hapus semua".
 * @param maxPhotos Maximum number of photos allowed, shown in the label.
 * @param modifier Custom modifier for the container.
 */
@Composable
fun PhotoPickerBox(
    photoCount: Int,
    onAddPhotoClick: () -> Unit,
    onClearPhotos: () -> Unit,
    modifier: Modifier = Modifier,
    maxPhotos: Int = 5,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = "Foto makanan (maks. $maxPhotos)",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Surface(
            onClick = onAddPhotoClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFFAFAFA),
            border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "+",
                        color = PrimaryTeal,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = if (photoCount == 0) "Tambah foto" else "Tambah foto lain",
                        color = PrimaryTeal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (photoCount == 0) {
                            "Belum ada foto dipilih"
                        } else {
                            "$photoCount foto dipilih"
                        },
                        color = Color(0xFF757575),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                    )

                    if (photoCount > 0) {
                        Text(
                            text = "Hapus semua",
                            color = Color(0xFFB3261E),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { onClearPhotos() },
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PhotoPickerBoxPreview() {
    PhotoPickerBox(
        photoCount = 2,
        onAddPhotoClick = {},
        onClearPhotos = {},
        modifier = Modifier.fillMaxWidth(),
    )
}
