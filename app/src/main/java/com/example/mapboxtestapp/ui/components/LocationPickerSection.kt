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
    var locationHint by remember { mutableStateOf<String?>(null) }

    fun fillFromCurrentLocation() {
        if (isLocating || !CurrentLocationProvider.hasPermission(context)) return

        scope.launch {
            isLocating = true
            locationError = null
            locationHint = null

            val location = runCatching {
                CurrentLocationProvider.getCurrentLocation(context)
            }.getOrNull()

            isLocating = false

            if (location == null) {
                locationError = "Lokasi saat ini tidak tersedia. Pastikan GPS aktif lalu coba lagi."
            } else {
                onLatitudeChange(formatCoordinate(location.latitude))
                onLongitudeChange(formatCoordinate(location.longitude))
                if (!CurrentLocationProvider.hasFinePermission(context)) {
                    locationHint = "Izin lokasi perkiraan aktif, jadi titik bisa meleset beberapa ratus meter. " +
                        "Gunakan \"Pilih di peta\" untuk menggeser pin ke tempat yang tepat."
                }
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

        locationHint?.let { message ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                fontSize = 12.sp,
                color = Color(0xFF9A6700),
            )
        }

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

internal fun formatCoordinate(value: Double): String =
    String.format(Locale.US, "%.6f", value)

private fun parseCoordinate(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

data class PickedLocation(val latitude: Double, val longitude: Double)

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
