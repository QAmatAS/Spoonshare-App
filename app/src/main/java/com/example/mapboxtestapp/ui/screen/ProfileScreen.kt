package com.example.mapboxtestapp.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.FoodTag
import com.example.mapboxtestapp.data.model.User
import com.example.mapboxtestapp.ui.components.PermissionSettingsDialog
import com.example.mapboxtestapp.ui.components.ProfileAccountSection
import com.example.mapboxtestapp.ui.components.ProfileActiveListingSection
import com.example.mapboxtestapp.ui.components.ProfileHeaderSection
import com.example.mapboxtestapp.ui.components.ProfileStatsCard
import com.example.mapboxtestapp.ui.viewmodel.ProfileViewModel

// Color Palette matching design
private val ScreenBackground = Color(0xFFF6F8F8)
private val TextPrimary = Color(0xFF1E2D2C)
private val TextSecondary = Color(0xFF758584)

/**
 * Profile Screen: the signed-in user's identity, stats, current active listings and account
 * actions, all sourced from `/api/me` and the owner listing cache (Room, so it renders offline).
 *
 * Profile editing is available through the pencil button on the banner. Because the
 * backend does not expose `PATCH /api/me` yet, edits are persisted to the local session
 * cache and reflected immediately; server sync stays pending (workstream B2).
 *
 * @param viewModel Feeds the screen from the session cache and Room.
 * @param onFilterClick Callback when the top-right sliders button is clicked.
 * @param onCreateListingClick Callback when the create-listing CTA is clicked.
 * @param onLogOutClick Callback when Log Out is clicked.
 */
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(),
    onEditProfileClick: () -> Unit = {},
    onFilterClick: () -> Unit = {},
    onCreateListingClick: () -> Unit = {},
    onLogOutClick: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()

    ProfileContent(
        user = uiState.user,
        activeListings = uiState.activeListings,
        errorMessage = uiState.errorMessage,
        notificationsEnabled = uiState.notificationsEnabled,
        onEditProfileClick = onEditProfileClick,
        onFilterClick = onFilterClick,
        onCreateListingClick = onCreateListingClick,
        onNotificationsEnabledChange = viewModel::setNotificationsEnabled,
        onLogOutClick = onLogOutClick,
        modifier = modifier,
    )
}

/** Stateless body so previews never instantiate a ViewModel or hit the network. */
@Composable
private fun ProfileContent(
    user: User?,
    activeListings: List<FoodItem>,
    errorMessage: String?,
    notificationsEnabled: Boolean,
    onEditProfileClick: () -> Unit,
    onFilterClick: () -> Unit,
    onCreateListingClick: () -> Unit,
    onNotificationsEnabledChange: (Boolean) -> Unit,
    onLogOutClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    // The sliders button on the banner opens the permission overview.
    var showPermissionSettings by remember { mutableStateOf(false) }

    if (showPermissionSettings) {
        PermissionSettingsDialog(onDismiss = { showPermissionSettings = false })
    }

    val displayName = user?.displayName?.takeIf { it.isNotBlank() } ?: user?.name ?: "Memuat profil…"
    val email = user?.email.orEmpty()
    val submitted = user?.totalSubmitted ?: 0
    val approved = user?.totalApproved ?: 0

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
        ) {
            ProfileHeaderSection(
                user = user,
                onEditProfileClick = onEditProfileClick,
                onFilterClick = {
                    showPermissionSettings = true
                    onFilterClick()
                },
            )

            Spacer(modifier = Modifier.height(56.dp))

            // User Info (Name, Email, role)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Text(
                    text = displayName,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )

                if (email.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = email,
                        fontSize = 14.sp,
                        color = TextSecondary,
                    )
                }

                user?.bio?.takeIf { it.isNotBlank() }?.let { bio ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = bio,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = TextSecondary,
                    )
                }

                user?.phone?.takeIf { it.isNotBlank() }?.let { phone ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = phone,
                        fontSize = 12.sp,
                        color = TextSecondary,
                    )
                }

                errorMessage?.let { message ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = message,
                        fontSize = 12.sp,
                        color = Color(0xFFB3261E),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            ProfileStatsCard(
                submitted = submitted,
                approved = approved,
                modifier = Modifier.padding(horizontal = 20.dp),
            )

            Spacer(modifier = Modifier.height(24.dp))

            ProfileActiveListingSection(
                activeListings = activeListings,
                onCreateListingClick = onCreateListingClick,
                modifier = Modifier.padding(horizontal = 20.dp),
            )

            Spacer(modifier = Modifier.height(24.dp))

            ProfileAccountSection(
                notificationsEnabled = notificationsEnabled,
                onNotificationsEnabledChange = onNotificationsEnabledChange,
                onLogOutClick = onLogOutClick,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileContent(
        user = User(
            id = "usr_preview",
            name = "Maya Lin",
            email = "maya@example.com",
            userId = "usr_9842a7f1",
            displayName = "Maya Lin",
            bio = "Suka berbagi makanan layak konsumsi.",
            phone = "+6281234567890",
            totalSubmitted = 3,
            totalApproved = 2,
        ),
        activeListings = listOf(
            FoodItem(
                id = "food_preview_1",
                title = "Nasi Kotak Ayam Bakar",
                portionText = "5 porsi",
                category = "Makanan Berat",
                location = "Lowokwaru, Malang",
                tags = listOf(
                    FoodTag("Tersedia", isPrimary = true),
                    FoodTag("Terverifikasi", isPrimary = true),
                ),
            ),
            FoodItem(
                id = "food_preview_2",
                title = "Gado-Gado Komplit",
                portionText = "3 porsi",
                category = "Sayuran",
                location = "Jl. Merdeka No. 18, Malang",
                tags = listOf(FoodTag("Dipesan", isPrimary = true)),
                status = "reserved",
            ),
        ),
        errorMessage = null,
        notificationsEnabled = false,
        onEditProfileClick = {},
        onFilterClick = {},
        onCreateListingClick = {},
        onNotificationsEnabledChange = {},
        onLogOutClick = {},
    )
}
