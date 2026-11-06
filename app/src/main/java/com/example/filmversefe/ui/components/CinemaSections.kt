package com.example.filmversefe.ui.components

import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.reminder.ReminderPreferences
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToInt

/** Interval geser otomatis section In Cinema (default 5 detik) */
const val AUTO_SLIDE_INTERVAL_IN_CINEMA_MS = 5_000L

/** Interval geser otomatis section Coming Soon (default 6 detik) */
const val AUTO_SLIDE_INTERVAL_COMING_SOON_MS = 6_000L

/** Lebar & tinggi poster mandiri Coming Soon (rasio 2:3, sama dengan Watchlist) */
private val COMING_SOON_POSTER_WIDTH = 105.dp
private val COMING_SOON_POSTER_HEIGHT = 158.dp

// ==========================================
// SECTION 1: IN CINEMA (NOW PLAYING)
// ==========================================

/**
 * Section "In Cinema":
 * Menampilkan film yang sedang tayang di bioskop, 3 poster per halaman.
 * Bergeser otomatis (looping 1 -> 2 -> 1) tanpa tombol panah.
 * Swipe manual tetap bisa; interaksi mereset timer auto-slide.
 */
@Composable
fun InCinemaSection(
    films: List<Film>,
    isLoading: Boolean,
    onFilmClick: (Film) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isLoading && films.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        // Section Header: outline tiket identik gaya Trending & Top 10
        HomeSectionHeader(
            title = "In Cinema",
            icon = {
                Icon(
                    imageVector = Icons.Outlined.ConfirmationNumber,
                    contentDescription = "In Cinema",
                    tint = FilmverseCrimsonRed,
                    modifier = Modifier.size(24.dp)
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            InCinemaSkeleton()
            return
        }

        val pageCount = if (films.size > 3) 2 else 1
        val isLooping = films.size > 3
        val virtualCount = if (isLooping) 10_000 else 1
        val initialPage = if (isLooping) (10_000 / 2) - ((10_000 / 2) % pageCount) else 0

        val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { virtualCount })

        // Auto-slide effect (tanpa tombol panah manual)
        AutoSlidePagerEffect(
            pagerState = pagerState,
            pageCount = pageCount,
            intervalMs = AUTO_SLIDE_INTERVAL_IN_CINEMA_MS,
            enabled = isLooping
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val pageIndex = page % pageCount
                val pageFilms = films.drop(pageIndex * 3).take(3)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pageFilms.forEach { film ->
                        Box(modifier = Modifier.weight(1f)) {
                            PosterGridCard(
                                title = film.title,
                                posterUrl = film.posterUrl,
                                onClick = { onFilmClick(film) },
                                showTitle = false
                            )
                        }
                    }
                    repeat(3 - pageFilms.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/**
 * Skeleton shimmer loading untuk In Cinema (3 kartu poster modern)
 */
@Composable
fun InCinemaSkeleton() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(3) {
            Box(modifier = Modifier.weight(1f)) {
                PosterCardSkeleton()
            }
        }
    }
}

// ==========================================
// SECTION 2: COMING SOON
// ==========================================

/**
 * Section "Coming Soon":
 * Layout: Poster terpisah (kiri) + Card Info (kanan).
 * Pager bergeser otomatis (looping film 1 -> 2 -> 3 -> 1).
 */
@Composable
fun ComingSoonSection(
    films: List<Film>,
    isLoading: Boolean,
    onFilmClick: (Film) -> Unit,
    onToggleReminder: (Film) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isLoading && films.isEmpty()) return

    Column(modifier = modifier.fillMaxWidth()) {
        // Section Header: outline jam identik gaya Trending & Top 10
        HomeSectionHeader(
            title = "Coming Soon",
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = "Coming Soon",
                    tint = FilmverseCrimsonRed,
                    modifier = Modifier.size(24.dp)
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            ComingSoonSkeleton()
            return
        }

        val pageCount = films.size
        val isLooping = pageCount > 1
        val virtualCount = if (isLooping) 10_000 else 1
        val initialPage = if (isLooping) (10_000 / 2) - ((10_000 / 2) % pageCount) else 0

        val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { virtualCount })
        var userInteractionCount by remember { mutableIntStateOf(0) }

        // Auto-slide effect untuk Coming Soon
        AutoSlidePagerEffect(
            pagerState = pagerState,
            pageCount = pageCount,
            intervalMs = AUTO_SLIDE_INTERVAL_COMING_SOON_MS,
            enabled = isLooping,
            resetKey = userInteractionCount
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) { page ->
            val filmIndex = page % pageCount
            val film = films[filmIndex]
            ComingSoonItemRow(
                film = film,
                onFilmClick = { onFilmClick(film) },
                onToggleReminder = { onToggleReminder(film) },
                onUserInteract = { userInteractionCount++ }
            )
        }
    }
}

