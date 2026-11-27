package com.example.mapboxtestapp.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.User
import com.example.mapboxtestapp.data.remote.resolveApiUrl

private val TextPrimary = Color(0xFF1E2D2C)
private val TextSecondary = Color(0xFF758584)
private val CardBorderColor = Color(0xFFE8EEEE)
private val LightTealContainer = Color(0xFFE6F5F3)
private val DarkTealAccent = Color(0xFF0D7C66)
private val LogoutBorder = Color(0xFFFCDCDC)
private val LogoutText = Color(0xFFD9383A)
private val LogoutBackground = Color(0xFFFFF7F7)

/**
 * Profile banner with the overlapping avatar, screen title, admin badge and filter button.
 *
 * @param user Signed-in user, or `null` while the profile is still loading.
 * @param onFilterClick Callback when the top-right filter button is clicked.
 * @param modifier Custom modifier for the header container.
 * @param onEditProfileClick Callback when the pencil button is clicked.
 */
@Composable
fun ProfileHeaderSection(
    user: User?,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
    onEditProfileClick: () -> Unit = {},
) {
    val avatarUrl = user?.avatarUrl?.takeIf { it.isNotBlank() }

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.profile_banner),
                contentDescription = "Banner profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            // Scrim gradient at top for text legibility.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.45f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Profil",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    if (user?.isAdmin == true) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Admin",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(DarkTealAccent)
                                .padding(horizontal = 8.dp, vertical = 1.dp),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = onEditProfileClick,
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_edit),
                                contentDescription = "Ubah profil",
                                tint = DarkTealAccent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    Surface(
                        onClick = onFilterClick,
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_sliders),
                                contentDescription = "Pengaturan izin",
                                tint = DarkTealAccent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        // Avatar photo overlapping the banner.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = 152.dp)
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            AsyncImage(
                model = resolveApiUrl(avatarUrl),
                contentDescription = "Foto profil",
                fallback = painterResource(id = R.drawable.ic_avatar_default),
                error = painterResource(id = R.drawable.ic_avatar_default),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .border(3.5.dp, Color.White, CircleShape)
                    .background(Color(0xFFE6F5F3), CircleShape),
            )
        }
    }
}

/** Two-column stats card (total contributions and approved count). */
@Composable
fun ProfileStatsCard(
    submitted: Int,
    approved: Int,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, CardBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = submitted.toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Total Kontribusi",
                    fontSize = 12.sp,
                    color = TextSecondary,
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(CardBorderColor),
            )

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = approved.toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Terverifikasi",
                    fontSize = 12.sp,
                    color = TextSecondary,
                )
            }
        }
    }
}

/**
 * "Active Listing" section: header with the count, the listing cards (or empty state) and
 * the create-listing CTA.
 */
@Composable
fun ProfileActiveListingSection(
    activeListings: List<FoodItem>,
    onCreateListingClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeListingCount = activeListings.size

    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Donasi Aktif",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
            )

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(LightTealContainer)
                    .padding(horizontal = 10.dp, vertical = 2.dp),
            ) {
                Text(
                    text = activeListingCount.toString(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkTealAccent,
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = if (activeListingCount == 0) {
                "Makanan yang kamu bagikan"
            } else {
                "$activeListingCount donasi aktif dari kontribusimu"
            },
            fontSize = 13.sp,
            color = TextSecondary,
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (activeListings.isEmpty()) {
            EmptyActiveListingCard(onCreateListingClick = onCreateListingClick)
        } else {
            // The current contributions themselves, not just the count.
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                activeListings.forEach { listing ->
                    FoodItemCard(foodItem = listing)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            CreateListingButton(
                onClick = onCreateListingClick,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

/** "Account" section: notification toggle and the log-out action. */
@Composable
fun ProfileAccountSection(
    onLogOutClick: () -> Unit,
    modifier: Modifier = Modifier,
    notificationsEnabled: Boolean = false,
    onNotificationsEnabledChange: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    var permissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDenied = false
            onNotificationsEnabledChange(true)
        } else {
            permissionDenied = true
            onNotificationsEnabledChange(false)
        }
    }

    fun hasNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    // Permission can be revoked from system Settings while the toggle is still stored ON.
    LaunchedEffect(notificationsEnabled) {
        if (notificationsEnabled && !hasNotificationPermission()) {
            permissionDenied = true
            onNotificationsEnabledChange(false)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Akun",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, CardBorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Notifikasi",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Atur pemberitahuan donasi baru",
                        fontSize = 12.sp,
                        color = TextSecondary,
                    )
                }

                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { checked ->
                        if (!checked) {
                            permissionDenied = false
                            onNotificationsEnabledChange(false)
                        } else if (hasNotificationPermission()) {
                            permissionDenied = false
                            onNotificationsEnabledChange(true)
                        } else {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = DarkTealAccent,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFE0E0E0),
                        uncheckedBorderColor = Color.Transparent,
                    ),
                )
            }
        }

        if (permissionDenied) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Izin notifikasi ditolak. Aktifkan lewat pengaturan Android.",
                fontSize = 12.sp,
                color = Color(0xFFB3261E),
            )
            TextButton(
                onClick = {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    context.startActivity(intent)
                },
            ) {
                Text(
                    text = "Buka pengaturan",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkTealAccent,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            onClick = onLogOutClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = LogoutBackground,
            border = BorderStroke(1.dp, LogoutBorder),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Keluar",
                    color = LogoutText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
