package com.example.filmversefe.ui.screens

import androidx.activity.compose.BackHandler
import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import kotlin.math.roundToInt
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.local.SearchHistoryEntry
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.components.ShimmerBox
import com.example.filmversefe.ui.components.SmartPoster
import com.example.filmversefe.data.api.CustomListDto
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.data.model.SearchPerson
import com.example.filmversefe.data.model.SocialUser
import com.example.filmversefe.ui.components.PeopleListSkeleton
import com.example.filmversefe.ui.components.SearchListSkeleton
import com.example.filmversefe.ui.components.SocialReportDialog
import com.example.filmversefe.ui.components.SocialUserOptionsSheet
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.SearchInputTab
import com.example.filmversefe.ui.viewmodel.SearchInputViewModel
import com.example.filmversefe.ui.viewmodel.SocialViewModel
import kotlinx.coroutines.launch

// Visual palette matching Image 2 reference
private val TopBarBlack = Color(0xFF000000)
private val TabBarBlack = Color(0xFF000000)
private val ContentDarkBg = Color(0xFF14181C)
private val TabActiveGreen = Color(0xFF00E054)
private val TabInactiveGray = Color(0xFF687684)
private val PlaceholderGray = Color(0xFF8C95A0)

// Helper warna status bar (API lama masih menyimpan warna di Window)
@Suppress("DEPRECATION")
private fun readStatusBarColor(window: android.view.Window?): Int? = window?.statusBarColor

@Suppress("DEPRECATION")
private fun setStatusBarColor(window: android.view.Window?, color: Int) {
    window?.statusBarColor = color
}

/**
 * Screen SearchInputScreen
 * Sesuai desain acuan pada Gambar Referensi 2.
 */
