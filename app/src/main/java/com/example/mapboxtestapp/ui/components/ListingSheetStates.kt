package com.example.mapboxtestapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.ui.theme.PrimaryTeal

/** Spinner shown inside a listing sheet while the feed request is in flight. */
@Composable
fun SheetLoadingState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = PrimaryTeal)
    }
}

/** Error message + retry shown inside a listing sheet when the request fails. */
@Composable
fun SheetErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            fontSize = 14.sp,
            color = Color(0xFF757575),
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryTeal,
                contentColor = Color.White,
            ),
        ) {
            Text(text = "Coba lagi", fontSize = 14.sp)
        }
    }
}

/**
 * Shown when the client-side search matches none of the already-loaded listings.
 *
 * @param query Search text typed by the user.
 */
@Composable
fun SheetEmptySearchState(
    query: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Tidak ada listing yang cocok dengan \"${query.trim()}\"",
            fontSize = 14.sp,
            color = Color(0xFF757575),
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Coba kata kunci lain, misalnya nama makanan atau lokasi.",
            fontSize = 12.sp,
            color = Color(0xFF9E9E9E),
            textAlign = TextAlign.Center,
        )
    }
}
