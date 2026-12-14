package com.example.filmversefe.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.repository.FilmRepository
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite

/**
 * Filter state representing all active filters and sort criteria
 */
data class FilterState(
    val sortBy: String = "When added",
    val category: String = "Any",
    val decade: String = "Any",
    val genresIncluded: Set<String> = emptySet(),
    val genresExcluded: Set<String> = emptySet(),
    val country: String = "Any",
    val shuffleSeed: Long = 0L
) {
    fun isActive(defaultSort: String = "When added"): Boolean {
        return sortBy != defaultSort ||
                category != "Any" ||
                decade != "Any" ||
                genresIncluded.isNotEmpty() ||
                genresExcluded.isNotEmpty() ||
                country != "Any"
    }

    /** Label kategori yang ditampilkan di menu filter. */
    fun categoryDisplay(): String = when (category) {
        "FILM" -> "Movies"
        "SERIES" -> "Series"
        "ANIMATION" -> "Animation"
        else -> "Any"
    }

    fun genreDisplaySummary(): String {
        return when {
            genresIncluded.isEmpty() && genresExcluded.isEmpty() -> "Any"
            genresExcluded.isEmpty() -> {
                if (genresIncluded.size <= 2) genresIncluded.joinToString(", ")
                else "${genresIncluded.size} selected"
            }
            genresIncluded.isEmpty() -> {
                if (genresExcluded.size == 1) "Exclude: ${genresExcluded.first()}"
                else "${genresExcluded.size} excluded"
            }
            else -> {
                val inc = if (genresIncluded.size <= 2) genresIncluded.joinToString(", ") else "${genresIncluded.size} incl"
                "$inc, -${genresExcluded.size}"
            }
        }
    }
}

val FilterStateSaver: androidx.compose.runtime.saveable.Saver<FilterState, Any> =
    androidx.compose.runtime.saveable.listSaver(
        save = { state ->
            listOf(
                state.sortBy,
                state.category,
                state.decade,
                ArrayList(state.genresIncluded),
                ArrayList(state.genresExcluded),
                state.country,
                state.shuffleSeed
            )
        },
        restore = { list ->
            @Suppress("UNCHECKED_CAST")
            FilterState(
                sortBy = list[0] as String,
                category = list[1] as String,
                decade = list[2] as String,
                genresIncluded = (list[3] as List<String>).toSet(),
                genresExcluded = (list[4] as List<String>).toSet(),
                country = list[5] as String,
                shuffleSeed = list[6] as Long
            )
        }
    )

/**
 * Available Sort Options
 */
enum class SortOption(val displayName: String, val groupHeader: String? = null) {
    WHEN_ADDED("When added"),
    FILM_NAME("Film name"),

    RELEASE_DATE_DESC("Newest first", "RELEASE DATE"),
    RELEASE_DATE_ASC("Earliest first", "RELEASE DATE"),

    AVERAGE_RATING_DESC("Highest first", "AVERAGE RATING"),
    AVERAGE_RATING_ASC("Lowest first", "AVERAGE RATING"),

    FILM_LENGTH_ASC("Shortest first", "FILM LENGTH"),
    FILM_LENGTH_DESC("Longest first", "FILM LENGTH");

    companion object {
        fun fromDisplayName(name: String, fallback: SortOption = WHEN_ADDED): SortOption {
            return entries.firstOrNull { it.displayName.equals(name, ignoreCase = true) } ?: fallback
        }
    }
}

data class SortGroup(
    val title: String?,
    val options: List<SortOption>
)

val ALL_SORT_GROUPS = listOf(
    SortGroup(
        title = null,
        options = listOf(SortOption.WHEN_ADDED, SortOption.FILM_NAME)
    ),
    SortGroup(
        title = "RELEASE DATE",
        options = listOf(SortOption.RELEASE_DATE_DESC, SortOption.RELEASE_DATE_ASC)
    ),
    SortGroup(
        title = "AVERAGE RATING",
        options = listOf(SortOption.AVERAGE_RATING_DESC, SortOption.AVERAGE_RATING_ASC)
    ),
    SortGroup(
        title = "FILM LENGTH",
        options = listOf(SortOption.FILM_LENGTH_ASC, SortOption.FILM_LENGTH_DESC)
    )
)

