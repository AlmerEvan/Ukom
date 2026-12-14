package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import coil.compose.AsyncImage
import com.example.filmversefe.data.api.CustomListDto
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.repository.FilmRepository
import com.example.filmversefe.ui.components.FilmverseAddFab
import com.example.filmversefe.ui.components.SmartPoster
import com.example.filmversefe.ui.navigation.FilmViewModelFactory
import com.example.filmversefe.ui.theme.*
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.ListEditorViewModel
import com.example.filmversefe.ui.viewmodel.SearchInputViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val EditorBg = Color(0xFF0A0E17)
private val EditorFieldBg = Color(0xFF0A0E17)
private val EditorLabel = Color(0xFF8E9AA5)
private val EditorValue = Color(0xFFFFFFFF)
private val EditorBorder = Color(0xFF232B33)
private val EditorMuted = Color(0xFFCBD5E1)
private val EditorDescGray = Color(0xFF93A2B0)
private val EditorInputLine = Color(0xFF4D5C6B)
private val EditorPosterBg = Color(0xFF0A0E17)
private val EditorPosterBorder = Color(0xFF2B3642).copy(alpha = 0.6f)

private enum class ListStep { EDITOR, ENTRIES, PICKER }

/**
 * Screen 3 (Tambah/Edit List) dan Screen 4 (Add Entries) berada dalam satu
 * alur agar draft (nama, deskripsi, entri) selalu konsisten. Pencarian film
 * memakai SearchInputScreen dalam mode pilih film.
 */
@Composable
fun ListEditorScreen(
    listId: Int?,
    viewModel: ListEditorViewModel,
    onBack: () -> Unit,
    onSaved: (CustomListDto) -> Unit,
    applyStatusInset: Boolean = true
) {
    val state by viewModel.state.collectAsState()
    var step by remember { mutableStateOf(ListStep.EDITOR) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(listId) {
        if (listId == null) viewModel.startCreate(force = true) else viewModel.startEdit(listId, force = true)
    }

    LaunchedEffect(state.savedList) {
        state.savedList?.let { saved ->
            viewModel.consumeSaved()
            onSaved(saved)
        }
    }

    if (step == ListStep.PICKER) {
        val repository = remember { FilmRepository(RetrofitClient.getApiService()) }
        val factory = remember(repository) { FilmViewModelFactory(repository) }
        val searchViewModel: SearchInputViewModel = viewModel(factory = factory)

        SearchInputScreen(
            viewModel = searchViewModel,
            onBackClick = { step = ListStep.ENTRIES },
            onFilmClick = { film ->
                if (viewModel.addFilm(film)) {
                    step = ListStep.ENTRIES
                } else {
                    scope.launch {
                        snackbarHostState.showSnackbar("Film is already in this list")
                    }
                }
            },
            onPersonClick = { _, _, _ -> },
            onUserClick = { _, _ -> },
            socialViewModel = null,
            filmPickerMode = true
        )
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = FilmverseMidnightBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                // Bar undo disamakan dengan snackbar di screen Notifications.
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(12.dp),
                    containerColor = FilmverseDarkSlateGray,
                    contentColor = FilmverseOffWhite,
                    actionContentColor = FilmverseCrimsonRed,
                    dismissActionContentColor = FilmverseLightGray
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (step == ListStep.EDITOR) {
                ListTopBar(
                    title = if (listId == null) "New List" else "Edit List",
                    onBack = {
                        onBack()
                    },
                    applyStatusInset = applyStatusInset
                ) {
                    IconButton(
                        onClick = { viewModel.save() },
                        enabled = state.canSave
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Save",
                                tint = if (state.canSave) FilmverseCrimsonRed else EditorLabel,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            } else {
                ListTopBar(
                    title = "Add Entries",
                    onBack = { step = ListStep.EDITOR },
                    applyStatusInset = applyStatusInset
                )
            }

            when (step) {
                ListStep.EDITOR -> EditorBody(
                    state = state,
                    onNameChange = viewModel::setName,
                    onDescriptionChange = viewModel::setDescription,
                    onTogglePublic = viewModel::togglePublic,
                    onOpenEntries = { step = ListStep.ENTRIES }
                )

                ListStep.ENTRIES -> EntriesBody(
                    state = state,
                    onBack = { step = ListStep.EDITOR },
                    onOpenPicker = { step = ListStep.PICKER },
                    onRemove = { titleId ->
                        val index = state.entries.indexOfFirst { it.titleId == titleId }
                        val entry = state.entries.getOrNull(index)
                        viewModel.removeFilm(titleId)
                        if (entry != null) {
                            scope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "Film removed from list",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Short
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    viewModel.restoreEntry(entry, index)
                                }
                            }
                        }
                    },
                    onMove = viewModel::moveEntry
                )

                ListStep.PICKER -> Unit
            }
        }
    }

}
// =====================================================================
// Screen 3 body
// =====================================================================

