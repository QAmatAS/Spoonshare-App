package com.example.mapboxtestapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mapboxtestapp.ui.screen.LoginScreen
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
    startDestination: AppDestination = AppDestination.Welcome,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination.route,
        modifier = modifier,
    ) {
        composable(AppDestination.Welcome.route) {
            WelcomeScreen(
                onLoginClick = { navController.navigateTo(AppDestination.Login) },
                onSignUpClick = { /* TODO: navigate to sign up */ },
                onSocialLoginClick = { /* TODO: handle social login */ },
            )
        }

        composable(AppDestination.Login.route) {
            LoginScreen(
                onLoginClick = { _, _ -> /* TODO: authenticate */ },
                onSocialLoginClick = { /* TODO: handle social login */ },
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