val DECADE_OPTIONS = listOf(
    "Any", "2020s", "2010s", "2000s", "1990s", "1980s", "1970s", "1960s",
    "1950s", "1940s", "1930s", "1920s", "1910s", "1900s", "1890s", "1880s"
)

private enum class FilterScreenStep {
    MAIN,
    SORT_BY,
    CATEGORY,
    DECADE,
    GENRE,
    COUNTRY
}

// Visual Palette matching app theme
private val FilterSubtextColor = Color(0xFF8C95A0)
private val FilterAccentGreen = Color(0xFF00E054)
private val FilterAccentOrange = Color(0xFFFF8000)
private val FilterAccentRed = Color(0xFFFF4D4D)
private val FilterBannerBackground = Color(0xFF1E2836)

/**
 * Top Bar reusable persis seperti Related Similar Films & screen lainnya
 */
@Composable
private fun FilterScreenTopBar(
    title: String,
    leftIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
    onLeftAction: () -> Unit,
    onRightAction: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        IconButton(
            onClick = onLeftAction,
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(
                imageVector = leftIcon,
                contentDescription = "Back",
                tint = FilmverseOffWhite
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 0.2.sp,
                color = FilmverseLightGray,
                textAlign = TextAlign.Center
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 48.dp)
        )

        IconButton(
            onClick = onRightAction,
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Confirm",
                tint = FilmverseOffWhite
            )
        }
    }

    HorizontalDivider(
        color = FilmverseBorder.copy(alpha = 0.5f),
        thickness = 0.5.dp
    )
}

/**
 * Custom Filter Icon matching the top bar reference:
 * Three horizontal lines stacked vertically with decreasing length downward (no dot).
 */
@Composable
fun FilterIcon(
    modifier: Modifier = Modifier,
    hasActiveFilter: Boolean = false,
    tint: Color = FilmverseOffWhite,
    activeBadgeColor: Color = FilterAccentOrange,
    iconSize: Dp = 20.dp
) {
    Canvas(modifier = modifier.size(iconSize)) {
        val strokeWidth = 2.dp.toPx()
        val cap = StrokeCap.Round

        // Line 1: top (longest)
        val y1 = size.height * 0.22f
        val x1Start = size.width * 0.12f
        val x1End = size.width * 0.88f
        drawLine(
            color = tint,
            start = Offset(x1Start, y1),
            end = Offset(x1End, y1),
            strokeWidth = strokeWidth,
            cap = cap
        )

        // Line 2: middle
        val y2 = size.height * 0.50f
        val x2Start = size.width * 0.26f
        val x2End = size.width * 0.74f
        drawLine(
            color = tint,
            start = Offset(x2Start, y2),
            end = Offset(x2End, y2),
            strokeWidth = strokeWidth,
            cap = cap
        )

        // Line 3: bottom (shortest)
        val y3 = size.height * 0.78f
        val x3Start = size.width * 0.40f
        val x3End = size.width * 0.60f
        drawLine(
            color = tint,
            start = Offset(x3Start, y3),
            end = Offset(x3End, y3),
            strokeWidth = strokeWidth,
            cap = cap
        )

        // Active filter badge indicator on top right
        if (hasActiveFilter) {
            val badgeCenter = Offset(size.width * 0.90f, size.height * 0.14f)
            val badgeRadius = 3.dp.toPx()
            drawCircle(
                color = FilmverseMidnightBlack,
                radius = badgeRadius + 1.dp.toPx(),
                center = badgeCenter
            )
            drawCircle(
                color = activeBadgeColor,
                radius = badgeRadius,
                center = badgeCenter
            )
        }
    }
}

/**
 * Filter Top Bar Button for screens
 */
@Composable
fun FilterTopBarButton(
    hasActiveFilter: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 20.dp
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        FilterIcon(
            hasActiveFilter = hasActiveFilter,
            tint = FilmverseOffWhite,
            iconSize = iconSize
        )
    }
}

