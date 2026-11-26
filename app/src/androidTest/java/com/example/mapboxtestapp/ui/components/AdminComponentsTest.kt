package com.example.mapboxtestapp.ui.components

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.FoodTag
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Compose coverage for the admin-only navigation and pending-listing card. */
@RunWith(AndroidJUnit4::class)
class AdminComponentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun adminNavigation_showsOnlyExploreDonationsAndNgo() {
        composeRule.setContent {
            BottomNavigationBar(
                selectedTab = 0,
                onTabSelected = {},
                isAdmin = true,
            )
        }

        composeRule.onNodeWithText("Explore").assertIsDisplayed()
        composeRule.onNodeWithText("Donations").assertIsDisplayed()
        composeRule.onNodeWithText("NGO").assertIsDisplayed()
        composeRule.onAllNodesWithText("Contribute").assertCountEquals(0)
        composeRule.onAllNodesWithText("Join").assertCountEquals(0)
    }

    @Test
    fun adminPendingCard_approveAndRejectCallbacks() {
        var approved = false
        var rejected = false

        composeRule.setContent {
            AdminPendingListingCard(
                foodItem = FoodItem(
                    id = "food_pending",
                    title = "Nasi Kotak Ayam Bakar",
                    portionText = "5 porsi",
                    category = "Makanan Berat",
                    location = "Kantin Pusat",
                    contributorName = "Maya Lin",
                    tags = listOf(FoodTag("Tersedia", isPrimary = true)),
                    verificationStatus = "pending",
                ),
                onClick = {},
                onApprove = { approved = true },
                onReject = { rejected = true },
            )
        }

        composeRule.onNodeWithText("Nasi Kotak Ayam Bakar").assertIsDisplayed()
        composeRule.onNodeWithText("Setujui").performClick()
        composeRule.onNodeWithText("Tolak").performClick()

        composeRule.waitForIdle()
        assertTrue(approved)
        assertTrue(rejected)
    }
}
