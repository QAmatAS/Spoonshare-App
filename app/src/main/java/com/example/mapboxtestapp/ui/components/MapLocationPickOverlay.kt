package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.data.remote.PlaceResult
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

private const val SEARCH_MIN_LENGTH = 3
private const val SEARCH_DEBOUNCE_MS = 450L

@Composable
fun MapLocationPickOverlay(
    latitude: Double?,
    longitude: Double?,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    searchPlaces: suspend (String) -> List<PlaceResult>,
    onPlaceSelected: (PlaceResult) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current

    var query by remember { mutableStateOf("") }
    var pickedQuery by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<PlaceResult>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(query) {
        val trimmed = query.trim()
        if (trimmed == pickedQuery || trimmed.length < SEARCH_MIN_LENGTH) {
            results = emptyList()
            searchMessage = null
            isSearching = false
            return@LaunchedEffect
        }

        delay(SEARCH_DEBOUNCE_MS)
        isSearching = true
        searchMessage = null

        try {
            val found = searchPlaces(trimmed)
            results = found
            searchMessage = if (found.isEmpty()) "Tempat tidak ditemukan. Coba kata kunci lain." else null
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            results = emptyList()
            searchMessage = "Pencarian gagal. Periksa koneksi internet lalu coba lagi."
        } finally {
            isSearching = false
        }
    }

    val showResults = results.isNotEmpty() || searchMessage != null || isSearching

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth(),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 8.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_search),
                        contentDescription = "Cari tempat",
                        tint = Color(0xFF757575),
                        modifier = Modifier.size(22.dp),
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Cari tempat atau alamat",
                                color = Color.Gray,
                                fontSize = 16.sp,
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(color = TextDark, fontSize = 16.sp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    if (query.isNotEmpty()) {
                        Text(
                            text = "✕",
                            fontSize = 16.sp,
                            color = Color(0xFF757575),
                            modifier = Modifier
                                .clickable {
                                    query = ""
                                    pickedQuery = ""
                                }
                                .padding(start = 10.dp, top = 8.dp, bottom = 8.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (showResults) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 8.dp,
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        if (isSearching) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = PrimaryTeal,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(text = "Mencari…", fontSize = 13.sp, color = Color(0xFF5F6B6A))
                            }
                        }

                        searchMessage?.let { message ->
                            Text(
                                text = message,
                                fontSize = 13.sp,
                                color = Color(0xFF5F6B6A),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            )
                        }

                        results.forEachIndexed { index, place ->
                            if (index > 0) {
                                HorizontalDivider(color = Color(0xFFEDF0F0))
                            }
                            PlaceResultRow(
                                place = place,
                                onClick = {
                                    pickedQuery = place.name.trim()
                                    query = place.name
                                    results = emptyList()
                                    searchMessage = null
                                    focusManager.clearFocus()
                                    onPlaceSelected(place)
                                },
                            )
                        }
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 8.dp,
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Text(
                            text = "Pilih Titik Lokasi",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Cari tempat di atas, atau geser dan perbesar peta sampai ujung pin tepat di tempat makanan.",
                            fontSize = 13.sp,
                            color = Color(0xFF5F6B6A),
                        )
                    }
                }
            }
        }

        Image(
            painter = painterResource(id = R.drawable.pin_pick),
            contentDescription = "Titik lokasi",
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-28).dp)
                .size(width = 48.dp, height = 58.dp),
        )

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = Color.White,
            shadowElevation = 16.dp,
        ) {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = if (latitude != null && longitude != null) {
                        "Titik terpilih: ${formatCoordinate(latitude)}, ${formatCoordinate(longitude)}"
                    } else {
                        "Menunggu peta…"
                    },
                    fontSize = 13.sp,
                    color = Color(0xFF5F6B6A),
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(text = "Batal", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onConfirm,
                        enabled = latitude != null && longitude != null,
                        modifier = Modifier
                            .weight(2f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryTeal,
                            contentColor = Color.White,
                        ),
                    ) {
                        Text(
                            text = "Pilih lokasi ini",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceResultRow(
    place: PlaceResult,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(
            text = place.name,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (place.address.isNotBlank()) {
            Text(
                text = place.address,
                fontSize = 12.sp,
                color = Color(0xFF5F6B6A),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
