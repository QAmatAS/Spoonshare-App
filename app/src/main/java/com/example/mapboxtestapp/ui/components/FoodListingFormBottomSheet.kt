package com.example.mapboxtestapp.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Bottom sheet for submitting a new food contribution listing ("Kontribusi makanan").
 *
 * Provides a form containing photo selection, title, description, category dropdown,
 * portion count, and submission actions matching the app UI layout.
 *
 * @param expanded Whether the bottom sheet is currently expanded on screen.
 * @param onExpandedChange Callback when sheet expansion changes via drag or close.
 * @param modifier Custom modifier for the bottom sheet container.
 * @param onSubmit Callback triggered when the user clicks the submission button.
 */
@Composable
fun FoodListingFormBottomSheet(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onSubmit: (name: String, description: String, category: String, portion: String) -> Unit = { _, _, _, _ -> },
) {
    val density = LocalDensity.current
    val peekHeightPx = with(density) { PEEK_HEIGHT_DP.dp.toPx() }

    var isDragging by remember { mutableStateOf(false) }
    var currentDragPx by remember { mutableFloatStateOf(0f) }
    var sheetHeightPx by remember { mutableFloatStateOf(0f) }

    val maxDragPx = (sheetHeightPx - peekHeightPx).coerceAtLeast(0f)
    val targetOffsetPx = if (expanded) 0f else maxDragPx

    val animatedOffsetPx by animateFloatAsState(
        targetValue = targetOffsetPx,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "FormSheetOffsetAnimation",
    )

    val effectiveOffsetPx = if (isDragging) currentDragPx else animatedOffsetPx

    var foodPhotoName by remember { mutableStateOf("food_8821_1.jpg • 1 foto dari data donasi") }
    var foodName by remember { mutableStateOf("Nasi Kotak Ayam Bakar (5 Porsi)") }
    var foodDescription by remember { mutableStateOf("Sisa acara ulang tahun keluarga, kondisi masih hangat dan higienis.") }
    var selectedCategory by remember { mutableStateOf("Makanan Berat") }
    var portionCount by remember { mutableStateOf("5 porsi") }
    var isCategoryDropdownExpanded by remember { mutableStateOf(false) }

    val categoryOptions = listOf(
        "Makanan Berat",
        "Makanan Ringan",
        "Minuman",
        "Bahan Makanan",
        "Buah & Sayur",
        "Lainnya",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { sheetHeightPx = it.height.toFloat() }
            .offset { IntOffset(0, effectiveOffsetPx.toInt()) },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = Color.White,
        shadowElevation = 12.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            // Header zone with drag handle gesture
            BottomSheetHeader(
                title = "Kontribusi makanan",
                subtitle = "Bagikan makanan layak konsumsi untuk sesama.",
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(expanded, maxDragPx) {
                        detectVerticalDragGestures(
                            onDragStart = {
                                isDragging = true
                                currentDragPx = if (expanded) 0f else maxDragPx
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                currentDragPx = (currentDragPx + dragAmount).coerceIn(0f, maxDragPx)
                            },
                            onDragEnd = {
                                isDragging = false
                                onExpandedChange(currentDragPx < maxDragPx / 2f)
                            },
                            onDragCancel = {
                                isDragging = false
                                onExpandedChange(currentDragPx < maxDragPx / 2f)
                            },
                        )
                    },
            )

            // Form content inside vertical scroll
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 12.dp),
            ) {
                Text(
                    text = "Detail makanan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Foto makanan Picker
                PhotoPickerBox(
                    photoName = foodPhotoName,
                    onAddPhotoClick = {
                        // Demo toggle/picker action
                        foodPhotoName = "food_photo_uploaded.jpg • 1 foto dipilih"
                    },
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Nama makanan *
                FormFieldInput(
                    label = "Nama makanan *",
                    value = foodName,
                    onValueChange = { foodName = it },
                    placeholder = "Masukkan nama makanan",
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Deskripsi *
                FormFieldInput(
                    label = "Deskripsi *",
                    value = foodDescription,
                    onValueChange = { foodDescription = it },
                    placeholder = "Tuliskan deskripsi makanan...",
                    singleLine = false,
                    minLines = 3,
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Category & Portion Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Kategori *
                    Box(modifier = Modifier.weight(1f)) {
                        FormFieldInput(
                            label = "Kategori *",
                            value = selectedCategory,
                            onValueChange = {},
                            onClick = { isCategoryDropdownExpanded = true },
                            trailingIcon = {
                                Icon(
                                    painter = rememberArrowDownPainter(Color.Black),
                                    contentDescription = "Pilih kategori",
                                    tint = Color.Black,
                                )
                            },
                        )

                        DropdownMenu(
                            expanded = isCategoryDropdownExpanded,
                            onDismissRequest = { isCategoryDropdownExpanded = false },
                        ) {
                            categoryOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(text = option, fontSize = 14.sp) },
                                    onClick = {
                                        selectedCategory = option
                                        isCategoryDropdownExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    // Jumlah porsi *
                    FormFieldInput(
                        label = "Jumlah porsi *",
                        value = portionCount,
                        onValueChange = { portionCount = it },
                        placeholder = "e.g. 5 porsi",
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Footer subtext
                Text(
                    text = "* Wajib diisi  •  Gulir untuk detail lokasi",
                    fontSize = 12.sp,
                    color = Color(0xFF757575),
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Submit Button
                Button(
                    onClick = {
                        onSubmit(foodName, foodDescription, selectedCategory, portionCount)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryTeal,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text(
                        text = "Lanjutkan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

/** Photo Picker Container component matching design layout */
@Composable
private fun PhotoPickerBox(
    photoName: String,
    onAddPhotoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = "Foto makanan",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Surface(
            onClick = onAddPhotoClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFFAFAFA),
            border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "+",
                        color = PrimaryTeal,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "Tambah / ganti foto",
                        color = PrimaryTeal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = photoName,
                    color = Color(0xFF757575),
                    fontSize = 12.sp,
                )
            }
        }
    }
}

/** Reusable Outlined Input Field for the form */
@Composable
private fun FormFieldInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    trailingIcon: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark,
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (onClick != null) Modifier.clickable { onClick() } else Modifier,
                ),
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = if (singleLine) 12.dp else 10.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty() && placeholder.isNotEmpty()) {
                    Text(
                        text = placeholder,
                        color = Color(0xFF9E9E9E),
                        fontSize = 14.sp,
                    )
                }

                if (onClick != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = value.ifEmpty { placeholder },
                            color = if (value.isNotEmpty()) TextDark else Color(0xFF9E9E9E),
                            fontSize = 14.sp,
                        )
                        trailingIcon?.invoke()
                    }
                } else {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        minLines = minLines,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = TextDark,
                            fontSize = 14.sp,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

private const val PEEK_HEIGHT_DP = 140

@Composable
private fun rememberArrowDownPainter(tint: Color): VectorPainter {
    val imageVector = remember(tint) {
        ImageVector.Builder(
            name = "ArrowDown",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(
            pathData = addPathNodes("M7 10 L12 15 L17 10 Z"),
            fill = SolidColor(tint),
        ).build()
    }
    return rememberVectorPainter(imageVector)
}

@Preview(showBackground = true)
@Composable
fun FoodListingFormBottomSheetPreview() {
    FoodListingFormBottomSheet(
        expanded = true,
        onExpandedChange = {},
    )
}
