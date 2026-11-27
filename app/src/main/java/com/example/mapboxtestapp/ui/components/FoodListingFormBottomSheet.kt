package com.example.mapboxtestapp.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorPainter
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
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
 * Bottom sheet for submitting a new food or drink donation ("Bagikan donasi"), or editing one.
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
 * @param latitude / @param longitude Initial coordinates shown in the form. Create mode
 *   seeds them from the map centre; edit mode seeds them from the existing listing. The
 *   user can change them manually or fill them from the GPS button.
 * @param modifier Custom modifier for the bottom sheet container.
 * @param seed Initial values for edit mode.
 * @param showPhotoPicker Whether the photo section is available (create only).
 * @param submitLabel Label of the primary button.
 * @param onSubmit Callback triggered when the validated form is submitted.
 * @param onInfoClick When set, the header shows a round "i" help button.
 * @param onPickOnMap When set, the location section offers "Pilih di peta". Called with the
 *   coordinates typed so far (null when not valid); the host lets the user choose a point on
 *   the map and returns it through [pickedLocation].
 * @param pickedLocation Point chosen on the map; copied into the coordinate fields once and
 *   then reported through [onPickedLocationConsumed].
 * @param onDirtyChange Reports whether the form holds changes that are not submitted yet, so
 *   the host can ask before the user leaves (Back, another tab). Reported as false again when
 *   the form leaves the screen.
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
    onInfoClick: (() -> Unit)? = null,
    onPickOnMap: ((Double?, Double?) -> Unit)? = null,
    pickedLocation: PickedLocation? = null,
    onPickedLocationConsumed: () -> Unit = {},
    onDirtyChange: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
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
    var latitudeText by remember(seed) { mutableStateOf(formatCoordinate(latitude)) }
    var longitudeText by remember(seed) { mutableStateOf(formatCoordinate(longitude)) }

    // Unsaved-changes tracking: compare every field with what the form started with.
    val startLatitudeText = remember(seed) { formatCoordinate(latitude) }
    val startLongitudeText = remember(seed) { formatCoordinate(longitude) }
    val isDirty = title != seed?.title.orEmpty() ||
        description != seed?.description.orEmpty() ||
        selectedCategory != (seed?.category ?: CATEGORIES.first()) ||
        portions != (seed?.portions ?: 5).toString() ||
        unit != (seed?.unit ?: UNITS.first()) ||
        locationName != seed?.locationName.orEmpty() ||
        address != seed?.address.orEmpty() ||
        pickupNotes != seed?.pickupNotes.orEmpty() ||
        expiryHours != (seed?.expiryHours ?: 24).toString() ||
        photoUris.isNotEmpty() ||
        latitudeText != startLatitudeText ||
        longitudeText != startLongitudeText

    LaunchedEffect(isDirty) { onDirtyChange(isDirty) }
    DisposableEffect(Unit) { onDispose { onDirtyChange(false) } }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(MAX_PHOTOS)
    ) { uris ->
        if (uris.isNotEmpty()) {
            photoUris = (photoUris + uris).distinct().take(MAX_PHOTOS)
        }
    }

    // Camera: the shot is written to a cache file through the app's FileProvider; the uri is
    // kept across a possible activity restart while the camera app is in front.
    var pendingCameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            photoUris = (photoUris + uri).distinct().take(MAX_PHOTOS)
        }
        pendingCameraUri = null
    }

    // A point chosen on the map arrives from the host: copy it into the fields once.
    LaunchedEffect(pickedLocation) {
        pickedLocation?.let { point ->
            latitudeText = formatCoordinate(point.latitude)
            longitudeText = formatCoordinate(point.longitude)
            validationError = null
            onPickedLocationConsumed()
        }
    }

    DraggableBottomSheet(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        title = if (seed == null) "Bagikan Donasi" else "Ubah Donasi",
        subtitle = if (seed == null) {
            "Bagikan makanan layak konsumsi."
        } else {
            "Perbarui detail donasimu."
        },
        onInfoClick = onInfoClick,
        modifier = modifier,
        shadowElevation = 12.dp,
        useImePadding = true,
    ) {
        // Form content inside vertical scroll
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 12.dp),
        ) {
                Text(
                    text = "Detail Makanan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                )

                Spacer(modifier = Modifier.height(4.dp))

                RequiredFieldNote()

                Spacer(modifier = Modifier.height(14.dp))

                if (showPhotoPicker) {
                    PhotoPickerBox(
                        photoCount = photoUris.size,
                        photoUris = photoUris,
                        onTakePhotoClick = {
                            if (photoUris.size >= MAX_PHOTOS) {
                                Toast.makeText(
                                    context,
                                    "Maksimal $MAX_PHOTOS foto.",
                                    Toast.LENGTH_SHORT,
                                ).show()
                            } else {
                                try {
                                    val uri = createCameraPhotoUri(context)
                                    pendingCameraUri = uri
                                    cameraLauncher.launch(uri)
                                } catch (error: Exception) {
                                    pendingCameraUri = null
                                    Toast.makeText(
                                        context,
                                        "Kamera tidak dapat dibuka. Coba pilih dari galeri.",
                                        Toast.LENGTH_LONG,
                                    ).show()
                                }
                            }
                        },
                        onAddPhotoClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onClearPhotos = { photoUris = emptyList() },
                        maxPhotos = MAX_PHOTOS,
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
                                    // Same colour as the pin of that category on the map.
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(foodKindOf(option).color),
                                        )
                                    },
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
                    placeholder = "Contoh: Kantin Pusat UB",
                )

                Spacer(modifier = Modifier.height(14.dp))

                FormFieldInput(
                    label = "Alamat",
                    value = address,
                    onValueChange = { address = it },
                    placeholder = "Jl. Veteran, Lowokwaru, Malang",
                )

                Spacer(modifier = Modifier.height(14.dp))

                LocationPickerSection(
                    latitude = latitudeText,
                    longitude = longitudeText,
                    onLatitudeChange = {
                        latitudeText = it
                        validationError = null
                    },
                    onLongitudeChange = {
                        longitudeText = it
                        validationError = null
                    },
                    onPickOnMap = onPickOnMap,
                )

                Spacer(modifier = Modifier.height(14.dp))

                FormFieldInput(
                    label = "Petunjuk pengambilan",
                    value = pickupNotes,
                    onValueChange = { pickupNotes = it },
                    placeholder = "Contoh: Ambil di meja satpam",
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
                    text = "Setelah waktu ini habis, donasi otomatis tidak tampil lagi di peta.",
                    fontSize = 12.sp,
                    color = Color(0xFF5F6B6A),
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
                            latitudeText = latitudeText,
                            longitudeText = longitudeText,
                            expiryHours = expiryHours,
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
    latitudeText: String,
    longitudeText: String,
    expiryHours: String,
    photoUris: List<Uri>,
): Pair<NewListingDraft?, String?> {
    val portionCount = portions.toIntOrNull()
    val hours = expiryHours.toIntOrNull()
    val latitude = latitudeText.trim().replace(',', '.').toDoubleOrNull()
    val longitude = longitudeText.trim().replace(',', '.').toDoubleOrNull()

    val error = when {
        title.isBlank() -> "Nama makanan wajib diisi"
        description.isBlank() -> "Deskripsi wajib diisi"
        portionCount == null || portionCount < 1 -> "Jumlah porsi minimal 1"
        unit.isBlank() -> "Satuan wajib dipilih"
        locationName.isBlank() -> "Nama lokasi wajib diisi"
        latitude == null || !latitude.isFinite() || latitude !in -90.0..90.0 ->
            "Latitude harus berupa angka antara -90 dan 90"
        longitude == null || !longitude.isFinite() || longitude !in -180.0..180.0 ->
            "Longitude harus berupa angka antara -180 dan 180"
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
        latitude = requireNotNull(latitude),
        longitude = requireNotNull(longitude),
        expiryHours = requireNotNull(hours),
        photoUris = photoUris,
    ) to null
}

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
