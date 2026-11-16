package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState

/**
 * Dedicated Mapbox map component separated from screen layouts.
 * Can be stacked as a background layer in screen composables.
 *
 * @param modifier Custom modifier for the map view.
 * @param latitude Center latitude (default set to Malang, East Java: -7.978).
 * @param longitude Center longitude (default set to Malang, East Java: 112.634).
 * @param zoomLevel Initial camera zoom level.
 */
@Composable
fun MapBoxView(
    modifier: Modifier = Modifier,
    latitude: Double = -7.978,
    longitude: Double = 112.634,
    zoomLevel: Double = 14.0,
) {
    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            center(Point.fromLngLat(longitude, latitude))
            zoom(zoomLevel)
            pitch(0.0)
        }
    }

    MapboxMap(
        modifier = modifier.fillMaxSize(),
        mapViewportState = mapViewportState,
    )
}
