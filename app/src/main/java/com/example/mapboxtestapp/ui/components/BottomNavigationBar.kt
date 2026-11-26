package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.ui.theme.PrimaryTeal

/**
 * Layer 3: Dedicated Bottom Navigation Bar component stacked at the foreground of HomeScreen.
 *
 * Contributors see Explore / Donations / Contribute / Join. Admins see only
 * Explore / Donations / NGO.
 *
 * @param isAdmin Whether the signed-in user has the admin role.
 */
@Composable
fun BottomNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isAdmin: Boolean = false,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 16.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomNavItem(
                iconRes = R.drawable.ic_explore,
                label = "Explore",
                isSelected = selectedTab == 0,
                onClick = { onTabSelected(0) },
            )

            BottomNavItem(
                iconRes = R.drawable.ic_donations,
                label = "Donations",
                isSelected = selectedTab == 1,
                onClick = { onTabSelected(1) },
            )

            if (isAdmin) {
                BottomNavItem(
                    iconRes = R.drawable.ic_contribute,
                    label = "NGO",
                    isSelected = selectedTab == ADMIN_NGO_TAB,
                    onClick = { onTabSelected(ADMIN_NGO_TAB) },
                )
            } else {
                BottomNavItem(
                    iconRes = R.drawable.ic_contribute,
                    label = "Contribute",
                    isSelected = selectedTab == 2,
                    onClick = { onTabSelected(2) },
                )

                BottomNavItem(
                    iconRes = R.drawable.ic_contribute,
                    label = "Join",
                    isSelected = selectedTab == 3,
                    onClick = { onTabSelected(3) },
                )
            }
        }
    }
}

/** Tab index used only by the admin navigation (Explore / Donations / NGO). */
const val ADMIN_NGO_TAB = 4

@Composable
private fun BottomNavItem(
    iconRes: Int,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val activeColor = PrimaryTeal
    val inactiveColor = PrimaryTeal.copy(alpha = 0.6f)
    val itemColor = if (isSelected) activeColor else inactiveColor

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = itemColor,
            modifier = Modifier.size(24.dp),
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            color = itemColor,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}
