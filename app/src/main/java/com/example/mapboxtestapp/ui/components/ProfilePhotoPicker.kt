package com.example.mapboxtestapp.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.data.remote.resolveApiUrl
import com.example.mapboxtestapp.ui.theme.PrimaryTeal

/**
 * Profile photo field: circular preview plus a button that opens the system photo picker.
 *
 * @param avatarUrl Current avatar URL (`file://`, `content://` or remote); blank shows the
 *   bundled fallback.
 * @param onPhotoPicked Callback with the picked image URI.
 * @param onRemovePhoto Callback when the user removes the current photo.
 * @param modifier Custom modifier for the field container.
 */
@Composable
fun ProfilePhotoPicker(
    avatarUrl: String,
    onPhotoPicked: (Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPhotoPicked(uri)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = resolveApiUrl(avatarUrl),
            contentDescription = "Foto profil",
            fallback = painterResource(id = R.drawable.ic_avatar_default),
            error = painterResource(id = R.drawable.ic_avatar_default),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .border(3.dp, Color.White, CircleShape)
                .background(Color(0xFFE6F5F3), CircleShape),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = {
                    picker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, PrimaryTeal),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Pilih foto",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryTeal,
                )
            }

            if (avatarUrl.isNotBlank()) {
                TextButton(onClick = onRemovePhoto) {
                    Text(
                        text = "Hapus",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFB3261E),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Pilih gambar JPG atau PNG dari galeri.",
            fontSize = 12.sp,
            color = Color(0xFF758584),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfilePhotoPickerPreview() {
    ProfilePhotoPicker(
        avatarUrl = "",
        onPhotoPicked = {},
        onRemovePhoto = {},
        modifier = Modifier.padding(16.dp),
    )
}
