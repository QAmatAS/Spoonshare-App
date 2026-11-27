package com.example.mapboxtestapp.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The pin colour and placeholder illustration are chosen from the free-form category text. */
class FoodKindTest {

    @Test
    fun drinksAreRecognisedWhateverTheCase() {
        assertEquals(FoodKind.DRINK, foodKindOf("Minuman"))
        assertEquals(FoodKind.DRINK, foodKindOf("minuman dingin"))
    }

    @Test
    fun bakeryFreshAndSnackCategories() {
        assertEquals(FoodKind.BAKERY, foodKindOf("Bakery"))
        assertEquals(FoodKind.BAKERY, foodKindOf("Roti & Kue"))
        assertEquals(FoodKind.FRESH, foodKindOf("Buah & Sayur"))
        assertEquals(FoodKind.SNACK, foodKindOf("Makanan Ringan"))
    }

    @Test
    fun everythingElseFallsBackToMeal() {
        assertEquals(FoodKind.MEAL, foodKindOf("Makanan Berat"))
        assertEquals(FoodKind.MEAL, foodKindOf(""))
    }

    @Test
    fun everyFormCategoryHasItsOwnPinGroup() {
        assertEquals(FoodKind.FRESH, foodKindOf("Bahan Makanan"))
        assertEquals(FoodKind.OTHER, foodKindOf("Lainnya"))
    }

    @Test
    fun greetingTrackerShowsOncePerAccountUntilReset() {
        GreetingTracker.reset()
        assertNull(GreetingTracker.greetedKey)

        GreetingTracker.greetedKey = "a@example.com"
        assertEquals("a@example.com", GreetingTracker.greetedKey)

        GreetingTracker.reset()
        assertNull(GreetingTracker.greetedKey)
    }
}
