package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.R
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Drawn above the home map while the user chooses a donation location: a pin fixed at the
 * centre of the screen, a hint bar on top and a confirm bar at the bottom.
 *
 * The map underneath stays fully interactive (drag, pinch); whatever lies under the tip of
 * the pin when "Pilih lokasi ini" is tapped becomes the location. The overlay itself only
 * draws and reports taps: reading the map centre is up to the caller ([onConfirm]).
 *
 * @param latitude Latitude of the map centre right now, shown live (null until the map reports it).
 * @param longitude Longitude of the map centre right now.
 * @param onConfirm Called when the user accepts the point under the pin.
 * @param onCancel Called when the user leaves without choosing.
 */
@Composable
fun MapLocationPickOverlay(
    latitude: Double?,
    longitude: Double?,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Hint bar.
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxWidth(),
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
                    text = "Geser dan perbesar peta sampai ujung pin tepat di tempat makanan.",
                    fontSize = 13.sp,
                    color = Color(0xFF5F6B6A),
                )
            }
        }

        // The tip of the pin (bottom of the drawable) sits exactly on the screen centre.
        Image(
            painter = painterResource(id = R.drawable.pin_pick),
            contentDescription = "Titik lokasi",
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-28).dp)
                .size(width = 48.dp, height = 58.dp),
        )

        // Confirm bar.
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
