package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.data.remote.resolveApiUrl
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Floating search bar shown at the top of the Home screen.
 *
 * The text is not sent to the backend: the Home screen filters the listings it
 * already loaded, so typing only narrows the pins and the sheet list.
 *
 * @param searchQuery Current search text.
 * @param onSearchQueryChange Callback when the search text changes.
 * @param onProfileClick Callback when the profile avatar is tapped.
 * @param avatarUrl Signed-in user's avatar; blank/loading shows the bundled fallback.
 * @param modifier Custom modifier for the surface container.
 */
@Composable
fun TopSearchBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    avatarUrl: String = "",
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(8.dp, shape = CircleShape),
        shape = CircleShape,
        color = Color.White,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Search icon from the drawable
            Icon(
                painter = painterResource(id = R.drawable.ic_search),
                contentDescription = "Cari",
                tint = Color(0xFF757575),
                modifier = Modifier.size(24.dp),
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Search input field
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Cari makanan atau lokasi",
                        color = Color.Gray,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = TextDark,
                        fontSize = 16.sp,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // User Profile Avatar
            AsyncImage(
                model = resolveApiUrl(avatarUrl),
                contentDescription = "Foto profil",
                contentScale = ContentScale.Crop,
                fallback = painterResource(id = R.drawable.ic_avatar_default),
                error = painterResource(id = R.drawable.ic_avatar_default),
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, Color.White, CircleShape)
                    .clickable { onProfileClick() },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TopSearchBarPreview() {
    TopSearchBar(
        searchQuery = "",
        onSearchQueryChange = {},
        onProfileClick = {},
    )
}
