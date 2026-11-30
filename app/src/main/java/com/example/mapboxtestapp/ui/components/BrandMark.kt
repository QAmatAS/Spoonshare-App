package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.ui.theme.PacificoFontFamily
import com.example.mapboxtestapp.ui.theme.PrimaryTeal

@Composable
fun BrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f)),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.size(size),
        )
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = "Logo SpoonShare",
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.size(size),
        )
    }
}

@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    logoSize: Dp = 32.dp,
    textSize: TextUnit = 20.sp,
    textColor: Color = PrimaryTeal,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BrandLogo(size = logoSize)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "SpoonShare",
            fontSize = textSize,
            fontFamily = PacificoFontFamily,
            color = textColor,
        )
    }
}
