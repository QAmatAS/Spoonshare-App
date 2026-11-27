package com.example.mapboxtestapp.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Photo section of the donation form: two buttons (gallery / camera), the chosen photos as
 * small thumbnails, and a "Hapus semua" link.
 *
 * @param photoCount Number of photos currently selected.
 * @param onAddPhotoClick Opens the system photo picker (gallery).
 * @param onClearPhotos Callback when the user taps "Hapus semua".
 * @param maxPhotos Maximum number of photos allowed, shown in the label.
 * @param modifier Custom modifier for the container.
 * @param photoUris The selected photos, shown as thumbnails.
 * @param onTakePhotoClick Opens the camera. When null the camera button is not shown.
 */
@Composable
fun PhotoPickerBox(
    photoCount: Int,
    onAddPhotoClick: () -> Unit,
    onClearPhotos: () -> Unit,
    modifier: Modifier = Modifier,
    maxPhotos: Int = 5,
    photoUris: List<Uri> = emptyList(),
    onTakePhotoClick: (() -> Unit)? = null,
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
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFFAFAFA),
            border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PhotoSourceButton(
                        text = if (photoCount == 0) "Dari galeri" else "Tambah galeri",
                        onClick = onAddPhotoClick,
                        modifier = Modifier.weight(1f),
                    )

                    if (onTakePhotoClick != null) {
                        PhotoSourceButton(
                            text = "Ambil foto",
                            onClick = onTakePhotoClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                if (photoUris.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        photoUris.take(maxPhotos).forEach { uri ->
                            AsyncImage(
                                model = uri,
                                contentDescription = "Foto dipilih",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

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

@Composable
private fun PhotoSourceButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, PrimaryTeal),
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = PrimaryTeal,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PhotoPickerBoxPreview() {
    PhotoPickerBox(
        photoCount = 2,
        onAddPhotoClick = {},
        onClearPhotos = {},
        onTakePhotoClick = {},
        modifier = Modifier.fillMaxWidth(),
    )
}