@Composable
fun SearchInputScreen(
    viewModel: SearchInputViewModel,
    onBackClick: () -> Unit,
    onFilmClick: (Film) -> Unit,
    onPersonClick: (personId: String, name: String, role: String) -> Unit,
    onUserClick: (userId: String, isSelf: Boolean) -> Unit,
    onListClick: (Int) -> Unit = {},
    socialViewModel: SocialViewModel? = null,
    filmPickerMode: Boolean = false
) {
    val context = LocalContext.current
    val userPrefs = remember { UserPreferences(context) }
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    // Opsi user (3-dots) & report dialog, sama seperti layar Followers/Following
    var selectedUserForOptions by remember { mutableStateOf<SocialUser?>(null) }
    var userToReport by remember { mutableStateOf<SocialUser?>(null) }

    // Status bar disamakan persis dengan warna area search (hitam), lalu
    // dikembalikan seperti semula saat layar ini ditutup.
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        val previousColor = readStatusBarColor(window)
        setStatusBarColor(window, TopBarBlack.toArgb())
        onDispose {
            if (previousColor != null) setStatusBarColor(window, previousColor)
        }
    }

    val searchQuery = viewModel.searchQuery
    val tabs = remember { SearchInputTab.entries.toTypedArray() }
    // Kategori khusus mode pilih film (Movie / Series / Animation).
    var pickerCategory by remember { mutableStateOf("movie") }
    val pagerState = rememberPagerState(initialPage = viewModel.selectedTabIndex) { tabs.size }

    // Recent Searches state (kata kunci + kategori yang dipakai saat mencari)
    val recentSearches = remember {
        mutableStateListOf<SearchHistoryEntry>().apply {
            addAll(userPrefs.searchHistoryEntries.take(10))
        }
    }

    fun rememberSearch(keyword: String) {
        val trimmed = keyword.trim()
        if (trimmed.isEmpty()) return

        // Kategori mengikuti tab yang sedang aktif saat pencarian dijalankan.
        val category = when (tabs.getOrNull(pagerState.currentPage) ?: SearchInputTab.ALL) {
            SearchInputTab.FILMS -> "Films"
            SearchInputTab.CAST_OR_DIRECTOR -> "Cast, Crew or Studios"
            SearchInputTab.ALL -> "All"
            SearchInputTab.LISTS -> "Lists"
        }

        val current = userPrefs.searchHistoryEntries.toMutableList()
        current.removeAll { it.keyword.equals(trimmed, ignoreCase = true) }
        current.add(0, SearchHistoryEntry(trimmed, category))
        val updated = current.take(10)
        userPrefs.searchHistoryEntries = updated
        recentSearches.clear()
        recentSearches.addAll(updated)
    }

    fun removeSearch(entry: SearchHistoryEntry) {
        val current = userPrefs.searchHistoryEntries.toMutableList()
        current.removeAll { it.keyword.equals(entry.keyword, ignoreCase = true) }
        userPrefs.searchHistoryEntries = current
        recentSearches.clear()
        recentSearches.addAll(current)
    }

    // Autofocus keyboard on first appearance
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    // Sync pager and viewModel tab
    LaunchedEffect(pagerState.currentPage) {
        viewModel.selectTab(pagerState.currentPage)
    }

    // System Back handling: close keyboard first or pop screen
    BackHandler {
        focusManager.clearFocus()
        keyboardController?.hide()
        onBackClick()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TopBarBlack)
    ) {
        // ==========================================
        // 1. TOP BAR (Background Hitam)
        // ==========================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(40.dp)
                .background(TopBarBlack)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    onBackClick()
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = FilmverseOffWhite
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Kolom input teks tanpa container box (gaya Gambar 2)
            Box(
                modifier = Modifier
                    .weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search",
                        color = PlaceholderGray,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Normal
                    )
                }

                BasicTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    textStyle = TextStyle(
                        color = FilmverseOffWhite,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(FilmverseOffWhite),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            rememberSearch(searchQuery)
                            viewModel.executeSearch()
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            }

            // Tombol X untuk clear input jika ada teks
            if (searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = {
                        viewModel.clearSearch()
                        focusRequester.requestFocus()
                        keyboardController?.show()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear",
                        tint = PlaceholderGray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(8.dp))
            }
        }

        // Tab kategori untuk mode pilih film (di bawah search bar)
        if (filmPickerMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TabBarBlack)
                    .height(48.dp)
            ) {
                listOf(
                    "movie" to "Movie",
                    "series" to "Series",
                    "animation" to "Animation"
                ).forEach { (key, label) ->
                    val isSelected = pickerCategory == key
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { pickerCategory = key },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else TabInactiveGray,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(
                                    if (isSelected) FilmverseCrimsonRed else Color.Transparent,
                                    RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
                                )
                        )
                    }
                }
            }
        }
        // ==========================================
        if (!filmPickerMode) {
        // 2. TAB BAR (Films, Cast or Director, All)
        // ==========================================
        // Tab bar bisa digeser (horizontal) dan teks tidak pernah dipotong "...":
        // bila total lebar tab melebihi layar, pengguna cukup menggeser.
        val tabScrollState = rememberScrollState()
        val tabPositions = remember { mutableStateListOf<Int>() }

        // Jaga tab aktif tetap terlihat saat pager digeser.
        LaunchedEffect(pagerState.currentPage) {
            val x = tabPositions.getOrNull(pagerState.currentPage) ?: return@LaunchedEffect
            tabScrollState.animateScrollTo(
                (x - tabScrollState.viewportSize / 6).coerceAtLeast(0)
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .background(TabBarBlack)
                .height(48.dp)
        ) {
            // 3 tab penuh dalam satu layar (sisa tab lain dicapai dengan geser).
            val tabWidth = maxWidth / 3

            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .horizontalScroll(tabScrollState)
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = pagerState.currentPage == index
                    Column(
                        modifier = Modifier
                            .width(tabWidth)
                            .fillMaxHeight()
                            .clickable {
                                scope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                            .onGloballyPositioned { coords ->
                                val x = coords.positionInParent().x.roundToInt()
                                if (tabPositions.size > index) {
                                    tabPositions[index] = x
                                } else {
                                    while (tabPositions.size < index) tabPositions.add(0)
                                    tabPositions.add(x)
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = tab.title,
                            color = if (isSelected) Color.White else TabInactiveGray,
                            // 12.5sp agar label panjang ("Cast or Director") tetap utuh
                            // dalam lebar 1/3 layar tanpa dipotong.
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                            maxLines = 1,
                            softWrap = false,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        // Garis indikator merah (sama dengan tab picker film)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(
                                    if (isSelected) FilmverseCrimsonRed else Color.Transparent,
                                    RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
                                )
                        )
                    }
                }
            }
            }

        // ==========================================
        }

        // 3. AREA ISI (Content Area)
        // ==========================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(ContentDarkBg)
        ) {
            // Pager selalu terpasang agar tab bisa dipindah walau input masih kosong
            // (sebelumnya tab baru bisa dipindah setelah user mengetik).
            if (filmPickerMode) {
                FilmsTabContent(
                    viewModel = viewModel,
                    searchQuery = searchQuery,
                    onFilmClick = { film -> onFilmClick(film) },
                    typeFilter = pickerCategory
                )
            } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> FilmsTabContent(
                        viewModel = viewModel,
                        searchQuery = searchQuery,
                        onFilmClick = { film ->
                            rememberSearch(searchQuery)
                            onFilmClick(film)
                        }
                    )
                    1 -> CastOrDirectorTabContent(
                        viewModel = viewModel,
                        searchQuery = searchQuery,
                        onPersonClick = { person ->
                            rememberSearch(searchQuery)
                            onPersonClick(person.id, person.name, person.primaryRole)
                        }
                    )
                    3 -> AllTabContent(
                        viewModel = viewModel,
                        searchQuery = searchQuery,
                        onSeeAllFilms = {
                            scope.launch { pagerState.animateScrollToPage(0) }
                        },
                        onSeeAllPeople = {
                            scope.launch { pagerState.animateScrollToPage(1) }
                        },
                        onFilmClick = { film ->
                            rememberSearch(searchQuery)
                            onFilmClick(film)
                        },
                        onPersonClick = { person ->
                            rememberSearch(searchQuery)
                            onPersonClick(person.id, person.name, person.primaryRole)
                        },
                        onUserClick = { user ->
                            rememberSearch(searchQuery)
                            onUserClick(user.id, user.isSelf)
                        },
                        onUserOptionsClick = { user ->
                            selectedUserForOptions = user
                        }
                    )
                    2 -> ListTabContent(
                        viewModel = viewModel,
                        searchQuery = searchQuery,
                        onListClick = { listId ->
                            rememberSearch(searchQuery)
                            onListClick(listId)
                        }
                    )
                }
            }
            }
            // Query kurang dari 2 karakter: Recent Searches tampil di atas pager
            if (!filmPickerMode && searchQuery.trim().length < 2 && recentSearches.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ContentDarkBg)
                        .padding(top = 20.dp)
                ) {
                    Text(
                        text = "Recent Searches",
                        style = SearchSectionTitleStyle,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                    )

                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(recentSearches, key = { it.keyword }) { entry ->
                            SwipeableRecentSearchRow(
                                entry = entry,
                                onClick = {
                                    val targetIndex = when (entry.category) {
                                        "Films" -> SearchInputTab.FILMS.ordinal
                                        "Cast, Crew or Studios" -> SearchInputTab.CAST_OR_DIRECTOR.ordinal
                                        else -> SearchInputTab.ALL.ordinal
                                    }
                                    if (pagerState.currentPage != targetIndex) {
                                        scope.launch { pagerState.animateScrollToPage(targetIndex) }
                                    }
                                    viewModel.updateSearchQuery(entry.keyword)
                                    viewModel.executeSearch()
                                },
                                onDelete = { removeSearch(entry) }
                            )
                        }
                    }
                }
            }
        }
    }

    // 3-dots Popup Bottom Sheet (sama seperti layar Followers/Following)
    selectedUserForOptions?.let { user ->
        SocialUserOptionsSheet(
            user = user,
            onDismiss = { selectedUserForOptions = null },
            onFollowClick = {
                socialViewModel?.toggleFollow(user)
            },
            onBlockClick = {
                val target = user
                selectedUserForOptions = null
                socialViewModel?.blockUser(target.id)
            },
            onReportClick = {
                val target = user
                selectedUserForOptions = null
                userToReport = target
            }
        )
    }

    // Report Dialog
    userToReport?.let { user ->
        SocialReportDialog(
            user = user,
            onReportSubmitted = { reason ->
                socialViewModel?.reportUser(user.id, reason)
                userToReport = null
            },
            onDismiss = { userToReport = null }
        )
    }
}

