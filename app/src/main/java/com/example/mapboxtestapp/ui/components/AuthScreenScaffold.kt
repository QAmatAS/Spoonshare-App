package com.example.mapboxtestapp.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.ui.theme.PacificoFontFamily
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Shared scaffold for the Login and Sign Up screens: brand title, subtitle, form content
 * and the bottom illustration.
 *
 * @param title Large script-style title.
 * @param subtitle Short line under the title.
 * @param imagePainter Optional custom painter to override the bottom illustration.
 * @param imageRes Drawable used for the bottom illustration when [imagePainter] is null.
 * @param imageContentDescription Accessibility description for the illustration.
 * @param modifier Custom modifier for the root container.
 * @param contentTopSpacing Gap between the subtitle and [content].
 * @param imageHeight Height of the bottom illustration.
 * @param content Form fields and actions.
 */
@Composable
fun AuthScreenScaffold(
    title: String,
    subtitle: String,
    imageContentDescription: String,
    modifier: Modifier = Modifier,
    imagePainter: Painter? = null,
    @DrawableRes imageRes: Int = R.drawable.illus_login,
    contentTopSpacing: Dp = 32.dp,
    imageHeight: Dp = 220.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Shrink the scroll viewport above the keyboard so focused fields stay visible.
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = title,
                    fontSize = 42.sp,
                    fontFamily = PacificoFontFamily,
                    color = PrimaryTeal,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextDark,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(contentTopSpacing))

                content()
            }

            // Bottom illustration (original vector artwork).
            Image(
                painter = imagePainter ?: painterResource(id = imageRes),
                contentDescription = imageContentDescription,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight)
                    .padding(top = 12.dp),
                contentScale = ContentScale.Fit,
            )
        }
    }
}
