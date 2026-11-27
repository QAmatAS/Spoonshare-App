package com.example.mapboxtestapp.ui.screen

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.ui.components.DiscardChangesDialog
import com.example.mapboxtestapp.ui.components.FormFieldInput
import com.example.mapboxtestapp.ui.components.RequiredFieldNote
import com.example.mapboxtestapp.ui.components.ProfilePhotoPicker
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.viewmodel.EditProfileUiState
import com.example.mapboxtestapp.ui.viewmodel.EditProfileViewModel

private val ScreenBackground = Color(0xFFF6F8F8)
private val TextPrimary = Color(0xFF1E2D2C)
private val TextSecondary = Color(0xFF758584)
private val CardBorderColor = Color(0xFFE8EEEE)

/**
 * "Ubah profil" screen: edit the name, bio, phone and avatar shown on the profile.
 *
 * The current values are seeded from the cached session profile. The backend has no
 * profile update endpoint yet, so [EditProfileViewModel] stores the changes in the local
 * session cache and the Profile screen reflects them immediately.
 *
 * @param viewModel Backs the form with the session profile.
 * @param onBack Callback when the back button is tapped.
 * @param onSaved Callback once the changes have been applied.
 */
@Composable
fun EditProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: EditProfileViewModel = viewModel(),
    onBack: () -> Unit = {},
    onSaved: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) onSaved()
    }

    // Unsaved-changes guard: remember what the form started with (the ViewModel fills it in
    // a moment after opening) and ask before leaving if anything differs.
    val currentValues = listOf(uiState.displayName, uiState.bio, uiState.phone, uiState.avatarUrl)
    var startValues by remember { mutableStateOf<List<String>?>(null) }
    var showDiscardDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.displayName.isNotBlank()) {
        if (startValues == null && uiState.displayName.isNotBlank()) {
            startValues = currentValues
        }
    }

    val isDirty = startValues != null && !uiState.saved && currentValues != startValues

    BackHandler(enabled = isDirty) { showDiscardDialog = true }

    if (showDiscardDialog) {
        DiscardChangesDialog(
            onKeepEditing = { showDiscardDialog = false },
            onDiscard = {
                showDiscardDialog = false
                onBack()
            },
        )
    }

    EditProfileContent(
        uiState = uiState,
        onBack = { if (isDirty) showDiscardDialog = true else onBack() },
        onDisplayNameChange = viewModel::onDisplayNameChange,
        onBioChange = viewModel::onBioChange,
        onPhoneChange = viewModel::onPhoneChange,
        onAvatarPicked = viewModel::onAvatarPicked,
        onRemoveAvatar = viewModel::onRemoveAvatar,
        onSave = viewModel::save,
        modifier = modifier,
    )
}

/** Stateless body so previews can render the form without a ViewModel. */
@Composable
fun EditProfileContent(
    uiState: EditProfileUiState,
    onBack: () -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onBioChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onAvatarPicked: (Uri) -> Unit,
    onRemoveAvatar: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding(),
    ) {
        // Top bar
        Surface(
            color = Color.White,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = "Kembali",
                        tint = TextPrimary,
                    )
                }

                Text(
                    text = "Ubah Profil",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Avatar upload field
            ProfilePhotoPicker(
                avatarUrl = uiState.avatarUrl,
                onPhotoPicked = onAvatarPicked,
                onRemovePhoto = onRemoveAvatar,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Informasi ini tampil di profilmu.",
                fontSize = 12.sp,
                color = TextSecondary,
            )

            Spacer(modifier = Modifier.height(4.dp))

            RequiredFieldNote()

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, CardBorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    FormFieldInput(
                        label = "Nama tampilan *",
                        value = uiState.displayName,
                        onValueChange = onDisplayNameChange,
                        placeholder = "Nama yang terlihat oleh pengguna lain",
                    )

                    FormFieldInput(
                        label = "Bio",
                        value = uiState.bio,
                        onValueChange = onBioChange,
                        placeholder = "Ceritakan singkat tentang dirimu",
                        singleLine = false,
                        minLines = 3,
                    )

                    FormFieldInput(
                        label = "Nomor telepon",
                        value = uiState.phone,
                        onValueChange = onPhoneChange,
                        placeholder = "Contoh: +6281234567890",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    )
                }
            }

            uiState.errorMessage?.let { message ->
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = message,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFB3261E),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Perubahan profil saat ini disimpan di perangkat ini.",
                fontSize = 12.sp,
                color = TextSecondary,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = onSave,
                enabled = !uiState.isSaving,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryTeal,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(
                        text = "Simpan perubahan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditProfileScreenPreview() {
    EditProfileContent(
        uiState = EditProfileUiState(
            displayName = "Maya Lin",
            bio = "Suka berbagi makanan layak konsumsi.",
            phone = "+6281234567890",
            avatarUrl = "",
        ),
        onBack = {},
        onDisplayNameChange = {},
        onBioChange = {},
        onPhoneChange = {},
        onAvatarPicked = {},
        onRemoveAvatar = {},
        onSave = {},
    )
}
