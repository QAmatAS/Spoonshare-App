package com.example.mapboxtestapp.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.mapboxtestapp.R
import java.util.Locale

/**
 * Visual group of a listing, derived from its free-form category text.
 *
 * It only drives looks (map pin colour + glyph, placeholder illustration); it never
 * changes what is stored or sent to the backend.
 */
enum class FoodKind(
    val label: String,
    @DrawableRes val placeholder: Int,
    @DrawableRes val glyph: Int,
    val color: Color,
) {
    MEAL("Makanan berat", R.drawable.ph_meal, R.drawable.ic_pin_meal, Color(0xFFF2762E)),
    SNACK("Camilan", R.drawable.ph_snack, R.drawable.ic_pin_snack, Color(0xFFE3A008)),
    BAKERY("Roti & kue", R.drawable.ph_bakery, R.drawable.ic_pin_bakery, Color(0xFFE5547E)),
    FRESH("Buah, sayur & bahan", R.drawable.ph_fresh, R.drawable.ic_pin_fresh, Color(0xFF3DAA5C)),
    DRINK("Minuman", R.drawable.ph_drink, R.drawable.ic_pin_drink, Color(0xFF2F8FE0)),
    OTHER("Lainnya", R.drawable.ph_meal, R.drawable.ic_pin_other, Color(0xFF6B7A90)),
}

/**
 * Maps the category text of a listing to a [FoodKind]. The seven categories of the donation
 * form map one to one onto the pin groups:
 * Makanan Berat -> MEAL, Makanan Ringan -> SNACK, Minuman -> DRINK, Bakery -> BAKERY,
 * Buah & Sayur and Bahan Makanan -> FRESH, Lainnya -> OTHER.
 * Older or free-form text still falls back to MEAL.
 */
fun foodKindOf(category: String): FoodKind {
    val text = category.lowercase(Locale.ROOT)
    return when {
        "minum" in text -> FoodKind.DRINK
        "bakery" in text || "roti" in text || "kue" in text -> FoodKind.BAKERY
        "buah" in text || "sayur" in text || "bahan" in text -> FoodKind.FRESH
        "ringan" in text || "snack" in text -> FoodKind.SNACK
        "lain" in text -> FoodKind.OTHER
        else -> FoodKind.MEAL
    }
}

/**
 * Listing photo. While the photo loads, when it fails, or when the listing has none, a
 * category illustration is shown instead of an empty grey box.
 */
@Composable
fun FoodPhoto(
    imageUrl: String?,
    category: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val placeholder = painterResource(id = foodKindOf(category).placeholder)

    if (imageUrl.isNullOrEmpty()) {
        Image(
            painter = placeholder,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier,
        )
    } else {
        AsyncImage(
            model = imageUrl,
            contentDescription = contentDescription,
            placeholder = placeholder,
            error = placeholder,
            contentScale = contentScale,
            modifier = modifier,
        )
    }
}
