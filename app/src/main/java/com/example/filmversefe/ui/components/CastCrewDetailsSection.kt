package com.example.filmversefe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.utils.LocaleNames

/**
 * Section "Cast, Crew & Details" pada detail screen.
 *
 * Berisi 3 tab: Cast, Crew, dan Details. Perpindahan tab langsung tanpa
 * reload data (semua data sudah diambil dalam satu request detail).
 */
@Composable
fun CastCrewDetailsSection(
    film: Film,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAllCast by remember { mutableStateOf(false) }

    val cast = rememberCastEntries(film)
    val crewGroups = rememberCrewGroups(film)

    Column(modifier = modifier.fillMaxWidth()) {
        // ===== TAB BAR =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(androidx.compose.ui.graphics.Color.Transparent)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            DetailTabs.forEachIndexed { index, tab ->
                DetailTab(
                    label = tab,
                    selected = index == selectedTab,
                    onClick = { selectedTab = index },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        HorizontalDivider(
            color = FilmverseBorder.copy(alpha = 0.5f),
            thickness = 0.5.dp
        )

        // ===== KONTEN TAB =====
        when (selectedTab) {
            0 -> CastTabContent(
                cast = cast,
                showAll = showAllCast,
                onShowMore = { showAllCast = true }
            )

            1 -> CrewTabContent(crewGroups = crewGroups)

            else -> DetailsTabContent(film = film)
        }
    }
}

/**
 * Data cast: memakai `credits.cast` dari TMDB, dengan fallback ke field
 * `cast` yang sudah ada pada model film.
 */
@Composable
private fun rememberCastEntries(film: Film): List<CastEntry> {
    return remember(film) {
        val fromCredits = film.credits?.cast.orEmpty().map {
            CastEntry(name = it.name, character = it.character)
        }
        if (fromCredits.isNotEmpty()) {
            fromCredits
        } else {
            film.cast.map { CastEntry(name = it.name, character = it.characterName) }
        }
    }
}

/**
 * Data crew per jabatan: memakai `credits.crew` dari TMDB, dengan fallback
 * ke field `director` yang sudah ada pada model film.
 */
@Composable
private fun rememberCrewGroups(film: Film): List<Pair<String, List<String>>> {
    return remember(film) {
        val fromCredits = film.credits?.crew.orEmpty()
            .filter { it.job.isNotBlank() }
            .groupBy { it.job.trim() }
            .filterKeys { it in RELEVANT_CREW_JOBS }
            .toList()
            .sortedBy { it.first }
            .map { (job, people) ->
                job to people.map { it.name.trim() }.filter { it.isNotBlank() }.distinct()
            }
            .filter { it.second.isNotEmpty() }

        if (fromCredits.isNotEmpty()) {
            fromCredits
        } else {
            film.director?.let { listOf("Director" to listOf(it.name)) } ?: emptyList()
        }
    }
}

/** Label tab yang tersedia. */
private val DetailTabs = listOf("Cast", "Crew", "Details")

/** Jumlah baris cast yang ditampilkan sebelum diperluas. */
private const val CAST_INITIAL_COUNT = 9

/**
 * Indikator garis bawah merah untuk tab aktif (dipakai bersama oleh Movie Detail dan Home).
 */
@Composable
fun TabIndicator(
    selected: Boolean,
    modifier: Modifier = Modifier,
    width: androidx.compose.ui.unit.Dp = 28.dp,
    height: androidx.compose.ui.unit.Dp = 2.dp
) {
    Box(
        modifier = modifier
            .width(if (selected) width else 0.dp)
            .height(height)
            .background(
                if (selected) FilmverseCrimsonRed
                else androidx.compose.ui.graphics.Color.Transparent
            )
    )
}

/**
 * Tab pada section detail: teks terang + garis indikator untuk tab aktif.
 */
@Composable
private fun DetailTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) FilmverseOffWhite else FilmverseLightGray,
            maxLines = 1
        )

        Spacer(modifier = Modifier.height(10.dp))

        TabIndicator(
            selected = selected,
            width = 28.dp,
            height = 2.dp
        )

        Spacer(modifier = Modifier.height(10.dp))
    }
}

/**
 * Tab Cast: nama aktor + karakter/peran.
 *
 * Tanpa foto & tanpa chevron karena belum ada halaman detail aktor.
 */
@Composable
private fun CastTabContent(
    cast: List<CastEntry>,
    showAll: Boolean,
    onShowMore: () -> Unit
) {
    if (cast.isEmpty()) {
        DetailEmptyState("Belum ada data cast")
        return
    }

    val visible = if (showAll) cast else cast.take(CAST_INITIAL_COUNT)
    val remaining = cast.size - visible.size

    Column(modifier = Modifier.fillMaxWidth()) {
        visible.forEachIndexed { index, person ->
            DetailListRow(
                title = person.name,
                subtitle = person.character.takeIf { it.isNotBlank() }
            )

            if (index < visible.lastIndex) {
                HorizontalDivider(
                    color = FilmverseBorder.copy(alpha = 0.35f),
                    thickness = 0.5.dp
                )
            }
        }

        if (remaining > 0) {
            TextButton(
                onClick = onShowMore,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "Show $remaining More",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseOffWhite.copy(alpha = 0.85f)
                )
            }
        }
    }
}