/**
 * Main Reusable FilterComponent
 */
@Composable
fun FilterComponent(
    filterState: FilterState,
    screenKey: String,
    onDismiss: () -> Unit,
    onApply: (FilterState) -> Unit,
    defaultSort: String = "When added",
    supportsWhenAdded: Boolean = true,
    supportsUserRating: Boolean = true,
    availableGenres: List<String> = FilmRepository.DEFAULT_GENRES,
    availableCountries: List<String> = FilmRepository.DEFAULT_COUNTRIES
) {
    val context = LocalContext.current
    val userPrefs = remember { UserPreferences(context) }

    // Working draft of FilterState for this session
    var draftState by remember { mutableStateOf(filterState) }
    var currentStep by remember { mutableStateOf(FilterScreenStep.MAIN) }

    // Temporary values for sub-screens
    var tempSortBy by remember { mutableStateOf(draftState.sortBy) }
    var tempCategory by remember { mutableStateOf(draftState.category) }
    var tempDecade by remember { mutableStateOf(draftState.decade) }
    var tempGenresIncluded by remember { mutableStateOf(draftState.genresIncluded) }
    var tempGenresExcluded by remember { mutableStateOf(draftState.genresExcluded) }
    var tempCountry by remember { mutableStateOf(draftState.country) }

    // Intercept system back
    BackHandler {
        if (currentStep != FilterScreenStep.MAIN) {
            currentStep = FilterScreenStep.MAIN
        } else {
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FilmverseMidnightBlack)
                .navigationBarsPadding()
        ) {
            when (currentStep) {
                FilterScreenStep.MAIN -> {
                    FiltersMainScreen(
                        state = draftState,
                        defaultSort = defaultSort,
                        onClose = onDismiss,
                        onApply = {
                            userPrefs.setSavedSortOption(screenKey, draftState.sortBy)
                            onApply(draftState)
                        },
                        onReset = {
                            draftState = FilterState(sortBy = defaultSort)
                        },
                        onNavigateToSortBy = {
                            tempSortBy = draftState.sortBy
                            currentStep = FilterScreenStep.SORT_BY
                        },
                        onNavigateToCategory = {
                            tempCategory = draftState.category
                            currentStep = FilterScreenStep.CATEGORY
                        },
                        onNavigateToDecade = {
                            tempDecade = draftState.decade
                            currentStep = FilterScreenStep.DECADE
                        },
                        onNavigateToGenre = {
                            tempGenresIncluded = draftState.genresIncluded
                            tempGenresExcluded = draftState.genresExcluded
                            currentStep = FilterScreenStep.GENRE
                        },
                        onNavigateToCountry = {
                            tempCountry = draftState.country
                            currentStep = FilterScreenStep.COUNTRY
                        }
                    )
                }

                FilterScreenStep.SORT_BY -> {
                    SortByScreen(
                        currentSort = tempSortBy,
                        supportsWhenAdded = supportsWhenAdded,
                        onSelectSort = { tempSortBy = it },
                        onBack = { currentStep = FilterScreenStep.MAIN },
                        onConfirm = {
                            draftState = draftState.copy(sortBy = tempSortBy)
                            currentStep = FilterScreenStep.MAIN
                        }
                    )
                }

                FilterScreenStep.CATEGORY -> {
                    CategoryScreen(
                        currentCategory = tempCategory,
                        onSelectCategory = { tempCategory = it },
                        onBack = { currentStep = FilterScreenStep.MAIN },
                        onConfirm = {
                            draftState = draftState.copy(category = tempCategory)
                            currentStep = FilterScreenStep.MAIN
                        }
                    )
                }

                FilterScreenStep.DECADE -> {
                    DecadeScreen(
                        currentDecade = tempDecade,
                        onSelectDecade = { tempDecade = it },
                        onBack = { currentStep = FilterScreenStep.MAIN },
                        onConfirm = {
                            draftState = draftState.copy(decade = tempDecade)
                            currentStep = FilterScreenStep.MAIN
                        }
                    )
                }

                FilterScreenStep.GENRE -> {
                    GenreScreen(
                        availableGenres = availableGenres,
                        included = tempGenresIncluded,
                        excluded = tempGenresExcluded,
                        onToggleGenre = { genre ->
                            when {
                                genre in tempGenresIncluded -> {
                                    tempGenresIncluded = tempGenresIncluded - genre
                                    tempGenresExcluded = tempGenresExcluded + genre
                                }
                                genre in tempGenresExcluded -> {
                                    tempGenresExcluded = tempGenresExcluded - genre
                                }
                                else -> {
                                    tempGenresIncluded = tempGenresIncluded + genre
                                }
                            }
                        },
                        onSelectAny = {
                            tempGenresIncluded = emptySet()
                            tempGenresExcluded = emptySet()
                        },
                        onBack = { currentStep = FilterScreenStep.MAIN },
                        onConfirm = {
                            draftState = draftState.copy(
                                genresIncluded = tempGenresIncluded,
                                genresExcluded = tempGenresExcluded
                            )
                            currentStep = FilterScreenStep.MAIN
                        }
                    )
                }

                FilterScreenStep.COUNTRY -> {
                    CountryScreen(
                        availableCountries = availableCountries,
                        currentCountry = tempCountry,
                        onSelectCountry = { tempCountry = it },
                        onBack = { currentStep = FilterScreenStep.MAIN },
                        onConfirm = {
                            draftState = draftState.copy(country = tempCountry)
                            currentStep = FilterScreenStep.MAIN
                        }
                    )
                }
            }
        }
    }
}

