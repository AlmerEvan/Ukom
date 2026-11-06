package com.example.filmversefe.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Ukuran chip info.
 * - [Medium]: Digunakan di MovieDetailScreen (AssistChip bawaan Material3).
 * - [Small]: Digunakan di Card Coming Soon (kompak 20dp, outline border, font 10sp).
 */
enum class ChipSize {
    Small,
    Medium
}

/**
 * Chip outline terpadu FILMVERSE.
 *
 * Mengikuti token desain MovieDetailScreen:
 * - Border: 1.dp MaterialTheme.colorScheme.outline
 * - Sudut membulat proporsional
 * - Teks onSurface
 * - Latar transparan (outline)
 */
@Composable
fun InfoChip(
    label: String,
    modifier: Modifier = Modifier,
    size: ChipSize = ChipSize.Medium
) {
    when (size) {
        ChipSize.Medium -> {
            AssistChip(
                onClick = {},
                label = { Text(label) },
                modifier = modifier
            )
        }
        ChipSize.Small -> {
            Box(
                modifier = modifier
                    .height(19.dp)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(5.dp)
                    )
                    .background(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(5.dp)
                    )
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Baris chip genre 1 baris yang responsif dengan lebar terukur.
 * Menampilkan genre sebanyak yang muat di lebar card; sisanya diringkas menjadi chip "+N".
 * Menjamin tidak ada chip terpotong separuh dan minimal 1 chip genre tampil.
 */
@Composable
fun ComingSoonGenreChipsRow(
    genres: List<String>,
    modifier: Modifier = Modifier,
    spacing: Dp = 4.dp
) {
    if (genres.isEmpty()) return

    SubcomposeLayout(modifier = modifier.fillMaxWidth()) { constraints ->
        val maxWidth = constraints.maxWidth
        val spacingPx = spacing.roundToPx()

        // Ukur semua chip genre dengan minWidth = 0
        val allPlaceables = genres.mapIndexed { index, genre ->
            subcompose("genre_$index") {
                InfoChip(label = genre, size = ChipSize.Small)
            }.first().measure(constraints.copy(minWidth = 0))
        }

        val totalWidthAll = allPlaceables.sumOf { it.width } + ((genres.size - 1) * spacingPx)

        if (totalWidthAll <= maxWidth) {
            // Semua muat di 1 baris
            val rowHeight = allPlaceables.maxOfOrNull { it.height } ?: 0
            layout(maxWidth, rowHeight) {
                var x = 0
                allPlaceables.forEach { placeable ->
                    placeable.placeRelative(x, 0)
                    x += placeable.width + spacingPx
                }
            }
        } else {
            // Tidak semua muat, coba k genre (dari k = size-1 turun ke 1) ditambah chip "+N"
            var chosenPlaceables: List<Placeable> = listOf(allPlaceables.first())
            var plusPlaceable: Placeable? = null

            for (k in (genres.size - 1) downTo 1) {
                val remainingCount = genres.size - k
                val plusBadge = subcompose("plus_$remainingCount") {
                    InfoChip(label = "+$remainingCount", size = ChipSize.Small)
                }.first().measure(constraints.copy(minWidth = 0))

                val sublistPlaceables = allPlaceables.take(k)
                val requiredWidth = sublistPlaceables.sumOf { it.width } + (k * spacingPx) + plusBadge.width

                if (requiredWidth <= maxWidth || k == 1) {
                    chosenPlaceables = sublistPlaceables
                    plusPlaceable = plusBadge

                    // Jika bahkan chip pertama + "+N" melebihi maxWidth, batasi lebar chip pertama
                    if (k == 1) {
                        val availableForFirst = (maxWidth - plusBadge.width - spacingPx).coerceAtLeast(0)
                        if (chosenPlaceables.first().width > availableForFirst && availableForFirst > 0) {
                            chosenPlaceables = listOf(
                                subcompose("genre_first_constrained") {
                                    InfoChip(label = genres.first(), size = ChipSize.Small)
                                }.first().measure(constraints.copy(minWidth = 0, maxWidth = availableForFirst))
                            )
                        }
                    }
                    break
                }
            }

            val rowHeight = maxOf(
                chosenPlaceables.maxOfOrNull { it.height } ?: 0,
                plusPlaceable?.height ?: 0
            )

            layout(maxWidth, rowHeight) {
                var x = 0
                chosenPlaceables.forEach { placeable ->
                    placeable.placeRelative(x, 0)
                    x += placeable.width + spacingPx
                }
                plusPlaceable?.placeRelative(x, 0)
            }
        }
    }
}

/**
 * Baris chip berdampingan: Tanggal Rilis ("Release: 20 Nov 2026") dan Days Left ("19 days left").
 * Jika lebar tidak cukup pada layar sempit/font besar, label "Release:" dihilangkan secara otomatis
 * ("20 Nov 2026") agar kedua informasi tetap terbaca penuh dalam 1 baris tanpa terpotong.
 */
@Composable
fun ComingSoonDateChipsRow(
    releaseDateText: String,
    daysLeftText: String?,
    modifier: Modifier = Modifier,
    spacing: Dp = 4.dp
) {
    SubcomposeLayout(modifier = modifier.fillMaxWidth()) { constraints ->
        val maxWidth = constraints.maxWidth
        val spacingPx = spacing.roundToPx()

        if (daysLeftText == null) {
            val placeable = subcompose("full_date") {
                InfoChip(label = "Release: $releaseDateText", size = ChipSize.Small)
            }.first().measure(constraints.copy(minWidth = 0))

            layout(maxWidth, placeable.height) {
                placeable.placeRelative(0, 0)
            }
        } else {
            // Ukur days left chip (prioritas utama)
            val daysLeftPlaceable = subcompose("days_left") {
                InfoChip(label = daysLeftText, size = ChipSize.Small)
            }.first().measure(constraints.copy(minWidth = 0))

            // Coba full: "Release: 20 Nov 2026"
            val fullDatePlaceable = subcompose("full_date") {
                InfoChip(label = "Release: $releaseDateText", size = ChipSize.Small)
            }.first().measure(constraints.copy(minWidth = 0))

            val totalFullWidth = fullDatePlaceable.width + spacingPx + daysLeftPlaceable.width

            val datePlaceable = if (totalFullWidth <= maxWidth) {
                fullDatePlaceable
            } else {
                // Ringkaskan dengan menghilangkan "Release:"
                subcompose("short_date") {
                    InfoChip(label = releaseDateText, size = ChipSize.Small)
                }.first().measure(constraints.copy(minWidth = 0))
            }

            val rowHeight = maxOf(datePlaceable.height, daysLeftPlaceable.height)

            layout(maxWidth, rowHeight) {
                datePlaceable.placeRelative(0, 0)
                daysLeftPlaceable.placeRelative(datePlaceable.width + spacingPx, 0)
            }
        }
    }
}
