package com.example.mapboxtestapp.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

/**
 * SpoonShare's own light palette. Every screen is designed on a white surface with teal
 * accents, so dialogs, text fields and sheets must follow it instead of the phone's
 * wallpaper colors or dark mode (which made some text unreadable).
 */
private val LightColorScheme = lightColorScheme(
    primary = PrimaryTeal,
    onPrimary = Color.White,
    secondary = Color(0xFF0D7C66),
    onSecondary = Color.White,
    tertiary = Color(0xFF0D7C66),
    background = Color.White,
    onBackground = TextDark,
    surface = Color.White,
    onSurface = TextDark,
    surfaceVariant = Color(0xFFF1F5F5),
    onSurfaceVariant = Color(0xFF5F6B6A),
    error = Color(0xFFB3261E),
)

/**
 * @param darkTheme Off by default: the app only ships a light design.
 * @param dynamicColor Off by default so the brand colors are not replaced by wallpaper colors.
 */
@Composable
fun MapboxTestAppTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
