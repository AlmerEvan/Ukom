package com.example.filmversefe.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.filmversefe.ui.theme.FilmverseOffWhite

private val DefaultEmptyStarColor = FilmverseOffWhite.copy(alpha = 0.18f)

/**
 * Komponen shared rating 5 bintang:
 * - Ukuran bintang 41dp, celah 4dp antar bintang
 * - Bintang kosong: abu gelap
 * - Bintang penuh: StarGold (#FFC107)
 * - Bintang setengah: bentuk bintang ukuran penuh yang terpotong 50% di sebelah kiri
 *   menggunakan clipRect (tanpa perbedaan ukuran/skala/posisi)
 * - Tap logika: tap N -> N penuh; tap lagi -> N - 0.5; tap lagi -> 0 (hapus)
 */
@Composable
fun FilmverseStarRatingPicker(
    rating: Float,
    onRatingChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
    starSize: Dp = 41.dp,
    gap: Dp = 4.dp,
    activeColor: Color = StarGold,
    emptyColor: Color = DefaultEmptyStarColor
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
        verticalAlignment     = Alignment.CenterVertically,
        modifier              = modifier
    ) {
        for (i in 1..5) {
            val full = i.toFloat()
            val half = i - 0.5f

            val isFull = rating >= full
            val isHalf = rating == half

            Box(
                modifier = Modifier
                    .size(starSize)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication        = null
                    ) {
                        when {
                            rating == full -> onRatingChanged(half) // N -> N - 0.5
                            rating == half -> onRatingChanged(0f)   // N - 0.5 -> 0
                            else           -> onRatingChanged(full) // N
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                // Layer 1: Bintang kosong ukuran penuh di latar belakang
                Icon(
                    imageVector        = Icons.Filled.Star,
                    contentDescription = null,
                    tint               = emptyColor,
                    modifier           = Modifier.size(starSize)
                )

                // Layer 2: Bintang penuh jika rating >= full
                if (isFull) {
                    Icon(
                        imageVector        = Icons.Filled.Star,
                        contentDescription = null,
                        tint               = activeColor,
                        modifier           = Modifier.size(starSize)
                    )
                } else if (isHalf) {
                    // Layer 3: Bintang setengah ukuran penuh, terpotong persis 50% di sebelah kiri
                    Icon(
                        imageVector        = Icons.Filled.Star,
                        contentDescription = null,
                        tint               = activeColor,
                        modifier           = Modifier
                            .size(starSize)
                            .drawWithContent {
                                clipRect(
                                    left   = 0f,
                                    top    = 0f,
                                    right  = size.width / 2f,
                                    bottom = size.height
                                ) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                    )
                }
            }
        }
    }
}