/**
 * Tab Crew: dikelompokkan per jabatan.
 */
@Composable
private fun CrewTabContent(
    crewGroups: List<Pair<String, List<String>>>
) {
    if (crewGroups.isEmpty()) {
        DetailEmptyState("Belum ada data crew")
        return
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        crewGroups.forEachIndexed { groupIndex, (job, names) ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = job,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseLightGray.copy(alpha = 0.55f)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = names.joinToString(", "),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal,
                    color = FilmverseOffWhite
                )
            }

            if (groupIndex < crewGroups.lastIndex) {
                HorizontalDivider(
                    color = FilmverseBorder.copy(alpha = 0.35f),
                    thickness = 0.5.dp
                )
            }
        }
    }
}

/**
 * Tab Details: studios, negara, bahasa, judul alternatif, dan networks.
 *
 * Kelompok yang datanya kosong disembunyikan sepenuhnya.
 */
@Composable
private fun DetailsTabContent(film: Film) {
    val isSeries = film.type.equals("series", ignoreCase = true) ||
            film.type.equals("anime", ignoreCase = true) ||
            film.type.equals("animation", ignoreCase = true)

    val studios = film.productionCompanies.map { it.name.trim() }
        .filter { it.isNotBlank() }
        .distinct()
        .ifEmpty { listOfNotNull(film.studio?.trim()?.takeIf { it.isNotBlank() }) }
    val countries = film.productionCountries.map { country ->
        country.name.trim().ifBlank { LocaleNames.countryName(country.countryCode) }
    }.filter { it.isNotBlank() }.distinct()

    val originalLanguage = LocaleNames.languageName(film.originalLanguage)
    val spokenLanguages = film.spokenLanguages.map { language ->
        language.name.trim().ifBlank { LocaleNames.languageName(language.languageCode) }
    }.filter { it.isNotBlank() }.distinct()

    val alternativeNames = film.alternativeTitles?.titles
        ?.map { it.title.trim() }
        ?.filter { it.isNotBlank() }
        ?.distinct()
        ?.take(MAX_ALTERNATIVE_TITLES)
        .orEmpty()

    val networks = film.networks.map { it.name.trim() }.filter { it.isNotBlank() }.distinct()

    val groups = buildList {
        if (studios.isNotEmpty()) add(DetailGroup("Studios", studios))
        if (countries.isNotEmpty()) add(DetailGroup("Country", countries))
        if (originalLanguage.isNotBlank()) add(DetailGroup("Original Language", listOf(originalLanguage)))
        if (spokenLanguages.isNotEmpty()) add(DetailGroup("Spoken Languages", spokenLanguages))
        if (alternativeNames.isNotEmpty()) add(DetailGroup("Alternative Names", alternativeNames))
        if (isSeries && networks.isNotEmpty()) add(DetailGroup("Networks", networks))
    }

    if (groups.isEmpty()) {
        DetailEmptyState("Belum ada informasi detail")
        return
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        groups.forEachIndexed { index, group ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = group.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseLightGray.copy(alpha = 0.55f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                group.values.forEach { value ->
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyLarge,
                        color = FilmverseOffWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (index < groups.lastIndex) {
                HorizontalDivider(
                    color = FilmverseBorder.copy(alpha = 0.35f),
                    thickness = 0.5.dp
                )
            }
        }
    }
}

/**
 * Baris nama + peran (dipakai pada tab Cast).
 */
@Composable
private fun DetailListRow(
    title: String,
    subtitle: String?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = FilmverseOffWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Light,
                color = FilmverseLightGray.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Empty state untuk tab yang datanya belum tersedia.
 */
@Composable
private fun DetailEmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = FilmverseLightGray.copy(alpha = 0.7f)
        )
    }
}

/** Kelompok label + nilai pada tab Details. */
private data class DetailGroup(
    val label: String,
    val values: List<String>
)

/** Satu baris cast (nama + karakter/peran). */
private data class CastEntry(
    val name: String,
    val character: String
)

/** Jabatan crew yang relevan ditampilkan. */
private val RELEVANT_CREW_JOBS = setOf(
    "Director",
    "Writer",
    "Producer",
    "Cinematography",
    "Music",
    "Editor",
    "Production Design",
    "Art Direction",
    "Costume Design",
    "Costume & Make-Up",
    "Sound",
    "Visual Effects",
    "Special Effects",
    "Camera",
    "Lighting",
    "Casting",
    "Script",
    "Creator"
)

/** Jumlah judul alternatif yang ditampilkan. */
private const val MAX_ALTERNATIVE_TITLES = 8
