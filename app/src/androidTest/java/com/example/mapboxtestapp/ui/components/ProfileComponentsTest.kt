package com.example.mapboxtestapp.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Compose UI coverage for the stateless profile sections extracted for the Profile screen.
 */
@RunWith(AndroidJUnit4::class)
class ProfileComponentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun profileStatsCard_showsBothCounts() {
        composeRule.setContent {
            ProfileStatsCard(submitted = 3, approved = 2)
        }

        composeRule.onNodeWithText("3").assertIsDisplayed()
        composeRule.onNodeWithText("Total Contribution").assertIsDisplayed()
        composeRule.onNodeWithText("2").assertIsDisplayed()
        composeRule.onNodeWithText("Disetujui").assertIsDisplayed()
    }

    @Test
    fun emptyActiveListingCard_createButtonCallsBack() {
        var clicked = false

        composeRule.setContent {
            EmptyActiveListingCard(onCreateListingClick = { clicked = true })
        }

        composeRule.onNodeWithText("No active listings yet").assertIsDisplayed()
        composeRule.onNodeWithText("Create a listing").performClick()

        composeRule.waitForIdle()
        assertTrue(clicked)
    }

    @Test
    fun accountSection_turningNotificationsOffCallsBack() {
        var enabled = true
        var changed: Boolean? = null

        composeRule.setContent {
            ProfileAccountSection(
                notificationsEnabled = enabled,
                onNotificationsEnabledChange = {
                    enabled = it
                    changed = it
                },
                onLogOutClick = {},
            )
        }

        composeRule.onNode(isToggleable()).assertIsOn().performClick()
        composeRule.waitForIdle()

        assertFalse(enabled)
        assertEquals(false, changed)
    }
}
