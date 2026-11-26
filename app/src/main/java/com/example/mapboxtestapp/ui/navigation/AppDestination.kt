package com.example.mapboxtestapp.ui.navigation

/**
 * Central list of every destination (screen) in the app.
 *
 * The route strings are the only place screen names are defined, so adding a new
 * screen means adding one entry here plus one `composable(...)` block in
 * [AppNavHost].
 */
sealed class AppDestination(val route: String) {
    data object Welcome : AppDestination("welcome")
    data object Login : AppDestination("login")
    data object SignUp : AppDestination("sign_up")
    data object Home : AppDestination("home")
    data object Profile : AppDestination("profile")
    data object EditProfile : AppDestination("edit_profile")
}