/**
 * Baris Recent Searches yang bisa digeser (swipe) untuk menghapus entri.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableRecentSearchRow(
    entry: SearchHistoryEntry,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.StartToEnd || value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            // Label hanya tampil saat baris benar-benar sedang digeser.
            val isSwiping = dismissState.targetValue != SwipeToDismissBoxValue.Settled ||
                dismissState.progress > 0f
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ContentDarkBg)
                    .padding(horizontal = 20.dp),
                contentAlignment = if (dismissState.targetValue == SwipeToDismissBoxValue.StartToEnd) {
                    Alignment.CenterStart
                } else {
                    Alignment.CenterEnd
                }
            ) {
                if (isSwiping) {
                    // Ikon saja (tanpa teks) saat baris digeser.
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Remove recent search",
                        tint = FilmverseCrimsonRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    ) {
        // Latar solid agar label di belakang tidak terlihat saat belum digeser.
        Box(modifier = Modifier.background(ContentDarkBg)) {
            RecentSearchRow(
                keyword = entry.keyword,
                category = entry.category,
                onClick = onClick
            )
        }
    }
}

/**
 * Satu baris Recent Searches: kata kunci di kiri, pil kategori di kanan.
 * Tanpa ikon dan tanpa garis pemisah (sesuai desain).
 */
