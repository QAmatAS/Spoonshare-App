package com.example.mapboxtestapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.di.AppContainer
import com.example.mapboxtestapp.data.session.SessionState
import com.example.mapboxtestapp.ui.navigation.AppDestination
import com.example.mapboxtestapp.ui.navigation.AppNavHost
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Decides between the authenticated graph (Home/Profile) and the guest graph
 * (Welcome/Login/SignUp) from [SessionState].
 *
 * A stored token is validated against `/api/me` first ([SessionState.Loading]); the
 * navigation stack is keyed by "signed in or not" so logging in or out rebuilds it
 * instead of leaving stale guest screens behind.
 */
@Composable
fun AppRoot(
    notificationFoodId: String? = null,
    onNotificationHandled: () -> Unit = {},
) {
    val sessionState by AppContainer.sessionRepository.state.collectAsState()

    when (sessionState) {
        SessionState.Loading -> SessionSplash()

        SessionState.LoggedOut -> key(false) {
            AppNavHost(startDestination = AppDestination.Welcome)
        }

        is SessionState.LoggedIn -> key(true) {
            AppNavHost(
                startDestination = AppDestination.Home,
                notificationFoodId = notificationFoodId,
                onNotificationHandled = onNotificationHandled,
            )
        }
    }
}

@Composable
private fun SessionSplash() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(
            color = PrimaryTeal,
            modifier = Modifier.size(32.dp),
        )

        Text(
            text = "SpoonShare",
            color = TextDark,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}
