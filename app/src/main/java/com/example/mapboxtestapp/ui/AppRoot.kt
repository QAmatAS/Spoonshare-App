package com.example.mapboxtestapp.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.data.permission.AppPermissions
import com.example.mapboxtestapp.data.session.SessionState
import com.example.mapboxtestapp.di.AppContainer
import com.example.mapboxtestapp.ui.components.FadeSlideIn
import com.example.mapboxtestapp.ui.components.GreetingTracker
import com.example.mapboxtestapp.ui.components.PermissionIntroDialog
import com.example.mapboxtestapp.ui.navigation.AppDestination
import com.example.mapboxtestapp.ui.navigation.AppNavHost
import com.example.mapboxtestapp.ui.theme.PacificoFontFamily
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import kotlinx.coroutines.delay

private const val SPLASH_MIN_MS = 1600L

private const val STAGE_SPLASH = 0
private const val STAGE_GUEST = 1
private const val STAGE_HOME = 2

@Composable
fun AppRoot(
    notificationFoodId: String? = null,
    onNotificationHandled: () -> Unit = {},
) {
    val sessionState by AppContainer.sessionRepository.state.collectAsState()

    var minSplashDone by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(SPLASH_MIN_MS)
        minSplashDone = true
    }

    val stage = when {
        !minSplashDone || sessionState == SessionState.Loading -> STAGE_SPLASH
        sessionState is SessionState.LoggedIn -> STAGE_HOME
        else -> STAGE_GUEST
    }

    LaunchedEffect(stage) {
        if (stage == STAGE_GUEST) GreetingTracker.reset()
    }

    var showPermissionIntro by rememberSaveable { mutableStateOf(false) }
    val firstLaunchPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    LaunchedEffect(stage) {
        if (stage != STAGE_SPLASH && !AppContainer.permissionPromptStore.hasPrompted()) {
            showPermissionIntro = true
        }
    }

    if (showPermissionIntro) {
        PermissionIntroDialog(
            onContinue = {
                showPermissionIntro = false
                AppContainer.permissionPromptStore.markPrompted()
                firstLaunchPermissionLauncher.launch(AppPermissions.firstLaunchPermissions())
            },
            onSkip = {
                showPermissionIntro = false
                AppContainer.permissionPromptStore.markPrompted()
            },
        )
    }

    Crossfade(
        targetState = stage,
        animationSpec = tween(durationMillis = 450),
        label = "SessionStageCrossfade",
    ) { current ->
        when (current) {
            STAGE_SPLASH -> SessionSplash()

            STAGE_GUEST -> AppNavHost(startDestination = AppDestination.Welcome)

            else -> AppNavHost(
                startDestination = AppDestination.Home,
                notificationFoodId = notificationFoodId,
                onNotificationHandled = onNotificationHandled,
            )
        }
    }
}

@Composable
private fun SessionSplash() {
    val pulse = rememberInfiniteTransition(label = "SplashPulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "SplashPulseScale",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFD9F1EE), Color.White))),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            FadeSlideIn(offsetY = 12.dp) {
                Box(
                    modifier = Modifier
                        .size(132.dp)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                        .clip(RoundedCornerShape(36.dp)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_background),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = "Logo SpoonShare",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            FadeSlideIn(delayMillis = 250, modifier = Modifier.padding(top = 20.dp)) {
                Text(
                    text = "SpoonShare",
                    fontSize = 38.sp,
                    fontFamily = PacificoFontFamily,
                    color = PrimaryTeal,
                )
            }

            FadeSlideIn(delayMillis = 500, modifier = Modifier.padding(top = 6.dp)) {
                Text(
                    text = "One meal shared is one life cared",
                    fontSize = 14.sp,
                    color = Color(0xFF5F6B6A),
                )
            }
        }
    }
}
