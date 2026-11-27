package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.MapboxMapScope
import com.mapbox.maps.extension.compose.animation.viewport.MapViewportState
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState

/**
 * Dedicated Mapbox map component separated from screen layouts.
 * Can be stacked as a background layer in screen composables.
 *
 * The built-in compass and scale bar ornaments are disabled because the app
 * provides its own floating compass button (see [HomeFloatingActions]); the
 * Mapbox logo and attribution stay visible.
 *
 * @param modifier Custom modifier for the map view.
 * @param latitude Center latitude (default set to Malang, East Java: -7.978).
 * @param longitude Center longitude (default set to Malang, East Java: 112.634).
 * @param zoomLevel Initial camera zoom level.
 * @param mapViewportState Hoisted viewport state, letting the caller drive the
 *   camera (e.g. reset north from a custom compass button). Defaults to a new
 *   state centered on [latitude]/[longitude].
 * @param content Map annotations (pins, callouts, ...) drawn above the map, e.g.
 *   [FoodMapPins].
 */
@Composable
fun MapBoxView(
    modifier: Modifier = Modifier,
    latitude: Double = -7.978,
    longitude: Double = 112.634,
    zoomLevel: Double = 14.0,
    mapViewportState: MapViewportState = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(longitude, latitude))
            zoom(zoomLevel)
            pitch(0.0)
        }
    },
    content: @Composable MapboxMapScope.() -> Unit = {},
) {
    MapboxMap(
        modifier = modifier.fillMaxSize(),
        mapViewportState = mapViewportState,
        // Empty slots = no built-in compass / scale bar drawn over the map.
        compass = {},
        scaleBar = {},
        content = content,
    )
}
