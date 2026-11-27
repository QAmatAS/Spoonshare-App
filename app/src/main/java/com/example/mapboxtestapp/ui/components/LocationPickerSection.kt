package com.example.mapboxtestapp.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.data.location.CurrentLocationProvider
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Location section of a form: editable latitude/longitude fields plus a button that
 * fills them from the device's current GPS/network fix.
 *
 * The coordinate values stay hoisted with the caller so they can be validated and
 * submitted with the rest of the form. GPS permission handling and progress/error
 * state live inside this component.
 *
 * @param latitude Current latitude text.
 * @param longitude Current longitude text.
 * @param onLatitudeChange Callback when the latitude text changes.
 * @param onLongitudeChange Callback when the longitude text changes.
 * @param modifier Custom modifier for the section container.
 * @param onPickOnMap When set, a "Pilih di peta" button is shown. It is called with the
 *   coordinates currently typed in (null when they are not valid numbers yet) and should
 *   let the user choose the point on the map; the result comes back through
 *   [onLatitudeChange] / [onLongitudeChange] like any other edit.
 */
@Composable
fun LocationPickerSection(
    latitude: String,
    longitude: String,
    onLatitudeChange: (String) -> Unit,
    onLongitudeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onPickOnMap: ((Double?, Double?) -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLocating by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<String?>(null) }

    /** Fills the coordinate fields from the device's current GPS/network fix. */
    fun fillFromCurrentLocation() {
        if (isLocating || !CurrentLocationProvider.hasPermission(context)) return

        scope.launch {
            isLocating = true
            locationError = null

            val location = runCatching {
                CurrentLocationProvider.getCurrentLocation(context)
            }.getOrNull()

            isLocating = false

            if (location == null) {
                locationError = "Lokasi saat ini tidak tersedia. Pastikan GPS aktif lalu coba lagi."
            } else {
                onLatitudeChange(formatCoordinate(location.latitude))
                onLongitudeChange(formatCoordinate(location.longitude))
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (granted) {
            fillFromCurrentLocation()
        } else {
            locationError = "Izin lokasi ditolak. Kamu tetap bisa mengetik koordinat atau memilih titik di peta."
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = "Titik lokasi *",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FormFieldInput(
                label = "Latitude",
                value = latitude,
                onValueChange = { onLatitudeChange(filterCoordinateInput(it)) },
                placeholder = "-7.978000",
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )

            FormFieldInput(
                label = "Longitude",
                value = longitude,
                onValueChange = { onLongitudeChange(filterCoordinateInput(it)) },
                placeholder = "112.634000",
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = {
                    if (CurrentLocationProvider.hasPermission(context)) {
                        fillFromCurrentLocation()
                    } else {
                        locationError = null
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            )
                        )
                    }
                },
                enabled = !isLocating,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, PrimaryTeal),
            ) {
                Text(
                    text = if (isLocating) "Mengambil…" else "Lokasi saya",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryTeal,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            if (onPickOnMap != null) {
                OutlinedButton(
                    onClick = {
                        onPickOnMap(parseCoordinate(latitude), parseCoordinate(longitude))
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PrimaryTeal),
                ) {
                    Text(
                        text = "Pilih di peta",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryTeal,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (onPickOnMap != null) {
                "Isi manual, pakai lokasi GPS-mu, atau pilih langsung di peta."
            } else {
                "Koordinat dapat diisi manual atau diambil otomatis dari GPS."
            },
            fontSize = 12.sp,
            color = Color(0xFF757575),
        )

        locationError?.let { message ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                fontSize = 12.sp,
                color = Color(0xFFB3261E),
            )
        }
    }
}

/** Six decimal places (~0.1 m) is precise enough for a food pickup point. */
internal fun formatCoordinate(value: Double): String =
    String.format(Locale.US, "%.6f", value)

/** Parses a typed coordinate ("-7,95" and "-7.95" both work); null when it is not a number. */
private fun parseCoordinate(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

/** A point the user chose on the map, handed back to the form that asked for it. */
data class PickedLocation(val latitude: Double, val longitude: Double)

/** Keeps coordinate fields to characters a signed decimal number can contain. */
private fun filterCoordinateInput(input: String): String =
    input.filter { it.isDigit() || it == '-' || it == '.' || it == ',' }

@Preview(showBackground = true)
@Composable
fun LocationPickerSectionPreview() {
    var latitude by remember { mutableStateOf("-7.978000") }
    var longitude by remember { mutableStateOf("112.634000") }

    LocationPickerSection(
        latitude = latitude,
        longitude = longitude,
        onLatitudeChange = { latitude = it },
        onLongitudeChange = { longitude = it },
    )
}
