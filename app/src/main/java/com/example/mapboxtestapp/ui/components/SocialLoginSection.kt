package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.mapboxtestapp.ui.theme.SocialDarkBlue
import com.example.mapboxtestapp.ui.theme.SocialLightBlue
import com.example.mapboxtestapp.ui.theme.SocialPink
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Reusable Social Login Section Composable component.
 *
 * @param onSocialLoginClick Callback invoked when a social circle button is clicked.
 *                           Provides a string identifier ('light_blue', 'pink', 'dark_blue').
 * @param modifier Custom modifier for the root container.
 */
@Composable
fun SocialLoginSection(
    modifier: Modifier = Modifier,
    onSocialLoginClick: (String) -> Unit = {},
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 28.dp, bottom = 12.dp),
    ) {
        Text(
            text = "Other Login Method",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextDark,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Social Icon Circles
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SocialCircleButton(color = SocialLightBlue) {
                onSocialLoginClick("light_blue")
            }
            SocialCircleButton(color = SocialPink) {
                onSocialLoginClick("pink")
            }
            SocialCircleButton(color = SocialDarkBlue) {
                onSocialLoginClick("dark_blue")
            }
        }
    }
}

/**
 * Circle button component for social login methods.
 */
@Composable
fun SocialCircleButton(
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick),
    )
}

@Preview(showBackground = true)
@Composable
fun SocialLoginSectionPreview() {
    SocialLoginSection()
}
