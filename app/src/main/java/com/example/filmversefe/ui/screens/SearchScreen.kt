package com.example.filmversefe.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.components.PosterGridCard
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.SearchViewModel

/**
 * Search Screen
 *
 * Features:
 * - Search bar dengan tombol kembali (kiri) dan tombol clear (kanan, hanya
 *   muncul saat ada teks)
 * - Fokus otomatis ke search bar saat screen dibuka
 * - Live search (debounce 300ms) sejak huruf pertama diketik, hanya mencocokkan
 *   judul film
 * - "Recent Searches" (chip, disimpan saat pencarian benar-benar dijalankan)
 *   + "Popular Search" (poster grid) saat input kosong
 * - Hasil pencarian: list vertikal poster + judul + tahun rilis
 */
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onBackClick: () -> Unit = {},
    onFilmClick: (Film) -> Unit = {}
) {
    val searchQuery = viewModel.searchQuery
    val searchResults = viewModel.searchResults
    val popularFilms = viewModel.popularFilms
    val isLoading = viewModel.isLoading
    val hasSearched = viewModel.hasSearched

    val context = LocalContext.current
    val userPrefs = remember { UserPreferences(context) }

    // Recent searches - disimpan lokal, hanya diisi saat user benar-benar mencari
    val recentSearches = remember {
        mutableStateListOf<String>().apply {
            addAll(userPrefs.searchHistory.ifEmpty { DEFAULT_RECENT_SEARCHES })
        }
    }
    val focusRequester = remember { FocusRequester() }

    fun rememberSearch(query: String) {
        val keyword = query.trim()
        if (keyword.isEmpty()) return
        recentSearches.remove(keyword)
        recentSearches.add(0, keyword)
        while (recentSearches.size > MAX_RECENT_SEARCHES) {
            recentSearches.removeAt(recentSearches.lastIndex)
        }
        userPrefs.searchHistory = recentSearches.toList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
            .statusBarsPadding()
    ) {
        // ========== SEARCH BAR ROW ==========
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tombol kembali
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = FilmverseOffWhite
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            TextField(
                value = searchQuery,
                onValueChange = { newQuery ->
                    viewModel.updateSearchQuery(newQuery)
                },
                textStyle = SearchInputTextStyle,
                placeholder = {
                    Text(
                        text = "Search Movie, Series",
                        style = SearchInputTextStyle.copy(color = SearchPlaceholderColor),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                        tint = SearchPlaceholderColor,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    // Tombol silang (X) - hanya muncul saat ada input
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.clearSearch() }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search",
                                tint = SearchPlaceholderColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        viewModel.executeSearch()
                        rememberSearch(searchQuery)
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .focusRequester(focusRequester),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = FilmverseOffWhite,
                    unfocusedTextColor = FilmverseOffWhite,
                    focusedContainerColor = Color(0xFF1C1C1E),
                    unfocusedContainerColor = Color(0xFF1C1C1E),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = FilmverseCrimsonRed
                ),
                singleLine = true,
                maxLines = 1,
                shape = RoundedCornerShape(12.dp)
            )
        }

        // ========== CONTENT ==========
        when {
            // Input kosong -> Recent Searches + Popular Search
            searchQuery.isEmpty() -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    // Recent Searches Section
                    item {
                        Text(
                            text = "Recent Searches",
                            style = SearchSectionTitleStyle,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    // Recent search chips
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 28.dp)
                        ) {
                            items(recentSearches) { search ->
                                RecentSearchChip(
                                    text = search,
                                    onRemove = {
                                        recentSearches.remove(search)
                                        userPrefs.searchHistory = recentSearches.toList()
                                    },
                                    onClick = {
                                        viewModel.updateSearchQuery(search)
                                    }
                                )
                            }
                        }
                    }

                    // Popular Search Section
                    item {
                        Text(
                            text = "Popular Search",
                            style = SearchSectionTitleStyle.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = FilmverseOffWhite
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        )
                    }

                    item {
                        // Poster memakai komponen yang sama dengan Watchlist & Favorites
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            popularFilms.chunked(POPULAR_GRID_COLUMNS).forEach { rowFilms ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowFilms.forEach { film ->
                                        PosterGridCard(
                                            title = film.title,
                                            posterUrl = film.posterUrl,
                                            onClick = { onFilmClick(film) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    // Penyeimbang untuk baris terakhir yang tidak penuh
                                    // (transparan - tidak muncul sebagai kotak kosong)
                                    repeat(POPULAR_GRID_COLUMNS - rowFilms.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }

            // Loading state
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = FilmverseCrimsonRed,
                        modifier = Modifier.size(50.dp)
                    )
                }
            }

            // Empty state - tidak ada hasil
            hasSearched && searchResults.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Text(
                            text = "No movies found",
                            style = MaterialTheme.typography.headlineMedium,
                            color = FilmverseLightGray,
                            fontWeight = FontWeight.Light,
                            letterSpacing = 0.2.sp
                        )
                    }
                }
            }

            // Search results
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    items(searchResults, key = { it.id }) { film ->
                        SearchResultItem(
                            title = film.title,
                            year = film.releaseDate.take(4),
                            posterUrl = film.posterUrl,
                            onClick = {
                                rememberSearch(searchQuery)
                                onFilmClick(film)
                            }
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
 * Item hasil pencarian: poster di kiri, judul + tahun di kanan.
 *
 * Poster memakai rasio 2:3 (72 x 108 dp) - sedikit lebih besar dari referensi.
 */
@Composable
private fun SearchResultItem(
    title: String,
    year: String,
    posterUrl: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Poster 2:3
        Card(
            modifier = Modifier.size(width = 72.dp, height = 108.dp),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, FilmverseBorder.copy(alpha = 0.85f)),
            colors = CardDefaults.cardColors(containerColor = FilmverseDarkSlateGray)
        ) {
            AsyncImage(
                model = ImageLoaderUtils.getImageModel(context, posterUrl),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Judul (menonjol) + tahun rilis (lebih redup)
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Bold,
                        color = FilmverseOffWhite
                    )
                ) {
                    append(title)
                }
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Normal,
                        color = FilmverseLightGray
                    )
                ) {
                    append("  $year")
                }
            },
            fontSize = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun RecentSearchChip(
    text: String,
    onRemove: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .background(Color(0xFF1C1C1E), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            color = FilmverseOffWhite,
            fontSize = 14.sp
        )

        Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Remove",
            tint = Color(0xFF8E8E93),
            modifier = Modifier
                .size(16.dp)
                .clickable(onClick = onRemove)
        )
    }
}

/** Style bersama untuk teks input & placeholder search bar. */
private val SearchInputTextStyle = TextStyle(
    fontSize = 16.sp,
    lineHeight = 22.sp,
    fontWeight = FontWeight.Normal,
    color = FilmverseOffWhite
)

/** Style bersama untuk judul section ("Recent Searches" & "Popular Search"). */
private val SearchSectionTitleStyle = TextStyle(
    fontSize = 14.sp,
    lineHeight = 20.sp,
    fontWeight = FontWeight.SemiBold,
    color = Color(0xFF8E8E93),
    letterSpacing = 0.2.sp
)

/** Warna placeholder search bar (abu-abu mengikuti tema). */
private val SearchPlaceholderColor = Color(0xFF8E8E93)

/** Jumlah kolom pada grid "Popular Search". */
private const val POPULAR_GRID_COLUMNS = 3

/** Maksimum jumlah riwayat pencarian yang disimpan. */
private const val MAX_RECENT_SEARCHES = 10

/** Riwayat pencarian bawaan (dipakai saat belum ada riwayat tersimpan). */
private val DEFAULT_RECENT_SEARCHES = listOf("Inception", "Christopher Nolan", "Sci-Fi")
