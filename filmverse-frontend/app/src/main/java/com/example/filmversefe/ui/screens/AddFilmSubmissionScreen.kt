package com.example.filmversefe.ui.screens

import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import com.example.filmversefe.ui.components.CinemaOwnerDefaults
import com.example.filmversefe.ui.components.CinemaOwnerTopBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.filmversefe.R
import com.example.filmversefe.data.api.GenreItem
import com.example.filmversefe.data.api.PersonItem
import com.example.filmversefe.ui.components.AuthErrorMessage
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.components.rememberShimmerBrush
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.data.api.CatalogFilmItem
import com.example.filmversefe.ui.viewmodel.owner.AddFilmSubmissionViewModel
import com.example.filmversefe.ui.viewmodel.owner.CatalogUiState
import com.example.filmversefe.ui.viewmodel.owner.CastInputUi
import com.example.filmversefe.ui.viewmodel.owner.CrewInputUi
import com.example.filmversefe.ui.viewmodel.owner.FormDataState
import com.example.filmversefe.ui.viewmodel.owner.SubmitUiState
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.ui.text.input.ImeAction

// Design tokens matching Register/SignIn screen
private val FieldBg          = Color(0x1AFFFFFF)   // 10% white
private val FieldBorder      = Color(0x1AFFFFFF)   // 10% white border
private val FieldText        = Color(0xFFF1F5F9)   // slate-100
private val FieldPlaceholder = Color(0xFF64748B)   // slate-500
private val FieldLabel       = Color(0xFF94A3B8)   // slate-400
private val FieldIcon        = Color(0xFF64748B)   // slate-500

// ==========================================
// FONT: PLUS JAKARTA SANS (sama dengan screen Daftarkan Bioskop)
// ==========================================
private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val plusJakartaFontName = GoogleFont("Plus Jakarta Sans")

private val PlusJakartaSans = FontFamily(
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Light),
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Bold),
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.ExtraBold)
)

private val defaultPlatformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
private val defaultLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)


@Composable
private fun FormFieldWithOverlay(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = 1,
    readOnly: Boolean = false,
    trailingContent: @Composable (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    val textSelectionColors = TextSelectionColors(
        handleColor = FieldLabel,
        backgroundColor = FieldLabel.copy(alpha = 0.3f)
    )
    val fieldHeight = if (singleLine) 52.dp else 100.dp

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = TextStyle(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.1.sp,
                color = FieldLabel,
                platformStyle = defaultPlatformStyle,
                lineHeightStyle = defaultLineHeightStyle
            )
        )
        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(fieldHeight)
                .background(color = FieldBg, shape = RoundedCornerShape(16.dp))
                .border(width = 1.dp, color = FieldBorder, shape = RoundedCornerShape(16.dp))
        ) {
            // Leading icon
            Icon(
                imageVector = leadingIcon,
                contentDescription = label,
                tint = FieldIcon,
                modifier = Modifier
                    .padding(start = 16.dp)
                    .size(20.dp)
                    .align(Alignment.CenterStart)
            )

            // Input area
            CompositionLocalProvider(LocalTextSelectionColors provides textSelectionColors) {
                BasicTextField(
                    value = value,
                    onValueChange = if (readOnly) ({}) else onValueChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .padding(
                            start = 48.dp,
                            end = if (trailingContent != null) 48.dp else 16.dp,
                            top = if (singleLine) 0.dp else 12.dp,
                            bottom = if (singleLine) 0.dp else 12.dp
                        ),
                    singleLine = singleLine,
                    minLines = if (!singleLine) minLines else 1,
                    maxLines = if (!singleLine) maxLines else 1,
                    readOnly = readOnly,
                    cursorBrush = SolidColor(FieldText),
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
                    keyboardActions = KeyboardActions(
                        onNext = { onImeAction() },
                        onDone = { onImeAction() }
                    ),
                    textStyle = TextStyle(
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.5.sp,
                        letterSpacing = 0.sp,
                        color = FieldText,
                        platformStyle = defaultPlatformStyle,
                        lineHeightStyle = defaultLineHeightStyle
                    ),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
                        ) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = TextStyle(
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.5.sp,
                                        letterSpacing = 0.sp,
                                        color = FieldPlaceholder,
                                        platformStyle = defaultPlatformStyle,
                                        lineHeightStyle = defaultLineHeightStyle
                                    )
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }

            // Trailing icon/content
            if (trailingContent != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                ) {
                    trailingContent()
                }
            }
        }
    }
}

