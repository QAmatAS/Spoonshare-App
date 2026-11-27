package com.example.mapboxtestapp.ui.screen

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.ui.components.FadeSlideIn
import com.example.mapboxtestapp.ui.theme.PacificoFontFamily
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Welcome Screen Composable matching the design reference.
 *
 * @param modifier Custom modifier for the root container.
 * @param onLoginClick Callback when the Login button is tapped.
 * @param onSignUpClick Callback when the Sign Up button is tapped.
 * @param onSocialLoginClick Unused: the placeholder social login buttons were removed. Kept so
 *   existing callers still compile.
 * @param customImagePainter Optional custom painter to override the top illustration.
 */
@Composable
fun WelcomeScreen(
    modifier: Modifier = Modifier,
    onLoginClick: () -> Unit = {},
    onSignUpClick: () -> Unit = {},
    onSocialLoginClick: (String) -> Unit = {},
    customImagePainter: Painter? = null,
) {
    // The illustration floats up and down slowly.
    val floating = rememberInfiniteTransition(label = "WelcomeFloat")
    val floatOffset by floating.animateFloat(
        initialValue = 0f,
        targetValue = -14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "WelcomeFloatOffset",
    )

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color.White,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Top Illustration
                FadeSlideIn(offsetY = 28.dp, durationMillis = 700) {
                    Image(
                        painter = customImagePainter
                            ?: painterResource(id = R.drawable.illus_welcome),
                        contentDescription = "Ilustrasi dua orang berbagi makanan",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(310.dp)
                            .graphicsLayer { translationY = floatOffset },
                        contentScale = ContentScale.Fit,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))

                // Brand Title - SpoonShare
                FadeSlideIn(delayMillis = 250) {
                    Text(
                        text = "SpoonShare",
                        fontSize = 42.sp,
                        fontFamily = PacificoFontFamily,
                        color = PrimaryTeal,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Subtitle / Description Text
                FadeSlideIn(delayMillis = 450) {
                    Text(
                        text = "Berbagi makanan layak konsumsi dengan sesama.\nTemukan, bagikan, dan ambil makanan\ndi sekitarmu dengan mudah.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = TextDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))

                // Action Buttons (Login & Sign Up)
                FadeSlideIn(delayMillis = 650, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Login Button
                        Button(
                            onClick = onLoginClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryTeal,
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        ) {
                            Text(
                                text = "Masuk",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        // Sign Up Button
                        OutlinedButton(
                            onClick = onSignUpClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(50),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryTeal),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = PrimaryTeal
                            )
                        ) {
                            Text(
                                text = "Daftar",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WelcomeScreenPreview() {
    WelcomeScreen()
}