@Composable
private fun EditorBody(
    state: com.example.filmversefe.ui.viewmodel.ListEditorUiState,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onTogglePublic: () -> Unit,
    onOpenEntries: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(EditorBg)
    ) {
        // Kartu nama list (bg #1f262d, px-5 pt-5 pb-3)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(EditorFieldBg)
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp)
        ) {
            Text(
                text = "List name",
                color = EditorLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.3.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            BasicTextField(
                value = state.name,
                onValueChange = onNameChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = EditorValue,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 24.sp
                ),
                cursorBrush = SolidColor(FilmverseCrimsonRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 4.dp),
                decorationBox = { inner ->
                    if (state.name.isBlank()) {
                        Text(
                            text = "Name your list",
                            color = EditorLabel,
                            fontSize = 14.sp
                        )
                    }
                    inner()
                }
            )
            HorizontalDivider(color = EditorInputLine, thickness = 1.dp)
        }

        // Deskripsi (px-5 pt-3 pb-5, text 14px #93a2b0)
        BasicTextField(
            value = state.description,
            onValueChange = onDescriptionChange,
            textStyle = TextStyle(
                color = EditorDescGray,
                fontSize = 14.sp,
                lineHeight = 19.sp
            ),
            cursorBrush = SolidColor(FilmverseCrimsonRed),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
            decorationBox = { inner ->
                if (state.description.isBlank()) {
                    Text(
                        text = "Add description",
                        color = EditorDescGray,
                        fontSize = 14.sp
                    )
                }
                inner()
            }
        )

        HorizontalDivider(color = EditorBorder, thickness = 1.dp)

        // Entri list (px-5 pt-5 pb-4)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp)
        ) {
            Text(
                text = if (state.entries.isEmpty()) "Add entries..." else "Edit entries...",
                color = EditorMuted,
                fontSize = 17.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = (-0.43).sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenEntries)
                    .padding(bottom = 14.dp)
            )

            if (state.entries.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .clickable(onClick = onOpenEntries),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    state.entries.forEach { entry ->
                        SmartPoster(
                            posterUrl = entry.posterUrl,
                            contentDescription = entry.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(98.dp)
                                .height(146.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(EditorPosterBg)
                                .border(1.dp, EditorPosterBorder, RoundedCornerShape(6.dp))
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = EditorBorder, thickness = 1.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Public list",
                color = EditorMuted,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = state.isPublic,
                onCheckedChange = { onTogglePublic() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = FilmverseCrimsonRed,
                    uncheckedThumbColor = FilmverseLightGray,
                    uncheckedTrackColor = FilmverseSurfaceVariant
                )
            )
        }

        state.error?.let { error ->
            Text(
                text = error,
                color = Color(0xFFFF6B6B),
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// =====================================================================
// Screen 4 body
// =====================================================================

@Composable
private fun EntriesBody(
    state: com.example.filmversefe.ui.viewmodel.ListEditorUiState,
    onBack: () -> Unit,
    onOpenPicker: () -> Unit,
    onRemove: (String) -> Unit,
    onMove: (Int, Int) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (state.entries.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = FilmverseOffWhite.copy(alpha = 0.3f),
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "No films yet. Tap + to add one.",
                    color = EditorLabel,
                    fontSize = 13.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 104.dp)
            ) {
                itemsIndexed(
                    items = state.entries,
                    key = { _, entry -> entry.titleId }
                ) { index, entry ->
                    EntryRow(
                        index = index,
                        entry = entry,
                        onRemove = { onRemove(entry.titleId) },
                        onMove = { to -> onMove(index, to) }
                    )
                    HorizontalDivider(
                        color = EditorBorder,
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }

        FilmverseAddFab(
            onClick = onOpenPicker,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 24.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntryRow(
    index: Int,
    entry: com.example.filmversefe.data.api.CustomListFilmDto,
    onRemove: () -> Unit,
    onMove: (Int) -> Unit
) {
    var dragOffset by remember { mutableStateOf(0f) }
    val rowHeightPx = with(LocalDensity.current) { 96.dp.toPx() }
    val year = entry.releaseDate?.take(4)

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value != SwipeToDismissBoxValue.Settled) {
                onRemove()
                true
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val active = dismissState.targetValue != SwipeToDismissBoxValue.Settled
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (active) FilmverseCrimsonRed.copy(alpha = 0.85f) else Color.Transparent
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = if (dismissState.targetValue == SwipeToDismissBoxValue.StartToEnd) {
                    Alignment.CenterStart
                } else {
                    Alignment.CenterEnd
                }
            ) {
                if (active) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove",
                        tint = Color.White
                    )
                }
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(EditorBg)
                .graphicsLayer { translationY = dragOffset }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                SmartPoster(
                    posterUrl = entry.posterUrl,
                    contentDescription = entry.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(52.dp)
                        .height(78.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(FilmverseSurfaceVariant)
                        .border(0.5.dp, EditorBorder, RoundedCornerShape(6.dp))
                )
                Box(
                    modifier = Modifier
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(20.dp)
                        .background(Color(0xFF3A4552), CircleShape)
                        .border(0.5.dp, Color.Black.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = (index + 1).toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    color = EditorValue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!year.isNullOrBlank()) {
                    Text(
                        text = year,
                        color = EditorLabel,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

        }
    }
}
