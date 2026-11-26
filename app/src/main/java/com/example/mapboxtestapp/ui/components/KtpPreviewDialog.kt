package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Full-width dialog with an applicant's ID card.
 *
 * The photo is private on the backend: it is only served to an admin (or the owner)
 * that sends the Bearer token, so the request carries the `Authorization` header and
 * neither the memory nor the disk cache keeps a copy of the ID card.
 *
 * @param title Applicant name shown above the photo.
 * @param imageUrl Absolute KTP URL (use `resolveApiUrl(volunteer.ktpUrl)`).
 * @param bearerToken Current JWT; without it the server answers 401/404.
 * @param onDismiss Closes the dialog.
 */
@Composable
fun KtpPreviewDialog(
    title: String,
    imageUrl: String,
    bearerToken: String?,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val request = remember(imageUrl, bearerToken) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .apply {
                if (!bearerToken.isNullOrBlank()) {
                    addHeader("Authorization", "Bearer $bearerToken")
                }
            }
            .memoryCachePolicy(CachePolicy.DISABLED)
            .diskCachePolicy(CachePolicy.DISABLED)
            .build()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "KTP $title",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                )

                Spacer(modifier = Modifier.height(10.dp))

                SubcomposeAsyncImage(
                    model = request,
                    contentDescription = "Foto KTP $title",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp, max = 360.dp),
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = PrimaryTeal)
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Foto KTP tidak dapat dimuat.",
                                fontSize = 13.sp,
                                color = Color(0xFFB3261E),
                                textAlign = TextAlign.Center,
                            )
                        }
                    },
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text(text = "Tutup", color = PrimaryTeal, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
