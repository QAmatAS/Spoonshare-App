package com.example.mapboxtestapp.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark
import com.example.mapboxtestapp.ui.viewmodel.VolunteerUiState

private val ErrorRed = Color(0xFFB3261E)

/**
 * "Join" tab: register as a volunteer, or see the status of an earlier application.
 *
 * What it shows depends on [state]:
 * - first load failed -> message + retry
 * - first load running -> spinner
 * - no application yet (or a rejected one the user chose to redo) -> the form
 * - otherwise -> [VolunteerStatusCard] (pending / approved / rejected)
 *
 * The form starts with the account's own name, email and phone (no fake data); the
 * KTP photo must be picked from the gallery.
 *
 * @param state NGO state from `VolunteerViewModel`.
 * @param initialName Account name used to pre-fill the form.
 * @param initialEmail Account email used to pre-fill the form.
 * @param initialPhone Account phone used to pre-fill the form (may be empty).
 * @param onRetry Reloads the user's application.
 * @param onSubmit Sends the form; the photo [Uri] is what the user picked.
 * @param onFormChanged Called when the user edits anything, so an old error can be cleared.
 * @param onInfoClick When set, the header shows a round "i" help button.
 */
@Composable
fun NgoFormBottomSheet(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    state: VolunteerUiState,
    initialName: String,
    initialEmail: String,
    initialPhone: String,
    onRetry: () -> Unit,
    onSubmit: (fullName: String, whatsapp: String, email: String, ktpUri: Uri?) -> Unit,
    onFormChanged: () -> Unit,
    modifier: Modifier = Modifier,
    onInfoClick: (() -> Unit)? = null,
) {
    // A rejected applicant opens the form again with "Daftar ulang".
    // It resets by itself once the application changes (e.g. rejected -> pending again).
    var reapplying by rememberSaveable(
        state.mine?.id,
        state.mine?.status,
        state.mine?.submittedAt,
    ) { mutableStateOf(false) }

    DraggableBottomSheet(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        title = "Gabung Volunteer",
        onInfoClick = onInfoClick,
        subtitle = "Daftar sebagai relawan NGO.",
        modifier = modifier,
        shadowElevation = 12.dp,
        useImePadding = true,
    ) {
        val mine = state.mine

        when {
            !state.mineLoaded && state.mineError != null -> SheetErrorState(
                message = state.mineError,
                onRetry = onRetry,
            )

            !state.mineLoaded -> SheetLoadingState()

            mine != null && !(mine.isRejected && reapplying) -> Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 12.dp),
            ) {
                VolunteerStatusCard(
                    volunteer = mine,
                    onRefresh = onRetry,
                    onReapply = { reapplying = true },
                )
            }

            else -> NgoApplicationForm(
                state = state,
                initialName = initialName,
                initialEmail = initialEmail,
                initialPhone = initialPhone,
                onSubmit = onSubmit,
                onFormChanged = onFormChanged,
            )
        }
    }
}

@Composable
private fun NgoApplicationForm(
    state: VolunteerUiState,
    initialName: String,
    initialEmail: String,
    initialPhone: String,
    onSubmit: (fullName: String, whatsapp: String, email: String, ktpUri: Uri?) -> Unit,
    onFormChanged: () -> Unit,
) {
    var fullName by rememberSaveable { mutableStateOf(initialName) }
    var whatsapp by rememberSaveable { mutableStateOf(initialPhone) }
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var ktpUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            ktpUri = uri
            onFormChanged()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 12.dp),
    ) {
        Text(
            text = "Data Diri",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
        )

        Spacer(modifier = Modifier.height(4.dp))

        RequiredFieldNote()

        Spacer(modifier = Modifier.height(14.dp))

        FormFieldInput(
            label = "Nama lengkap *",
            value = fullName,
            onValueChange = {
                fullName = it
                onFormChanged()
            },
            placeholder = "Masukkan nama lengkap Anda",
        )

        Spacer(modifier = Modifier.height(14.dp))

        FormFieldInput(
            label = "Nomor WhatsApp *",
            value = whatsapp,
            onValueChange = {
                whatsapp = it
                onFormChanged()
            },
            placeholder = "Contoh: +6281234567890",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        )

        Spacer(modifier = Modifier.height(14.dp))

        FormFieldInput(
            label = "Email *",
            value = email,
            onValueChange = {
                email = it
                onFormChanged()
            },
            placeholder = "Contoh: email@example.com",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        )

        Spacer(modifier = Modifier.height(14.dp))

        KtpPhotoPickerBox(
            photoUri = ktpUri,
            onPickClick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Foto KTP hanya dilihat admin untuk verifikasi dan tidak ditampilkan ke pengguna lain.",
            fontSize = 12.sp,
            color = Color(0xFF5F6B6A),
        )

        state.formError?.let { message ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = message, fontSize = 13.sp, color = ErrorRed)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onSubmit(fullName, whatsapp, email, ktpUri) },
            enabled = !state.isSubmitting,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryTeal,
                contentColor = Color.White,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            if (state.isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                Text(text = "Mengirim...", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            } else {
                Text(text = "Kirim pendaftaran", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

/** Box for the ID-card photo: shows a preview once a photo has been picked. */
@Composable
private fun KtpPhotoPickerBox(
    photoUri: Uri?,
    onPickClick: () -> Unit,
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
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onPickClick() },
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFFAFAFA),
            border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                if (photoUri != null) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = "Pratinjau foto KTP",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Text(
                    text = if (photoUri == null) "Pilih foto KTP dari galeri" else "Ganti foto KTP",
                    color = PrimaryTeal,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NgoFormBottomSheetPreview() {
    NgoFormBottomSheet(
        expanded = true,
        onExpandedChange = {},
        state = VolunteerUiState(mineLoaded = true),
        initialName = "Maya Lin",
        initialEmail = "maya@example.com",
        initialPhone = "+6281234567890",
        onRetry = {},
        onSubmit = { _, _, _, _ -> },
        onFormChanged = {},
    )
}
