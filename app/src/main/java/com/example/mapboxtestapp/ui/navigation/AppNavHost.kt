package com.example.mapboxtestapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mapboxtestapp.di.AppContainer
import com.example.mapboxtestapp.ui.screen.HomeScreen
import com.example.mapboxtestapp.ui.screen.LoginScreen
import com.example.mapboxtestapp.ui.screen.ProfileScreen
import com.example.mapboxtestapp.ui.screen.SignUpScreen
import com.example.mapboxtestapp.ui.screen.WelcomeScreen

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
) {
    NavHost(
        navController = navController,
        startDestination = startDestination.route,
        modifier = modifier,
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

        composable(AppDestination.Home.route) {
            HomeScreen(
                onProfileClick = {
                    navController.navigateTo(AppDestination.Profile)
                },
            )
        }

        composable(AppDestination.Profile.route) {
            ProfileScreen(
                onLogOutClick = {
                    // Clearing the session flips AppRoot back to the guest graph, so the
                    // whole stack (Home + Profile) is discarded instead of popped.
                    AppContainer.sessionRepository.logout()
                },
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
