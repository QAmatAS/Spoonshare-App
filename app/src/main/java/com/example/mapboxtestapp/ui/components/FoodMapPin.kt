package com.example.mapboxtestapp.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.data.model.FoodItem
import com.google.gson.JsonPrimitive
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotationGroup
import com.mapbox.maps.extension.style.layers.properties.generated.IconAnchor
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions

private const val PIN_WIDTH_DP = 48f
private const val PIN_HEIGHT_DP = 58f

private const val SELECTED_PIN_SCALE = 1.3

@Composable
fun FoodMapPins(
    foodItems: List<FoodItem>,
    selectedFoodId: String?,
    onPinClick: (FoodItem) -> Unit,
) {
    val context = LocalContext.current

    val pinBitmaps = remember(context) {
        FoodKind.values().associateWith { kind -> pinBitmap(context, pinDrawableOf(kind)) }
    }

    val annotations = remember(foodItems, selectedFoodId, pinBitmaps) {
        foodItems.mapNotNull { item ->
            val latitude = item.latitude ?: return@mapNotNull null
            val longitude = item.longitude ?: return@mapNotNull null
            val bitmap = pinBitmaps.getValue(foodKindOf(item.category))

            PointAnnotationOptions()
                .withPoint(Point.fromLngLat(longitude, latitude))
                .withIconImage(bitmap)
                .withIconAnchor(IconAnchor.BOTTOM)
                .withIconSize(if (item.id == selectedFoodId) SELECTED_PIN_SCALE else 1.0)
                .withData(JsonPrimitive(item.id))
        }
    }

    PointAnnotationGroup(annotations = annotations) {
        iconAllowOverlap = true
        iconIgnorePlacement = true

        interactionsState.onClicked { annotation ->
            val id = annotation.getData()?.asString
            foodItems.firstOrNull { it.id == id }?.let(onPinClick)
            true
        }
    }
}

@DrawableRes
private fun pinDrawableOf(kind: FoodKind): Int = when (kind) {
    FoodKind.MEAL -> R.drawable.pin_meal
    FoodKind.SNACK -> R.drawable.pin_snack
    FoodKind.BAKERY -> R.drawable.pin_bakery
    FoodKind.FRESH -> R.drawable.pin_fresh
    FoodKind.DRINK -> R.drawable.pin_drink
    FoodKind.OTHER -> R.drawable.pin_other
}

private fun pinBitmap(context: Context, @DrawableRes drawableRes: Int): Bitmap {
    val drawable = requireNotNull(ContextCompat.getDrawable(context, drawableRes)) {
        "Pin drawable $drawableRes not found"
    }
    val density = context.resources.displayMetrics.density
    val width = (PIN_WIDTH_DP * density).toInt().coerceAtLeast(1)
    val height = (PIN_HEIGHT_DP * density).toInt().coerceAtLeast(1)

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    drawable.setBounds(0, 0, width, height)
    drawable.draw(Canvas(bitmap))
    return bitmap
}