/**
 * Screen 1: Filters Main Screen
 */
@Composable
private fun FiltersMainScreen(
    state: FilterState,
    defaultSort: String,
    onClose: () -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit,
    onNavigateToSortBy: () -> Unit,
    onNavigateToCategory: () -> Unit,
    onNavigateToDecade: () -> Unit,
    onNavigateToGenre: () -> Unit,
    onNavigateToCountry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        FilterScreenTopBar(
            title = "Filters",
            leftIcon = Icons.Default.Close,
            onLeftAction = onClose,
            onRightAction = onApply
        )

        // Menu Items
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            FilterMenuItemRow(
                label = "Sort by",
                value = state.sortBy,
                onClick = onNavigateToSortBy
            )

            FilterMenuItemRow(
                label = "Category",
                value = state.categoryDisplay(),
                onClick = onNavigateToCategory
            )

            FilterMenuItemRow(
                label = "Year",
                value = state.decade,
                onClick = onNavigateToDecade
            )

            FilterMenuItemRow(
                label = "Genre",
                value = state.genreDisplaySummary(),
                onClick = onNavigateToGenre
            )

            FilterMenuItemRow(
                label = "Country",
                value = state.country,
                onClick = onNavigateToCountry
            )

            // Reset action if filters are active - gaya font persis seperti teks tombol Log Out
            if (state.isActive(defaultSort)) {
                Spacer(modifier = Modifier.height(28.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Reset Filters",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Light,
                        color = FilmverseCrimsonRed,
                        letterSpacing = 0.2.sp,
                        modifier = Modifier
                            .clickable(onClick = onReset)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterMenuItemRow(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = value,
            color = FilterSubtextColor,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 6.dp)
        )

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Color(0xFF6B7280),
            modifier = Modifier.size(18.dp)
        )
    }
}

/**
 * Screen 2: Sort By Screen
 */
