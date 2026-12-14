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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.components.PosterGridCard
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.SearchViewModel

/**
 * Search Screen (Main Tab)
 *
 * Menampilkan:
 * - Search bar read-only full-width (tombol pembuka SearchInputScreen)
 * - Section "Popular Search" dengan poster grid 3 kolom
 */
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onSearchClick: () -> Unit = {},
    onFilmClick: (Film) -> Unit = {}
) {
    val popularFilms = viewModel.popularFilms

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
            .statusBarsPadding()
    ) {
        // ========== SEARCH BAR ROW (READ-ONLY BUTTON) ==========
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .background(Color(0x0DFFFFFF), RoundedCornerShape(16.dp))
                    .clickable(onClick = onSearchClick)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                        tint = SearchPlaceholderColor,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Search Movie, Series",
                        style = SearchInputTextStyle.copy(color = SearchPlaceholderColor),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // ========== CONTENT (POPULAR SEARCH) ==========
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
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
}

/**
 * Item hasil pencarian: poster di kiri, judul + tahun di kanan.
 * Poster memakai rasio 2:3 (72 x 108 dp).
 */
@Composable
fun SearchResultItem(
    title: String,
    year: String,
    posterUrl: String? = null,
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
                if (year.isNotBlank()) {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Normal,
                            color = FilmverseLightGray
                        )
                    ) {
                        append("  $year")
                    }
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
val SearchInputTextStyle = TextStyle(
    fontSize = 16.sp,
    lineHeight = 22.sp,
    fontWeight = FontWeight.Normal,
    color = FilmverseOffWhite
)

/** Style bersama untuk judul section ("Recent Searches" & "Popular Search"). */
val SearchSectionTitleStyle = TextStyle(
    fontSize = 14.sp,
    lineHeight = 20.sp,
    fontWeight = FontWeight.SemiBold,
    color = Color(0xFF8E8E93),
    letterSpacing = 0.2.sp
)

/** Warna placeholder search bar. */
val SearchPlaceholderColor = Color(0xFF8E8E93)

/** Jumlah kolom pada grid "Popular Search". */
private const val POPULAR_GRID_COLUMNS = 3
