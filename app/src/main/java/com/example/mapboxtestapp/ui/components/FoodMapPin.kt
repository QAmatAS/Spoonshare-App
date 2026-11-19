package com.example.mapboxtestapp.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.data.model.FoodItem
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.mapbox.geojson.Point
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.extension.compose.annotation.Marker

/**
 * Map pin for a food listing.
 *
 * Must be composed inside the content slot of `MapboxMap` (see [MapBoxView]).
 * Listings without coordinates render nothing, so it is safe to call for every
 * item of a mixed list.
 *
 * @param foodItem Listing placed on the map.
 * @param onClick Callback when the pin is tapped.
 */
@OptIn(MapboxExperimental::class)
@Composable
fun FoodMapPin(
    foodItem: FoodItem,
    onClick: () -> Unit = {},
) {
    val latitude = foodItem.latitude ?: return
    val longitude = foodItem.longitude ?: return

    Marker(
        text = foodItem.title,
        point = Point.fromLngLat(longitude, latitude),
        color = PrimaryTeal,
        innerColor = Color.White,
        onClick = onClick,
    )
}