@Composable
private fun SortByScreen(
    currentSort: String,
    supportsWhenAdded: Boolean,
    onSelectSort: (String) -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        FilterScreenTopBar(
            title = "Sort By",
            leftIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onLeftAction = onBack,
            onRightAction = onConfirm
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Groups
            ALL_SORT_GROUPS.forEachIndexed { groupIndex, group ->
                val filteredOptions = group.options.filter { option ->
                    if (option == SortOption.WHEN_ADDED && !supportsWhenAdded) false
                    else true
                }

                if (filteredOptions.isNotEmpty()) {
                    if (group.title != null) {
                        Text(
                            text = group.title,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = 0.2.sp,
                                color = Color(0xFF6B7280)
                            ),
                            modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 8.dp)
                        )
                    }

                    filteredOptions.forEach { option ->
                        val isSelected = currentSort.equals(option.displayName, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clickable { onSelectSort(option.displayName) }
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.displayName,
                                color = if (isSelected) Color.White else Color(0xFFD1D5DB),
                                fontSize = 15.sp,
                                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = FilterAccentGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Screen 3: Decade (Year) Screen
 */
@Composable
private fun DecadeScreen(
    currentDecade: String,
    onSelectDecade: (String) -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        FilterScreenTopBar(
            title = "Decade",
            leftIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onLeftAction = onBack,
            onRightAction = onConfirm
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(DECADE_OPTIONS) { decade ->
                val isSelected = currentDecade.equals(decade, ignoreCase = true)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clickable { onSelectDecade(decade) }
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = decade,
                        color = if (isSelected) Color.White else Color(0xFFD1D5DB),
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = FilterAccentGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

            }
        }
    }
}

/**
 * Screen 4: Genre Screen
 */
@Composable
private fun GenreScreen(
    availableGenres: List<String>,
    included: Set<String>,
    excluded: Set<String>,
    onToggleGenre: (String) -> Unit,
    onSelectAny: () -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    val isAnySelected = included.isEmpty() && excluded.isEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        FilterScreenTopBar(
            title = "Genre",
            leftIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onLeftAction = onBack,
            onRightAction = onConfirm
        )

        // List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 60.dp)
        ) {
            // "Any" Item
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clickable(onClick = onSelectAny)
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Any",
                        color = if (isAnySelected) Color.White else Color(0xFFD1D5DB),
                        fontSize = 16.sp,
                        fontWeight = if (isAnySelected) FontWeight.Medium else FontWeight.Normal
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    if (isAnySelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Any Selected",
                            tint = FilterAccentGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

            }

            // Genre Items
            items(availableGenres) { genre ->
                val isIncluded = genre in included
                val isExcluded = genre in excluded

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clickable { onToggleGenre(genre) }
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = genre,
                        color = when {
                            isIncluded || isExcluded -> Color.White
                            else -> Color(0xFFD1D5DB)
                        },
                        fontSize = 16.sp,
                        fontWeight = if (isIncluded || isExcluded) FontWeight.Medium else FontWeight.Normal
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    when {
                        isIncluded -> {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Included",
                                tint = FilterAccentGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        isExcluded -> {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Excluded",
                                tint = FilterAccentRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

            }
        }

        // Bottom Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(FilterBannerBackground)
                .padding(vertical = 14.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Select genres once to include, twice to exclude",
                color = Color(0xFFD1D5DB),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Screen: pilih kategori konten (Movie / Series / Animation).
 */
@Composable
private fun CategoryScreen(
    currentCategory: String,
    onSelectCategory: (String) -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    val options = listOf(
        "Any" to "Any",
        "Movies" to "FILM",
        "Series" to "SERIES",
        "Animation" to "ANIMATION"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        FilterScreenTopBar(
            title = "Category",
            leftIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onLeftAction = onBack,
            onRightAction = onConfirm
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(options) { (label, value) ->
                val isSelected = currentCategory.equals(value, ignoreCase = true)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clickable { onSelectCategory(value) }
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else Color(0xFFD1D5DB),
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = FilterAccentGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

            }
        }
    }
}

/**
 * Screen 5: Country Screen
 */
@Composable
private fun CountryScreen(
    availableCountries: List<String>,
    currentCountry: String,
    onSelectCountry: (String) -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    val allOptions = remember(availableCountries) {
        listOf("Any") + availableCountries.filter { !it.equals("Any", ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        FilterScreenTopBar(
            title = "Country",
            leftIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onLeftAction = onBack,
            onRightAction = onConfirm
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(allOptions) { country ->
                val isSelected = currentCountry.equals(country, ignoreCase = true)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clickable { onSelectCountry(country) }
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = country,
                        color = if (isSelected) Color.White else Color(0xFFD1D5DB),
                        fontSize = 16.sp,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = FilterAccentGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

            }
        }
    }
}

/**
 * Filter & Sort Logic Applied to List<Film>
 */
fun applyFilterAndSort(
    films: List<Film>,
    state: FilterState,
    defaultSort: String = "When added"
): List<Film> {
    var result = films

    // 0. Category filter (FILM / SERIES / ANIMATION)
    if (state.category != "Any") {
        result = result.filter { film ->
            film.category.equals(state.category, ignoreCase = true)
        }
    }

    // 1. Decade filter
    if (state.decade != "Any") {
        val startYear = state.decade.take(4).toIntOrNull()
        if (startYear != null) {
            val endYear = startYear + 9
            result = result.filter { film ->
                val year = film.releaseDate.take(4).toIntOrNull()
                year != null && year in startYear..endYear
            }
        }
    }

    // 2. Genre filter
    if (state.genresIncluded.isNotEmpty() || state.genresExcluded.isNotEmpty()) {
        val incList = state.genresIncluded.map { it.lowercase().trim() }
        val excList = state.genresExcluded.map { it.lowercase().trim() }
        result = result.filter { film ->
            val filmGenres = film.genres.map { it.lowercase().trim() }
            val hasAllIncluded = incList.all { inc ->
                filmGenres.any { it == inc || it.contains(inc) }
            }
            val hasNoExcluded = excList.none { exc ->
                filmGenres.any { it == exc || it.contains(exc) }
            }
            hasAllIncluded && hasNoExcluded
        }
    }

    // 3. Country filter
    if (state.country != "Any") {
        val target = state.country.lowercase().trim()
        result = result.filter { film ->
            val c = film.country?.lowercase()?.trim().orEmpty()
            val prodCountries = film.productionCountries.map { it.name.lowercase().trim() }
            val prodCodes = film.productionCountries.map { it.countryCode.lowercase().trim() }
            c.contains(target) || (target.contains(c) && c.isNotEmpty()) ||
                prodCountries.any { it.contains(target) || target.contains(it) } ||
                prodCodes.any { it.equals(target, ignoreCase = true) }
        }
    }

    // 4. Sort
    val sortOption = SortOption.fromDisplayName(state.sortBy, SortOption.fromDisplayName(defaultSort))
    result = when (sortOption) {
        SortOption.WHEN_ADDED -> {
            result.sortedWith { a, b ->
                val dateA = a.addedAt.orEmpty()
                val dateB = b.addedAt.orEmpty()
                dateB.compareTo(dateA)
            }
        }
        SortOption.FILM_NAME -> {
            result.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
        }
        SortOption.RELEASE_DATE_DESC -> {
            result.sortedByDescending { it.releaseDate }
        }
        SortOption.RELEASE_DATE_ASC -> {
            result.sortedBy { it.releaseDate }
        }
        SortOption.AVERAGE_RATING_DESC -> {
            result.sortedByDescending { it.rating }
        }
        SortOption.AVERAGE_RATING_ASC -> {
            result.sortedBy { it.rating }
        }
        SortOption.FILM_LENGTH_ASC -> {
            result.sortedWith { a, b ->
                val hasA = a.duration > 0
                val hasB = b.duration > 0
                when {
                    hasA && hasB -> a.duration.compareTo(b.duration)
                    hasA -> -1
                    hasB -> 1
                    else -> 0
                }
            }
        }
        SortOption.FILM_LENGTH_DESC -> {
            result.sortedWith { a, b ->
                val hasA = a.duration > 0
                val hasB = b.duration > 0
                when {
                    hasA && hasB -> b.duration.compareTo(a.duration)
                    hasA -> -1
                    hasB -> 1
                    else -> 0
                }
            }
        }
    }

    return result
}

/**
 * Empty State for Filter
 */
@Composable
fun FilterEmptyState(
    onResetFilter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.FilterAltOff,
            contentDescription = null,
            tint = FilmverseLightGray.copy(alpha = 0.5f),
            modifier = Modifier.size(56.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "No films match your filters",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = FilmverseOffWhite
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Try changing or resetting your filters.",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                color = FilmverseLightGray
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onResetFilter,
            colors = ButtonDefaults.buttonColors(
                containerColor = FilmverseCrimsonRed,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = "Reset filter",
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}
