package com.example.mapboxtestapp.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mapboxtestapp.data.repository.NewListingDraft
import com.example.mapboxtestapp.ui.theme.PrimaryTeal
import com.example.mapboxtestapp.ui.theme.TextDark

/**
 * Pre-filled values when the sheet is used to edit an existing listing.
 *
 * @property expiryHours remaining shelf life, reset by the owner on save.
 */
data class ListingFormSeed(
    val title: String,
    val description: String,
    val category: String,
    val portions: Int,
    val unit: String,
    val locationName: String,
    val address: String,
    val pickupNotes: String,
    val expiryHours: Int,
)

/**
 * Bottom sheet for submitting a new food contribution listing ("Kontribusi makanan").
 *
 * Collects everything `POST /api/foods` needs: photos, title, description, category,
 * portions + unit, pickup location, notes and how long the food stays good. The draft is
 * saved locally first (offline-friendly); [onSubmit] only forwards it to the ViewModel.
 *
 * The same sheet edits an existing listing by passing [seed] and
 * `showPhotoPicker = false` (photos are preserved by the repository).
 *
 * @param expanded Whether the bottom sheet is currently expanded on screen.
 * @param onExpandedChange Callback when sheet expansion changes via drag or close.
 * @param latitude / @param longitude Map centre used when the form has no geocoder.
 * @param modifier Custom modifier for the bottom sheet container.
 * @param seed Initial values for edit mode.
 * @param showPhotoPicker Whether the photo section is available (create only).
 * @param submitLabel Label of the primary button.
 * @param onSubmit Callback triggered when the validated form is submitted.
 */
