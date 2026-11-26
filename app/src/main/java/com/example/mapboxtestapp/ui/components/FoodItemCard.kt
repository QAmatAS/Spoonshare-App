package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.data.model.FoodTag
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Separate Card component for rendering individual food listings.
 *
 * @param foodItem Data model for the food item.
 * @param modifier Custom modifier for the card container.
 * @param onClick Callback when the card is clicked; `null` renders a non-interactive card.
 */
@Composable
fun FoodItemCard(
    foodItem: FoodItem,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    if (onClick == null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE8E8E8)),
        ) {
            FoodItemCardContent(foodItem = foodItem)
        }
    } else {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE8E8E8)),
        ) {
            FoodItemCardContent(foodItem = foodItem)
        }
    }
}

/** Body shared by the interactive and display-only variants of [FoodItemCard]. */
@Composable
private fun FoodItemCardContent(foodItem: FoodItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left Image Container
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF4F5F7)),
            contentAlignment = Alignment.Center,
        ) {
            if (!foodItem.imageUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = foodItem.imageUrl,
                    contentDescription = foodItem.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.ic_image_placeholder),
                    contentDescription = "Image Placeholder",
                    tint = Color(0xFFB0BEC5),
                    modifier = Modifier.size(30.dp),
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Right Content Column
        Column(
            modifier = Modifier.weight(1f),
        ) {
            // Row 1: Title & Portion Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = foodItem.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                Spacer(modifier = Modifier.width(8.dp))

                // Portion Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFE0F2F1))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = foodItem.portionText,
                        color = PrimaryTeal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Row 2: Category & Location
            Text(
                text = "${foodItem.category} • ${foodItem.location}",
                fontSize = 13.sp,
                color = Color(0xFF757575),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Row 3: Tags list (wraps so the verification chip never overflows the card)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                foodItem.tags.forEach { tag ->
                    FoodTagChip(tag = tag)
                }

                // Admin verification state, next to availability and dietary tags.
                foodItem.verificationTag?.let { tag ->
                    FoodTagChip(tag = tag)
                }

                if (foodItem.hasPendingSync) {
                    SyncStatusChip(isError = foodItem.isSyncFailed)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FoodItemCardPreview() {
    FoodItemCard(
        foodItem = FoodItem(
            id = "1",
            title = "Nasi Kotak Ayam Bakar (5 Porsi)",
            portionText = "5 porsi",
            category = "Makanan Berat",
            location = "Depan Pos Satpam Kompleks Asri",
            tags = listOf(
                FoodTag("Halal", isPrimary = true),
                FoodTag("Bebas Kacang", isPrimary = true),
                FoodTag("Tersedia", isPrimary = false),
            ),
            verificationStatus = "approved",
        )
    )
}
