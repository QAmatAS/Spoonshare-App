package com.example.mapboxtestapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import kotlinx.coroutines.delay

/**
 * Remembers which account has already been greeted in this app process, so the banner
 * shows once after signing in and not every time Home is re-created (e.g. back from Profile).
 */
object GreetingTracker {
    @Volatile
    var greetedKey: String? = null

    /** Called on logout so the next sign-in is greeted again. */
    fun reset() {
        greetedKey = null
    }
}

/**
 * Welcome banner that slides in from the top for a few seconds after signing in or
 * signing up, then slides away on its own.
 *
 * @param userKey Stable id of the signed-in account (e.g. its e-mail); `null` shows nothing.
 * @param name Display name; only the first word is used.
 * @param isAdmin Admins get a different second line.
 */
@Composable
fun WelcomeGreeting(
    userKey: String?,
    name: String,
    isAdmin: Boolean,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(userKey) {
        if (userKey == null || GreetingTracker.greetedKey == userKey) return@LaunchedEffect
        GreetingTracker.greetedKey = userKey
        delay(500)
        visible = true
        delay(3400)
        visible = false
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
            initialOffsetY = { -it },
        ) + fadeIn(animationSpec = tween(250)),
        exit = slideOutVertically(
            animationSpec = tween(300),
            targetOffsetY = { -it },
        ) + fadeOut(animationSpec = tween(250)),
    ) {
        val firstName = name.trim().substringBefore(' ').ifBlank { "teman" }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = PrimaryTeal,
            shadowElevation = 8.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "👋", fontSize = 26.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Halo, $firstName!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = if (isAdmin) {
                            "Mode admin aktif: tinjau donasi dan volunteer."
                        } else {
                            "Yuk temukan atau bagikan makanan hari ini."
                        },
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.92f),
                    )
                }
            }
        }
    }
}