// Keep textFieldColors for PersonPickerBottomSheet
private val textFieldColors
    @Composable get() = OutlinedTextFieldDefaults.colors(
        focusedBorderColor   = FilmverseCrimsonRed,
        unfocusedBorderColor = FilmverseBorder,
        cursorColor          = FilmverseCrimsonRed,
        focusedTextColor     = FilmverseOffWhite,
        unfocusedTextColor   = FilmverseOffWhite,
        focusedContainerColor   = FilmverseDarkSlateGray,
        unfocusedContainerColor = FilmverseDarkSlateGray,
        focusedLabelColor    = FilmverseCrimsonRed,
        unfocusedLabelColor  = FilmverseLightGray
    )

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddFilmSubmissionScreen(
    onNavigateBack: () -> Unit = {},
    onSubmitSuccess: () -> Unit = {},
    viewModel: AddFilmSubmissionViewModel = viewModel()
) {
    val formDataState by viewModel.formDataState.collectAsState()
    val castList      by viewModel.castList.collectAsState()
    val crewList      by viewModel.crewList.collectAsState()
    val submitState   by viewModel.submitState.collectAsState()

    val context = LocalContext.current
    val catalogState by viewModel.catalogState.collectAsState()

    // Film yang dipilih dari katalog (data film tidak diduplikasi)
    var catalogSearch by remember { mutableStateOf("") }
    var selectedCatalogFilm by remember { mutableStateOf<CatalogFilmItem?>(null) }

    // Form fields — hanya judul & tanggal rilis (detail film lain diisi admin)
    var title       by remember { mutableStateOf("") }
    var releaseDate by remember { mutableStateOf("") }

    // Validation error
    var validationError by remember { mutableStateOf("") }

    // Date picker dialog state
    var showDatePickerDialog by remember { mutableStateOf(false) }

    // Bottom sheet state for cast/crew picker

    // Handle submit success
    LaunchedEffect(submitState) {
        if (submitState is SubmitUiState.Success) {
            viewModel.resetSubmitState()
            onSubmitSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaOwnerDefaults.BackgroundScreen)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            CinemaOwnerTopBar(
                title = "Submit Film",
                onBack = onNavigateBack
            )

            when (val state = formDataState) {
                is FormDataState.Loading -> {
                    FormLoadingShimmer()
                }

                is FormDataState.Error -> {
                    FilmverseErrorState(
                        message = state.message,
                        onRetry = { viewModel.loadFormData() }
                    )
                }

                is FormDataState.Success -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                    ) {
                        Spacer(Modifier.height(16.dp))

                        // ---- Pilih dari katalog (film yang sudah diverifikasi admin) ----
                        SectionHeader("Already in catalog?")
                        Spacer(Modifier.height(10.dp))

                        FormFieldWithOverlay(
                            value = catalogSearch,
                            onValueChange = {
                                catalogSearch = it
                                viewModel.loadCatalog(it)
                            },
                            label = "SEARCH FILM",
                            placeholder = "Type a film title...",
                            leadingIcon = Icons.Default.Search,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(10.dp))

                        when (val catalog = catalogState) {
                            is CatalogUiState.Loading -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = FilmverseCrimsonRed,
                                        strokeWidth = 2.dp
                                    )
                                }
                            }

                            is CatalogUiState.Error -> {
                                Text(
                                    text = catalog.message,
                                    color = FilmverseLightGray,
                                    fontSize = 12.sp
                                )
                            }

                            is CatalogUiState.Success -> {
                                if (catalog.films.isEmpty()) {
                                    Text(
                                        text = "No film found.",
                                        color = FilmverseLightGray,
                                        fontSize = 12.sp
                                    )
                                } else {
                                    // Strip poster: 4 poster per layar, bisa digeser, tanpa card & tanpa teks.
                                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                        val gap = 10.dp
                                        val posterWidth = (maxWidth - (gap * 3)) / 4

                                        LazyRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(gap)
                                        ) {
                                            items(catalog.films) { film ->
                                                val isSelected = selectedCatalogFilm?.id == film.id

                                                AsyncImage(
                                                    model = film.posterUrl,
                                                    contentDescription = film.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .width(posterWidth)
                                                        .height(posterWidth * 1.5f)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(FieldBg)
                                                        .then(
                                                            if (isSelected) {
                                                                Modifier.border(
                                                                    width = 2.dp,
                                                                    color = FilmverseCrimsonRed,
                                                                    shape = RoundedCornerShape(8.dp)
                                                                )
                                                            } else {
                                                                Modifier
                                                            }
                                                        )
                                                        .clickable { selectedCatalogFilm = film }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            CatalogUiState.Idle -> Unit
                        }

                        selectedCatalogFilm?.let { film ->
                            Spacer(Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .background(FilmverseCrimsonRed, RoundedCornerShape(14.dp))
                                    .clickable(
                                        enabled = submitState !is SubmitUiState.Loading,
                                        onClick = { viewModel.submitCatalogFilm(film.id) }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (submitState is SubmitUiState.Loading) "Submitting..." else "Submit \"${film.title}\"",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(24.dp))
                        // ---- Section: New Films (hanya judul & tanggal rilis) ----
                        SectionHeader("New Films")
                        Spacer(Modifier.height(12.dp))

                        FormFieldWithOverlay(
                            value = title,
                            onValueChange = { title = it },
                            label = "MOVIE TITLE",
                            placeholder = "Enter movie title",
                            leadingIcon = Icons.Default.Title,
                            imeAction = ImeAction.Next,
                            onImeAction = {}
                        )
                        Spacer(Modifier.height(14.dp))

                        // Date picker
                        Box(modifier = Modifier.fillMaxWidth().clickable { showDatePickerDialog = true }) {
                            FormFieldWithOverlay(
                                value = releaseDate,
                                onValueChange = {},
                                label = "RELEASE DATE",
                                placeholder = "YYYY-MM-DD",
                                leadingIcon = Icons.Default.CalendarMonth,
                                readOnly = true,
                                trailingContent = {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = "Pick date",
                                        tint = FilmverseCrimsonRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        // Error / Loading feedback
                        if (validationError.isNotBlank()) {
                            AuthErrorMessage(validationError)
                            Spacer(Modifier.height(8.dp))
                        }
                        if (submitState is SubmitUiState.Error) {
                            AuthErrorMessage((submitState as SubmitUiState.Error).message)
                            Spacer(Modifier.height(8.dp))
                        }

                        // Submit button
                        val isLoading = submitState is SubmitUiState.Loading
                        val submitInteractionSource = remember { MutableInteractionSource() }
                        val isSubmitPressed by submitInteractionSource.collectIsPressedAsState()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .background(
                                    color = if (isSubmitPressed && !isLoading) Color(0xFFC10710) else FilmverseCrimsonRed,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable(
                                    interactionSource = submitInteractionSource,
                                    indication = null,
                                    enabled = !isLoading,
                                    onClick = {
                                        validationError = ""
                                        when {
                                            title.isBlank() -> validationError = "Title cannot be empty."
                                            else -> viewModel.submit(
                                                title       = title.trim(),
                                                releaseDate = releaseDate.ifBlank { null }
                                            )
                                        }
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        trackColor = Color.Transparent
                                    )
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(
                                    text = "Submit Film",
                                    style = TextStyle(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.5.sp,
                                        letterSpacing = 0.sp,
                                        color = Color.White,
                                        platformStyle = defaultPlatformStyle,
                                        lineHeightStyle = defaultLineHeightStyle
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }

                    // ---- Material 3 DatePickerDialog ----
                    if (showDatePickerDialog) {
                        val initialEpoch = try {
                            if (releaseDate.isNotBlank()) {
                                LocalDate.parse(releaseDate).atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
                            } else {
                                LocalDate.now().atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
                            }
                        } catch (_: Exception) {
                            LocalDate.now().atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
                        }

                        val datePickerState = rememberDatePickerState(
                            initialSelectedDateMillis = initialEpoch
                        )

                        DatePickerDialog(
                            onDismissRequest = { showDatePickerDialog = false },
                            confirmButton = {
                                TextButton(onClick = {
                                    val millis = datePickerState.selectedDateMillis
                                    if (millis != null) {
                                        releaseDate = Instant.ofEpochMilli(millis)
                                            .atZone(ZoneId.of("UTC"))
                                            .toLocalDate()
                                            .format(DateTimeFormatter.ISO_LOCAL_DATE)
                                    }
                                    showDatePickerDialog = false
                                }) {
                                    Text("Select", color = FilmverseCrimsonRed, fontWeight = FontWeight.Bold)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showDatePickerDialog = false }) {
                                    Text("Cancel", color = FilmverseLightGray)
                                }
                            },
                            colors = DatePickerDefaults.colors(
                                containerColor = FilmverseDarkSlateGray
                            )
                        ) {
                            DatePicker(
                                state = datePickerState,
                                colors = DatePickerDefaults.colors(
                                    containerColor = FilmverseDarkSlateGray,
                                    titleContentColor = FilmverseOffWhite,
                                    headlineContentColor = FilmverseOffWhite,
                                    weekdayContentColor = FilmverseLightGray,
                                    subheadContentColor = FilmverseLightGray,
                                    yearContentColor = FilmverseOffWhite,
                                    currentYearContentColor = FilmverseCrimsonRed,
                                    selectedYearContentColor = Color.White,
                                    selectedYearContainerColor = FilmverseCrimsonRed,
                                    dayContentColor = FilmverseOffWhite,
                                    selectedDayContentColor = Color.White,
                                    selectedDayContainerColor = FilmverseCrimsonRed,
                                    todayContentColor = FilmverseCrimsonRed,
                                    todayDateBorderColor = FilmverseCrimsonRed
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonPickerBottomSheet(
    people     : List<PersonItem>,
    title      : String,
    jobLabel   : String,
    requireJob : Boolean = false,
    sheetState : androidx.compose.material3.SheetState,
    onDismiss  : () -> Unit,
    onConfirm  : (PersonItem, String) -> Unit
) {
    var query          by remember { mutableStateOf("") }
    var selectedPerson by remember { mutableStateOf<PersonItem?>(null) }
    var jobInput       by remember { mutableStateOf("") }

    val filtered = remember(query, people) {
        if (query.isBlank()) people else people.filter { it.name.contains(query, ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = FilmverseDarkSlateGray,
        dragHandle = { BottomSheetDefaults.DragHandle(color = FilmverseLightGray) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(title, color = FilmverseOffWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it; selectedPerson = null },
                label = { Text("Search name...") },
                singleLine = true,
                colors = textFieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            if (selectedPerson != null) {
                // Show job input after person selected
                Text(
                    "Selected: ${selectedPerson!!.name}",
                    color = FilmverseCrimsonRed,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = jobInput,
                    onValueChange = { jobInput = it },
                    label = { Text(jobLabel) },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = { selectedPerson = null; jobInput = "" }) {
                        Text("Change", color = FilmverseLightGray)
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (requireJob && jobInput.isBlank()) FilmverseLightGray else FilmverseCrimsonRed)
                            .clickable(enabled = !(requireJob && jobInput.isBlank())) {
                                onConfirm(selectedPerson!!, jobInput.trim())
                            }
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text("Add", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filtered, key = { it.id }) { person ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedPerson = person; query = person.name; jobInput = "" }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                person.name,
                                color = FilmverseOffWhite,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (filtered.isEmpty()) {
                        item { Text("No results found", color = FilmverseLightGray, fontSize = 13.sp, modifier = Modifier.padding(12.dp)) }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    // Disamakan dengan judul section "Owner Information" / "Cinema Details"
    // pada screen Daftarkan Bioskop: Plus Jakarta Sans Bold 17sp, putih, di tengah.
    Text(
        text = text,
        style = TextStyle(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.3).sp,
            color = Color.White,
            textAlign = TextAlign.Center,
            platformStyle = defaultPlatformStyle,
            lineHeightStyle = defaultLineHeightStyle
        ),
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}

@Composable
private fun PersonChip(name: String, subtitle: String, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FieldBg)
            .border(1.dp, FieldBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(name, color = FieldText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(subtitle, color = FieldPlaceholder, fontSize = 12.sp)
        }
        IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Filled.Close, contentDescription = "Remove", tint = FieldLabel, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun FormLoadingShimmer() {
    val shimmer = rememberShimmerBrush()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(6) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(shimmer)
            )
        }
    }
}

/**
 * Mengubah gambar poster terpilih (Uri) menjadi data URI base64 yang sudah
 * dikompres, agar bisa dikirim lewat JSON. Backend menyimpannya sebagai file
 * di public/posters lalu memakai URL publiknya.
 */
private fun uriToBase64DataUri(context: android.content.Context, uri: Uri): String? {
    return try {
        val original = context.contentResolver.openInputStream(uri)?.use { stream ->
            android.graphics.BitmapFactory.decodeStream(stream)
        } ?: return null

        // Skala turun maksimal sisi 1600px agar payload tidak terlalu besar
        val maxSide = 1600
        val largest = maxOf(original.width, original.height)
        val scaled = if (largest > maxSide) {
            val ratio = maxSide.toFloat() / largest.toFloat()
            android.graphics.Bitmap.createScaledBitmap(
                original,
                (original.width * ratio).toInt(),
                (original.height * ratio).toInt(),
                true
            )
        } else {
            original
        }

        val output = java.io.ByteArrayOutputStream()
        scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, output)
        val bytes = output.toByteArray()
        "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
    } catch (e: Exception) {
        null
    }
}