@Composable
private fun RecentSearchRow(
    keyword: String,
    category: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = keyword,
            fontSize = 16.sp,
            color = Color(0xFFC9CDD1),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = category,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = FilmverseLightGray,
            maxLines = 1,
            modifier = Modifier
                .background(FilmverseBorder, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * Konten Tab 1: Films
 */
@Composable
private fun ListTabContent(
    viewModel: SearchInputViewModel,
    searchQuery: String,
    onListClick: (Int) -> Unit
) {
    val isLoading = viewModel.isListsLoading
    val results = viewModel.listsResults
    val hasSearched = viewModel.hasSearchedLists
    val errorMessage = viewModel.errorMessage

    when {
        isLoading -> SearchListSkeleton()
        errorMessage != null && results.isEmpty() -> SearchErrorState(
            message = errorMessage,
            onRetry = { viewModel.retry() }
        )
        hasSearched && results.isEmpty() -> SearchEmptyState(query = searchQuery)
        else -> LazyColumn(
            contentPadding = PaddingValues(vertical = 8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(results, key = { it.id }) { list ->
                ListResultRow(list = list, onClick = { onListClick(list.id) })
                HorizontalDivider(
                    color = Color(0xFF232A32).copy(alpha = 0.6f),
                    thickness = 1.dp
                )
            }
        }
    }
}

/**
 * Baris hasil pencarian list (list milik orang lain).
 *
 * Desainnya sama persis dengan kartu di layar "My Lists" (judul + strip poster
 * 96dp + deskripsi), hanya teks jumlah film di kanan judul diganti dengan
 * foto profil + nama pemilik list.
 */
@Composable
private fun ListResultRow(list: CustomListDto, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = list.name,
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                lineHeight = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            // Foto profil (paling kiri) lalu nama pemilik list
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(start = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF252A3B)),
                    contentAlignment = Alignment.Center
                ) {
                    val avatar = list.ownerAvatar
                    if (!avatar.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageLoaderUtils.normalizeUrl(avatar),
                            contentDescription = list.ownerName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = (list.ownerName ?: "?").take(1).uppercase(),
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = list.ownerName ?: "FilmVerse User",
                    color = Color(0xFF8FA0AB),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.3.sp,
                    lineHeight = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Strip poster horizontal (sama seperti kartu My Lists)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(8.dp))
                .background(Color(0xFF0A0E17))
        ) {
            if (list.films.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(63.dp)
                        .background(Color(0xFF0A0E17))
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(rememberScrollState())
                ) {
                    list.films.forEach { film ->
                        SmartPoster(
                            posterUrl = film.posterUrl,
                            contentDescription = film.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(63.dp)
                                .fillMaxHeight()
                                .background(Color(0xFF0A0E17))
                        )
                    }
                }
            }
        }

        if (!list.description.isNullOrBlank()) {
            Text(
                text = list.description,
                color = Color(0xFF8FA0AB),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                letterSpacing = (-0.32).sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 12.dp)
            )
        } else {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SearchListSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        repeat(6) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ShimmerBox(
                    modifier = Modifier
                        .width(84.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(6.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(14.dp),
                        shape = RoundedCornerShape(4.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .height(11.dp),
                        shape = RoundedCornerShape(4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilmsTabContent(
    viewModel: SearchInputViewModel,
    searchQuery: String,
    onFilmClick: (Film) -> Unit,
    typeFilter: String? = null
) {
    val isLoading = viewModel.isFilmsLoading
    val allResults = viewModel.filmsResults
    val results = remember(allResults, typeFilter) {
        if (typeFilter == null) {
            allResults
        } else {
            allResults.filter { film ->
                val type = film.type.lowercase()
                when (typeFilter) {
                    "series" -> type == "series"
                    "animation" -> type == "animation" || type == "anime"
                    else -> type == "film" || type == "movie"
                }
            }
        }
    }
    val hasSearched = viewModel.hasSearchedFilms
    val errorMessage = viewModel.errorMessage

    when {
        isLoading -> {
            SearchListSkeleton()
        }
        errorMessage != null && results.isEmpty() -> {
            SearchErrorState(
                message = errorMessage,
                onRetry = { viewModel.retry() }
            )
        }
        hasSearched && results.isEmpty() -> {
            SearchEmptyState(query = searchQuery)
        }
        else -> {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(results, key = { it.id }) { film ->
                    SearchResultItem(
                        title = film.title,
                        year = film.releaseDate.take(4),
                        posterUrl = film.posterUrl,
                        onClick = { onFilmClick(film) }
                    )
                    HorizontalDivider(
                        color = FilmverseBorder.copy(alpha = 0.4f),
                        thickness = 0.5.dp
                    )
                }
            }
        }
    }
}

/**
 * Konten Tab 2: Cast or Director
 */
@Composable
private fun CastOrDirectorTabContent(
    viewModel: SearchInputViewModel,
    searchQuery: String,
    onPersonClick: (SearchPerson) -> Unit
) {
    val isLoading = viewModel.isPeopleLoading
    val results = viewModel.peopleResults
    val hasSearched = viewModel.hasSearchedPeople
    val errorMessage = viewModel.errorMessage

    when {
        isLoading -> {
            PeopleListSkeleton()
        }
        errorMessage != null && results.isEmpty() -> {
            SearchErrorState(
                message = errorMessage,
                onRetry = { viewModel.retry() }
            )
        }
        hasSearched && results.isEmpty() -> {
            SearchEmptyState(query = searchQuery)
        }
        else -> {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(results, key = { it.id }) { person ->
                    SearchPersonItem(
                        person = person,
                        onClick = { onPersonClick(person) }
                    )
                    HorizontalDivider(
                        color = FilmverseBorder.copy(alpha = 0.4f),
                        thickness = 0.5.dp
                    )
                }
            }
        }
    }
}

/**
 * Konten Tab 3: All
 * Menampilkan section Films, Cast or Director, dan Users.
 */
@Composable
private fun AllTabContent(
    viewModel: SearchInputViewModel,
    searchQuery: String,
    onSeeAllFilms: () -> Unit,
    onSeeAllPeople: () -> Unit,
    onFilmClick: (Film) -> Unit,
    onPersonClick: (SearchPerson) -> Unit,
    onUserClick: (SocialUser) -> Unit,
    onUserOptionsClick: (SocialUser) -> Unit = {}
) {
    val isFilmsLoading = viewModel.isFilmsLoading
    val isPeopleLoading = viewModel.isPeopleLoading
    val isUsersLoading = viewModel.isUsersLoading
    val isLoading = isFilmsLoading && isPeopleLoading && isUsersLoading

    val films = viewModel.filmsResults
    val people = viewModel.peopleResults
    val users = viewModel.usersResults

    val hasSearchedAll = viewModel.hasSearchedFilms || viewModel.hasSearchedPeople || viewModel.hasSearchedUsers
    val allEmpty = films.isEmpty() && people.isEmpty() && users.isEmpty()

    when {
        isLoading -> {
            SearchListSkeleton(count = 3)
        }
        hasSearchedAll && allEmpty && !isFilmsLoading && !isPeopleLoading && !isUsersLoading -> {
            SearchEmptyState(query = searchQuery)
        }
        else -> {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Section 1: Films
                if (films.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Films",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = FilmverseOffWhite,
                                    fontSize = 17.sp
                                )
                            )

                            if (films.size > 5) {
                                Text(
                                    text = "See all",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = TabActiveGreen,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable(onClick = onSeeAllFilms)
                                        .padding(4.dp)
                                )
                            }
                        }
                    }

                    items(films.take(5), key = { "all_film_${it.id}" }) { film ->
                        SearchResultItem(
                            title = film.title,
                            year = film.releaseDate.take(4),
                            posterUrl = film.posterUrl,
                            onClick = { onFilmClick(film) }
                        )
                        HorizontalDivider(
                            color = FilmverseBorder.copy(alpha = 0.4f),
                            thickness = 0.5.dp
                        )
                    }
                }

                // Section 2: Cast or Director
                if (people.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 20.dp, bottom = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Cast or Director",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = FilmverseOffWhite,
                                    fontSize = 17.sp
                                )
                            )

                            if (people.size > 5) {
                                Text(
                                    text = "See all",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = TabActiveGreen,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable(onClick = onSeeAllPeople)
                                        .padding(4.dp)
                                )
                            }
                        }
                    }

                    items(people.take(5), key = { "all_person_${it.id}" }) { person ->
                        SearchPersonItem(
                            person = person,
                            onClick = { onPersonClick(person) }
                        )
                        HorizontalDivider(
                            color = FilmverseBorder.copy(alpha = 0.4f),
                            thickness = 0.5.dp
                        )
                    }
                }

                // Section 3: Users
                if (users.isNotEmpty()) {
                    item {
                        Text(
                            text = "Users",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = FilmverseOffWhite,
                                fontSize = 17.sp
                            ),
                            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
                        )
                    }

                    items(users.take(5), key = { "all_user_${it.id}" }) { user ->
                        SearchUserItem(
                            user = user,
                            onClick = { onUserClick(user) },
                            onOptionsClick = { onUserOptionsClick(user) }
                        )
                        HorizontalDivider(
                            color = FilmverseBorder.copy(alpha = 0.4f),
                            thickness = 0.5.dp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Item untuk Cast or Director
 */
@Composable
fun SearchPersonItem(
    person: SearchPerson,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Color(0xFF2C3440)),
            contentAlignment = Alignment.Center
        ) {
            if (!person.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = person.avatarUrl,
                    contentDescription = person.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = FilmverseLightGray,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = person.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = FilmverseOffWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (person.role.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = person.role,
                    fontSize = 13.sp,
                    color = FilmverseLightGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Item untuk User — tampilan disamakan dengan baris di layar Followers:
 * avatar bulat, nama saja (tanpa @), dan icon titik tiga di ujung kanan.
 */
@Composable
fun SearchUserItem(
    user: SocialUser,
    onClick: () -> Unit,
    onOptionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Round Avatar with subtle border & silhouette fallback
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color(0xFF1A1F2E))
                .border(1.dp, FilmverseBorder.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (!user.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = user.avatarUrl,
                    contentDescription = user.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "User Avatar",
                    tint = FilmverseOffWhite.copy(alpha = 0.45f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Nama saja, tanpa "@username"
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = user.name.ifBlank { user.username },
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = FilmverseLightGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 3-dots (...) Menu Icon on the far right
        IconButton(
            onClick = onOptionsClick,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "Options",
                tint = FilmverseLightGray.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * State Kosong (Tidak ada hasil)
 */
@Composable
private fun SearchEmptyState(query: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Movie,
                contentDescription = null,
                tint = FilmverseLightGray.copy(alpha = 0.4f),
                modifier = Modifier.size(48.dp)
            )

            Text(
                text = "No results for '$query'",
                style = MaterialTheme.typography.titleMedium,
                color = FilmverseLightGray,
                fontWeight = FontWeight.Light,
                letterSpacing = 0.2.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * State Error dengan tombol coba lagi
 */
@Composable
private fun SearchErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = FilmverseLightGray,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = FilmverseCrimsonRed,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = "Try again", fontSize = 14.sp)
            }
        }
    }
}
