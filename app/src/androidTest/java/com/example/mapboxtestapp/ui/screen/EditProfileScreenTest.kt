package com.example.mapboxtestapp.ui.screen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.example.mapboxtestapp.ui.viewmodel.EditProfileUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

/**
 * Compose UI coverage for the "Ubah profil" form.
 *
 * The content composable is stateless, so these tests exercise the fields, the avatar
 * picker entry point and the save callback without a ViewModel or network access.
 */
@RunWith(AndroidJUnit4::class)
class EditProfileScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleState = EditProfileUiState(
        displayName = "Maya Lin",
        bio = "Suka berbagi makanan",
        phone = "+6281234567890",
        avatarUrl = "",
    )

    @Test
    fun editProfileContent_showsPrefilledFieldsAndActions() {
        composeRule.setContent {
            EditProfileContent(
                uiState = sampleState,
                onBack = {},
                onDisplayNameChange = {},
                onBioChange = {},
                onPhoneChange = {},
                onAvatarPicked = {},
                onRemoveAvatar = {},
                onSave = {},
            )
        }

        composeRule.onNodeWithText("Ubah profil").assertIsDisplayed()
        composeRule.onNodeWithText("Nama tampilan *").assertIsDisplayed()
        composeRule.onNodeWithText("Maya Lin").assertIsDisplayed()
        composeRule.onNodeWithText("Suka berbagi makanan").assertIsDisplayed()
        composeRule.onNodeWithText("+6281234567890").assertIsDisplayed()
        composeRule.onNodeWithText("Pilih foto").assertIsDisplayed()
        composeRule.onNodeWithText("Simpan perubahan").assertIsDisplayed()
    }

    @Test
    fun editProfileContent_changesName() {
        var displayName by mutableStateOf(sampleState.displayName)

        composeRule.setContent {
            EditProfileContent(
                uiState = sampleState.copy(displayName = displayName),
                onBack = {},
                onDisplayNameChange = { displayName = it },
                onBioChange = {},
                onPhoneChange = {},
                onAvatarPicked = {},
                onRemoveAvatar = {},
                onSave = {},
            )
        }

        composeRule.onNodeWithText("Maya Lin").performTextReplacement("Maya Updated")
        composeRule.waitForIdle()

        assertEquals("Maya Updated", displayName)
    }

    @Test
    fun editProfileContent_saveButtonCallsBack() {
        var saved = false

        composeRule.setContent {
            EditProfileContent(
                uiState = sampleState,
                onBack = {},
                onDisplayNameChange = {},
                onBioChange = {},
                onPhoneChange = {},
                onAvatarPicked = {},
                onRemoveAvatar = {},
                onSave = { saved = true },
            )
        }

        composeRule.onNodeWithText("Simpan perubahan").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertTrue(saved)
    }
}
