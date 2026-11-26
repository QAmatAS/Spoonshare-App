package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Bottom sheet for NGO / Volunteer registration form ("Daftar Volunteer").
 *
 * Includes personal detail fields: full name, WhatsApp number, email, and KTP photo upload.
 *
 * @param expanded Whether the bottom sheet is currently expanded on screen.
 * @param onExpandedChange Callback when sheet expansion state changes.
 * @param modifier Custom modifier for the bottom sheet surface.
 * @param onSubmit Callback triggered when "Kirim pendaftaran" is clicked.
 */
@Composable
fun NgoFormBottomSheet(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onSubmit: (fullName: String, whatsappNumber: String, email: String, ktpPhotoName: String) -> Unit = { _, _, _, _ -> },
) {
    var fullName by remember { mutableStateOf("Narendra Atha") }
    var whatsappNumber by remember { mutableStateOf("+6281234567890") }
    var email by remember { mutableStateOf("narendra.volunteer@example.com") }
    var ktpPhotoName by remember { mutableStateOf("ktp_narendra.jpg") }

    DraggableBottomSheet(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        title = "Daftar Volunteer",
        subtitle = "Bantu verifikasi dan distribusi pangan di sekitarmu.",
        modifier = modifier,
        shadowElevation = 12.dp,
        useImePadding = true,
    ) {
        // Form content inside vertical scroll
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 12.dp),
        ) {
            Text(
                text = "Data diri",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Nama lengkap *
            FormFieldInput(
                label = "Nama lengkap *",
                value = fullName,
                onValueChange = { fullName = it },
                placeholder = "Masukkan nama lengkap Anda",
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Nomor WhatsApp *
            FormFieldInput(
                label = "Nomor WhatsApp *",
                value = whatsappNumber,
                onValueChange = { whatsappNumber = it },
                placeholder = "e.g. +6281234567890",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Email *
            FormFieldInput(
                label = "Email *",
                value = email,
                onValueChange = { email = it },
                placeholder = "e.g. email@example.com",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Foto KTP *
            KtpPhotoPickerBox(
                photoName = ktpPhotoName,
                onChangePhotoClick = {
                    ktpPhotoName = "ktp_narendra_updated.jpg"
                },
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Footer subtext
            Text(
                text = "* Wajib diisi  •  Gulir untuk melengkapi formulir",
                fontSize = 12.sp,
                color = Color(0xFF757575),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Submit Button: "Kirim pendaftaran"
            Button(
                onClick = {
                    onSubmit(fullName, whatsappNumber, email, ktpPhotoName)
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryTeal,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text(
                    text = "Kirim pendaftaran",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/** Component for Foto KTP upload box matching the screenshot. */
@Composable
private fun KtpPhotoPickerBox(
    photoName: String,
    onChangePhotoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = "Foto KTP *",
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
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = photoName,
                    color = TextDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Ganti foto KTP",
                    color = PrimaryTeal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onChangePhotoClick() },
                )
            }
        }
    }
}

// Capitalization alias so NGOFormBottomSheet or NgoFormBottomSheet both work seamlessly
@Composable
fun NGOFormBottomSheet(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onSubmit: (fullName: String, whatsappNumber: String, email: String, ktpPhotoName: String) -> Unit = { _, _, _, _ -> },
) {
    NgoFormBottomSheet(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier,
        onSubmit = onSubmit,
    )
}

@Preview(showBackground = true)
@Composable
fun NgoFormBottomSheetPreview() {
    NgoFormBottomSheet(
        expanded = true,
        onExpandedChange = {},
    )
}
