package com.example.mapboxtestapp.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.mapboxtestapp.ui.components.BottomNavigationBar
import com.example.mapboxtestapp.ui.components.HomeBottomSheet
import com.example.mapboxtestapp.ui.components.MapBoxView
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Main Home Screen composable.
 * Stacks 3 distinct layers in order:
 *  1. Mapbox View (Background layer)
 *  2. Bottom Sheet (Middle layer above map)
 *  3. Bottom Navigation Bar (Foreground layer at the bottom)
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onProfileClick: () -> Unit = {},
    onFilterClick: () -> Unit = {},
    onLocationClick: () -> Unit = {},
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Explore, 1: Donations, 2: Contribute

    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        // LAYER 1: Background Mapbox Map Component
        MapBoxView(
            modifier = Modifier.fillMaxSize(),
            latitude = -7.978,
            longitude = 112.634,
            zoomLevel = 14.0,
        )

        // LAYER 2: Bottom Sheet Stacked Above Map
        HomeBottomSheet(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 68.dp),
        )

        // FLOATING CONTROLS: Top Search Bar
        TopSearchBar(
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onProfileClick = onProfileClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        )

        // FLOATING CONTROLS: Bottom-Right Action Buttons
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Filter Button
            Surface(
                onClick = onFilterClick,
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier.size(48.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_sliders),
                        contentDescription = "Filter",
                        tint = PrimaryTeal,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            // Compass / My Location Button
            Surface(
                onClick = onLocationClick,
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier.size(48.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_compass),
                        contentDescription = "Compass / Location",
                        tint = PrimaryTeal,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }

        // LAYER 3: Bottom Navigation Bar Stacked at the Foreground
        BottomNavigationBar(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

/**
 * Floating Search Bar at the top of the screen.
 */
@Composable
private fun TopSearchBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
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
            // Light green indicator dot on the left
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFA5E39D)),
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Search input field
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search",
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
                model = "https://i.pravatar.cc/150?img=47",
                contentDescription = "Profile Avatar",
                fallback = painterResource(id = R.drawable.login_image),
                error = painterResource(id = R.drawable.login_image),
                contentScale = ContentScale.Crop,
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
fun HomeScreenPreview() {
    HomeScreen()
}