@Composable
fun FoodListingFormBottomSheet(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    latitude: Double = -7.978,
    longitude: Double = 112.634,
    seed: ListingFormSeed? = null,
    showPhotoPicker: Boolean = true,
    submitLabel: String = "Lanjutkan",
    onSubmit: (NewListingDraft) -> Unit = {},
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

    var title by remember(seed) { mutableStateOf(seed?.title.orEmpty()) }
    var description by remember(seed) { mutableStateOf(seed?.description.orEmpty()) }
    var selectedCategory by remember(seed) {
        mutableStateOf(seed?.category ?: CATEGORIES.first())
    }
    var portions by remember(seed) { mutableStateOf((seed?.portions ?: 5).toString()) }
    var unit by remember(seed) { mutableStateOf(seed?.unit ?: UNITS.first()) }
    var locationName by remember(seed) { mutableStateOf(seed?.locationName.orEmpty()) }
    var address by remember(seed) { mutableStateOf(seed?.address.orEmpty()) }
    var pickupNotes by remember(seed) { mutableStateOf(seed?.pickupNotes.orEmpty()) }
    var expiryHours by remember(seed) { mutableStateOf((seed?.expiryHours ?: 24).toString()) }
    var photoUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var isCategoryDropdownExpanded by remember { mutableStateOf(false) }
    var isUnitDropdownExpanded by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(MAX_PHOTOS)
    ) { uris ->
        if (uris.isNotEmpty()) {
            photoUris = (photoUris + uris).distinct().take(MAX_PHOTOS)
        }
    }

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

                if (showPhotoPicker) {
                    PhotoPickerBox(
                        photoCount = photoUris.size,
                        onAddPhotoClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onClearPhotos = { photoUris = emptyList() },
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                }

                FormFieldInput(
                    label = "Nama makanan *",
                    value = title,
                    onValueChange = { title = it; validationError = null },
                    placeholder = "Masukkan nama makanan",
                )

                Spacer(modifier = Modifier.height(14.dp))

                FormFieldInput(
                    label = "Deskripsi *",
                    value = description,
                    onValueChange = { description = it; validationError = null },
                    placeholder = "Tuliskan deskripsi makanan...",
                    singleLine = false,
                    minLines = 3,
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Category, portions and unit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(modifier = Modifier.weight(1.2f)) {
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
                            CATEGORIES.forEach { option ->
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

                    FormFieldInput(
                        label = "Jumlah *",
                        value = portions,
                        onValueChange = { input ->
                            portions = input.filter { it.isDigit() }.take(3)
                            validationError = null
                        },
                        placeholder = "5",
                        modifier = Modifier.weight(0.6f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )

                    Box(modifier = Modifier.weight(0.8f)) {
                        FormFieldInput(
                            label = "Satuan *",
                            value = unit,
                            onValueChange = {},
                            onClick = { isUnitDropdownExpanded = true },
                            trailingIcon = {
                                Icon(
                                    painter = rememberArrowDownPainter(Color.Black),
                                    contentDescription = "Pilih satuan",
                                    tint = Color.Black,
                                )
                            },
                        )

                        DropdownMenu(
                            expanded = isUnitDropdownExpanded,
                            onDismissRequest = { isUnitDropdownExpanded = false },
                        ) {
                            UNITS.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(text = option, fontSize = 14.sp) },
                                    onClick = {
                                        unit = option
                                        isUnitDropdownExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                FormFieldInput(
                    label = "Nama lokasi *",
                    value = locationName,
                    onValueChange = { locationName = it; validationError = null },
                    placeholder = "e.g. Kantin Pusat UB",
                )

                Spacer(modifier = Modifier.height(14.dp))

                FormFieldInput(
                    label = "Alamat",
                    value = address,
                    onValueChange = { address = it },
                    placeholder = "Jl. Veteran, Lowokwaru, Malang",
                )

                Spacer(modifier = Modifier.height(14.dp))

                FormFieldInput(
                    label = "Petunjuk pengambilan",
                    value = pickupNotes,
                    onValueChange = { pickupNotes = it },
                    placeholder = "e.g. Ambil di meja satpam",
                    singleLine = false,
                    minLines = 2,
                )

                Spacer(modifier = Modifier.height(14.dp))

                FormFieldInput(
                    label = "Layak dikonsumsi (jam) *",
                    value = expiryHours,
                    onValueChange = { input ->
                        expiryHours = input.filter { it.isDigit() }.take(3)
                        validationError = null
                    },
                    placeholder = "24",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "* Wajib diisi  •  Lokasi memakai titik tengah peta saat ini",
                    fontSize = 12.sp,
                    color = Color(0xFF757575),
                )

                validationError?.let { error ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = error,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFB3261E),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val draft = buildDraft(
                            title = title,
                            description = description,
                            category = selectedCategory,
                            portions = portions,
                            unit = unit,
                            locationName = locationName,
                            address = address,
                            pickupNotes = pickupNotes,
                            expiryHours = expiryHours,
                            latitude = latitude,
                            longitude = longitude,
                            photoUris = photoUris,
                        )

                        validationError = draft.second
                        draft.first?.let(onSubmit)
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
                        text = submitLabel,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

/**
 * Validates the form and converts it into a [NewListingDraft].
 *
 * @return the draft (or `null`) plus the validation message to show.
 */
private fun buildDraft(
    title: String,
    description: String,
    category: String,
    portions: String,
    unit: String,
    locationName: String,
    address: String,
    pickupNotes: String,
    expiryHours: String,
    latitude: Double,
    longitude: Double,
    photoUris: List<Uri>,
): Pair<NewListingDraft?, String?> {
    val portionCount = portions.toIntOrNull()
    val hours = expiryHours.toIntOrNull()

    val error = when {
        title.isBlank() -> "Nama makanan wajib diisi"
        description.isBlank() -> "Deskripsi wajib diisi"
        portionCount == null || portionCount < 1 -> "Jumlah porsi minimal 1"
        unit.isBlank() -> "Satuan wajib dipilih"
        locationName.isBlank() -> "Nama lokasi wajib diisi"
        hours == null || hours < 1 -> "Masa berlaku minimal 1 jam"
        else -> null
    }

    if (error != null) return null to error

    return NewListingDraft(
        title = title.trim(),
        description = description.trim(),
        category = category,
        portions = requireNotNull(portionCount),
        unit = unit,
        locationName = locationName.trim(),
        address = address.trim(),
        pickupNotes = pickupNotes.trim(),
        latitude = latitude,
        longitude = longitude,
        expiryHours = requireNotNull(hours),
        photoUris = photoUris,
    ) to null
}

/** Photo picker summary; the dashed "add" surface opens the system photo picker. */
@Composable
private fun PhotoPickerBox(
    photoCount: Int,
    onAddPhotoClick: () -> Unit,
    onClearPhotos: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = "Foto makanan (maks. $MAX_PHOTOS)",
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "+",
                        color = PrimaryTeal,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = if (photoCount == 0) "Tambah foto" else "Tambah foto lain",
                        color = PrimaryTeal,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (photoCount == 0) {
                            "Belum ada foto dipilih"
                        } else {
                            "$photoCount foto dipilih"
                        },
                        color = Color(0xFF757575),
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                    )

                    if (photoCount > 0) {
                        Text(
                            text = "Hapus semua",
                            color = Color(0xFFB3261E),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { onClearPhotos() },
                        )
                    }
                }
            }
        }
    }
}

/** Reusable outlined input field for the form. */
@Composable
private fun FormFieldInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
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
                if (value.isEmpty() && placeholder.isNotEmpty() && onClick == null) {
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
                        keyboardOptions = keyboardOptions,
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
private const val MAX_PHOTOS = 5

private val CATEGORIES = listOf(
    "Makanan Berat",
    "Makanan Ringan",
    "Minuman",
    "Bahan Makanan",
    "Buah & Sayur",
    "Bakery",
    "Lainnya",
)

private val UNITS = listOf("porsi", "kotak", "bungkus", "buah", "botol")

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
