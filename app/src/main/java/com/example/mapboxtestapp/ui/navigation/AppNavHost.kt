package com.example.mapboxtestapp.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mapboxtestapp.di.AppContainer
import com.example.mapboxtestapp.ui.screen.EditProfileScreen
import com.example.mapboxtestapp.ui.screen.HomeScreen
import com.example.mapboxtestapp.ui.screen.LoginScreen
import com.example.mapboxtestapp.ui.screen.ProfileScreen
import com.example.mapboxtestapp.ui.screen.SignUpScreen
import com.example.mapboxtestapp.ui.screen.WelcomeScreen

/** Saved-state key used to ask the Home screen to open the Contribute form on return. */
private const val OPEN_CONTRIBUTE_KEY = "open_contribute"

/**
 * Single place that wires every screen together.
 *
 * Because the screens live in a real navigation graph, the system back button
 * (or back gesture) automatically pops back to the previously visited screen -
 * e.g. back on the Login screen returns to the Welcome screen.
 *
 * @param navController Controller used to navigate; overridable for tests/previews.
 * @param startDestination First screen shown when the app starts.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: AppDestination = AppDestination.Home,
    notificationFoodId: String? = null,
    onNotificationHandled: () -> Unit = {},
) {
    // A notification may arrive while Profile/EditProfile is on top; return to Home so
    // HomeScreen can resolve and open the requested listing.
    LaunchedEffect(notificationFoodId) {
        if (notificationFoodId != null) {
            navController.navigate(AppDestination.Home.route) {
                launchSingleTop = true
                popUpTo(AppDestination.Home.route) { inclusive = false }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination.route,
        modifier = modifier,
        // Screens fade and drift sideways a little instead of cutting abruptly.
        enterTransition = {
            fadeIn(animationSpec = tween(320)) +
                slideInHorizontally(animationSpec = tween(320)) { it / 10 }
        },
        exitTransition = { fadeOut(animationSpec = tween(220)) },
        popEnterTransition = {
            fadeIn(animationSpec = tween(320)) +
                slideInHorizontally(animationSpec = tween(320)) { -it / 10 }
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(220)) +
                slideOutHorizontally(animationSpec = tween(320)) { it / 10 }
        },
    ) {
        composable(AppDestination.Welcome.route) {
            WelcomeScreen(
                onLoginClick = { navController.navigateTo(AppDestination.Login) },
                onSignUpClick = { navController.navigateTo(AppDestination.SignUp) },
                onSocialLoginClick = {
                    navController.navigate(AppDestination.Home.route) {
                        popUpTo(AppDestination.Welcome.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(AppDestination.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(AppDestination.Home.route) {
                        popUpTo(AppDestination.Welcome.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onSocialLoginClick = {
                    navController.navigate(AppDestination.Home.route) {
                        popUpTo(AppDestination.Welcome.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(AppDestination.SignUp.route) {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate(AppDestination.Home.route) {
                        popUpTo(AppDestination.Welcome.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable(AppDestination.Home.route) { entry ->
            val openContribute by entry.savedStateHandle
                .getStateFlow(OPEN_CONTRIBUTE_KEY, false)
                .collectAsState()

            HomeScreen(
                onProfileClick = {
                    navController.navigateTo(AppDestination.Profile)
                },
                openContributeRequest = openContribute,
                onOpenContributeHandled = {
                    entry.savedStateHandle[OPEN_CONTRIBUTE_KEY] = false
                },
                openFoodIdRequest = notificationFoodId,
                onOpenFoodHandled = onNotificationHandled,
            )
        }

        composable(AppDestination.Profile.route) {
            var showLogoutConfirm by remember { mutableStateOf(false) }

            if (showLogoutConfirm) {
                AlertDialog(
                    onDismissRequest = { showLogoutConfirm = false },
                    containerColor = Color.White,
                    title = { Text(text = "Keluar dari akun?", fontWeight = FontWeight.Bold) },
                    text = { Text(text = "Kamu perlu masuk lagi untuk membuka SpoonShare.") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showLogoutConfirm = false
                                // Clearing the session flips AppRoot back to the guest graph,
                                // so the whole stack (Home + Profile) is discarded instead of popped.
                                AppContainer.sessionRepository.logout()
                            },
                        ) {
                            Text(text = "Keluar", color = Color(0xFFB3261E))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLogoutConfirm = false }) {
                            Text(text = "Batal", color = Color(0xFF5F6B6A))
                        }
                    },
                )
            }

            ProfileScreen(
                onEditProfileClick = {
                    navController.navigateTo(AppDestination.EditProfile)
                },
                onCreateListingClick = {
                    // Return to Home and open the Contribute form automatically.
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(OPEN_CONTRIBUTE_KEY, true)
                    navController.popBackStack()
                },
                onLogOutClick = { showLogoutConfirm = true },
            )
        }

        composable(AppDestination.EditProfile.route) {
            EditProfileScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
    }
}

/**
 * Navigates to [destination] without stacking the same screen twice.
 */
private fun NavHostController.navigateTo(destination: AppDestination) {
    navigate(destination.route) {
        launchSingleTop = true
    }
}