/**
 * Single Item Coming Soon:
 * Poster mandiri di kiri + Card info di kanan (tinggi rata atas-bawah).
 */
@Composable
private fun ComingSoonItemRow(
    film: Film,
    onFilmClick: () -> Unit,
    onToggleReminder: () -> Unit,
    onUserInteract: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { ReminderPreferences(context) }
    val isRemindedLocally = prefs.isReminded(film.id) || film.isReminded

    // Permission launcher untuk Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        onUserInteract()
        if (isGranted) {
            onToggleReminder()
        } else {
            Toast.makeText(
                context,
                "Please allow notifications to receive release reminders",
                Toast.LENGTH_SHORT
            ).show()
            onToggleReminder()
        }
    }

    val handleReminderClick = {
        onUserInteract()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val status = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            )
            if (status == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                onToggleReminder()
            } else {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            onToggleReminder()
        }
    }

    // Hitung progress countdown
    val today = LocalDate.now()
    val announcedDate = parseLocalDate(film.announcedAt)
    val releaseDate = parseLocalDate(film.releaseDate)

    val hasValidCountdown = announcedDate != null && releaseDate != null && !announcedDate.isAfter(releaseDate)
    val progress = if (hasValidCountdown) {
        val totalSpanDays = ChronoUnit.DAYS.between(announcedDate, releaseDate).coerceAtLeast(1)
        val elapsedDays = ChronoUnit.DAYS.between(announcedDate, today).coerceAtLeast(0)
        (elapsedDays.toFloat() / totalSpanDays.toFloat()).coerceIn(0f, 1f)
    } else null

    val daysLeft = if (releaseDate != null) ChronoUnit.DAYS.between(today, releaseDate) else null
    val daysLeftText = when {
        daysLeft == null -> null
        daysLeft > 1L -> "$daysLeft days left"
        daysLeft == 1L -> "1 day left"
        daysLeft == 0L -> "Releasing today"
        else -> "Out now"
    }

    val releaseFormatted = formatDisplayDate(film.releaseDate)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Poster mandiri (kiri): komponen poster sama dengan WatchlistScreen
        Box(
            modifier = Modifier
                .width(COMING_SOON_POSTER_WIDTH)
                .height(COMING_SOON_POSTER_HEIGHT)
        ) {
            PosterGridCard(
                title = film.title,
                posterUrl = film.posterUrl,
                onClick = onFilmClick,
                showTitle = false,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 2. Card info mandiri (kanan): tinggi disamakan persis dengan poster
        Card(
            modifier = Modifier
                .weight(1f)
                .height(COMING_SOON_POSTER_HEIGHT)
                .semantics { contentDescription = film.title },
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, FilmverseBorder.copy(alpha = 0.85f)),
            colors = CardDefaults.cardColors(containerColor = FilmverseDarkSlateGray),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Judul: WAJIB 1 baris untuk semua film, dipotong elipsis bila tidak muat
                Text(
                    text = film.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.1.sp
                    ),
                    color = FilmverseOffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false
                )

                // 2. Baris chip genre (1 baris responsif dengan lebar terukur + chip "+N")
                ComingSoonGenreChipsRow(genres = film.genres)

                // 3. Garis progres countdown + kotak persen
                if (progress != null) {
                    CountdownProgressBar(
                        progress = progress,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 4. Baris chip berdampingan: tanggal rilis & days left (1 baris tanpa "•")
                ComingSoonDateChipsRow(
                    releaseDateText = releaseFormatted,
                    daysLeftText = daysLeftText
                )

                // 5. Tombol "Remind Me" di tengah (proporsional, minimalis, gaya font "No review(s)")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = handleReminderClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val remindColor = if (isRemindedLocally) FilmverseCrimsonRed else Color.White

                        Icon(
                            imageVector = if (isRemindedLocally) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                            contentDescription = "Remind Me",
                            tint = remindColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isRemindedLocally) "Reminded" else "Remind Me",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 12.5.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = 0.2.sp,
                                color = remindColor
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Garis progres countdown + kotak persen.
 *
 * Menggunakan Compose Layout sinkron (bukan SubcomposeLayout / BoxWithConstraints)
 * sehingga posisi, track, dan teks persen terukur dan ter-render sempurna sejak frame pertama (cold start).
 * Tepi kanan kotak sejajar dengan titik progres, menutupi bagian merah ke kiri,
 * sehingga sisa track di sebelah kanan selalu terlihat pada progres tinggi (mis. 98%).
 */
@Composable
private fun CountdownProgressBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val percentage = (progress * 100).roundToInt().coerceIn(0, 100)
    val clampedProgress = progress.coerceIn(0f, 1f)

    Layout(
        content = {
            // Child 0: Track background line (full width, 3dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(Color.White.copy(alpha = 0.15f))
            )
            // Child 1: Progress filled line (fraction, 3dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(FilmverseCrimsonRed)
            )
            // Child 2: Percentage badge (fixed 32dp width, 15dp height)
            Box(
                modifier = Modifier
                    .width(32.dp)
                    .height(15.dp)
                    .background(
                        color = FilmverseOffWhite,
                        shape = RoundedCornerShape(3.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = FilmverseDarkSlateGray,
                        shape = RoundedCornerShape(3.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                CompositionLocalProvider(LocalContentColor provides FilmverseMidnightBlack) {
                    Text(
                        text = "$percentage%",
                        style = TextStyle(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = FilmverseMidnightBlack,
                            textAlign = TextAlign.Center,
                            fontFeatureSettings = "tnum",
                            platformStyle = PlatformTextStyle(
                                includeFontPadding = false
                            ),
                            lineHeightStyle = LineHeightStyle(
                                alignment = LineHeightStyle.Alignment.Center,
                                trim = LineHeightStyle.Trim.Both
                            )
                        ),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .height(15.dp)
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight.coerceAtLeast(15.dp.roundToPx())

        // Measure track background
        val trackPlaceable = measurables[0].measure(
            constraints.copy(
                minWidth = width,
                maxWidth = width,
                minHeight = 3.dp.roundToPx(),
                maxHeight = 3.dp.roundToPx()
            )
        )

        // Measure progress fill
        val fillWidth = (width * clampedProgress).roundToInt()
        val fillPlaceable = measurables[1].measure(
            constraints.copy(
                minWidth = fillWidth,
                maxWidth = fillWidth,
                minHeight = 3.dp.roundToPx(),
                maxHeight = 3.dp.roundToPx()
            )
        )

        // Measure fixed badge
        val badgePlaceable = measurables[2].measure(
            constraints.copy(
                minWidth = 32.dp.roundToPx(),
                maxWidth = 32.dp.roundToPx(),
                minHeight = 15.dp.roundToPx(),
                maxHeight = 15.dp.roundToPx()
            )
        )

        val badgeWidthPx = badgePlaceable.width
        val posisiUjungProgres = fillWidth
        val tepiKananKotakPx = maxOf(posisiUjungProgres, badgeWidthPx)
        val tepiKiriKotakPx = (tepiKananKotakPx - badgeWidthPx).coerceIn(0, maxOf(0, width - badgeWidthPx))

        val trackY = (height - trackPlaceable.height) / 2
        val badgeY = (height - badgePlaceable.height) / 2

        layout(width, height) {
            trackPlaceable.placeRelative(0, trackY)
            fillPlaceable.placeRelative(0, trackY)
            badgePlaceable.placeRelative(tepiKiriKotakPx, badgeY)
        }
    }
}

/**
 * Skeleton shimmer loading untuk Coming Soon (blok poster & blok info terpisah)
 */
@Composable
fun ComingSoonSkeleton() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Blok poster skeleton
        Box(
            modifier = Modifier
                .width(COMING_SOON_POSTER_WIDTH)
                .height(COMING_SOON_POSTER_HEIGHT)
        ) {
            PosterCardSkeleton()
        }

        // Blok card info skeleton
        Card(
            modifier = Modifier
                .weight(1f)
                .height(COMING_SOON_POSTER_HEIGHT),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, FilmverseBorder.copy(alpha = 0.65f)),
            colors = CardDefaults.cardColors(containerColor = FilmverseDarkSlateGray),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Judul placeholder
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(14.dp),
                    shape = RoundedCornerShape(4.dp)
                )

                // Chip genre placeholder
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    ShimmerBox(
                        modifier = Modifier
                            .width(48.dp)
                            .height(19.dp),
                        shape = RoundedCornerShape(5.dp)
                    )
                    ShimmerBox(
                        modifier = Modifier
                            .width(56.dp)
                            .height(19.dp),
                        shape = RoundedCornerShape(5.dp)
                    )
                }

                // Garis progress placeholder
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    shape = RoundedCornerShape(1.5.dp)
                )

                // Chip tanggal & countdown placeholder
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    ShimmerBox(
                        modifier = Modifier
                            .width(72.dp)
                            .height(19.dp),
                        shape = RoundedCornerShape(5.dp)
                    )
                    ShimmerBox(
                        modifier = Modifier
                            .width(58.dp)
                            .height(19.dp),
                        shape = RoundedCornerShape(5.dp)
                    )
                }

                // Tombol remind placeholder
                ShimmerBox(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(90.dp)
                        .height(18.dp),
                    shape = RoundedCornerShape(4.dp)
                )
            }
        }
    }
}

// ==========================================
// DATE HELPERS
// ==========================================

private fun parseLocalDate(dateStr: String?): LocalDate? {
    if (dateStr.isNullOrBlank()) return null
    return try {
        LocalDate.parse(dateStr.take(10))
    } catch (e: DateTimeParseException) {
        null
    }
}

private fun formatDisplayDate(dateStr: String?): String {
    val date = parseLocalDate(dateStr) ?: return dateStr ?: "-"
    val formatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
    return date.format(formatter)
}
