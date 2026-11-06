package com.example.filmversefe

import androidx.compose.ui.graphics.Color
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class ComingSoonContrastTest {

    /**
     * WCAG 2.1 relative luminance calculation formula
     */
    private fun calculateLuminance(color: Color): Double {
        fun channelLuminance(value: Float): Double {
            val v = value.toDouble()
            return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        }
        val r = channelLuminance(color.red)
        val g = channelLuminance(color.green)
        val b = channelLuminance(color.blue)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    /**
     * WCAG 2.1 contrast ratio formula: (L1 + 0.05) / (L2 + 0.05) where L1 is lighter
     */
    private fun contrastRatio(colorA: Color, colorB: Color): Double {
        val lA = calculateLuminance(colorA)
        val lB = calculateLuminance(colorB)
        val lighter = max(lA, lB)
        val darker = min(lA, lB)
        return (lighter + 0.05) / (darker + 0.05)
    }

    @Test
    fun percentageBadge_textToBoxContrast_exceedsWcagRequirement() {
        val textColor = FilmverseMidnightBlack // #0A0E17
        val boxColor = FilmverseOffWhite      // #F5F5F5

        val ratio = contrastRatio(textColor, boxColor)

        // WCAG AA requirement for normal text is 4.5:1
        assertTrue("Text to box contrast ratio ($ratio) must be >= 4.5:1", ratio >= 4.5)
        // MidnightBlack on OffWhite typically achieves ~17.8:1
        assertTrue("Expected ultra high contrast (> 15:1) for readability", ratio > 15.0)
    }

    @Test
    fun percentageBadge_boxToCardContrast_exceedsWcagRequirement() {
        val boxColor = FilmverseOffWhite           // #F5F5F5
        val cardColor = FilmverseDarkSlateGray      // #1A1F2E

        val ratio = contrastRatio(boxColor, cardColor)

        // WCAG UI component requirement is 3.0:1
        assertTrue("Box to card background contrast ratio ($ratio) must be >= 3.0:1", ratio >= 3.0)
        // OffWhite on DarkSlateGray typically achieves ~15.2:1
        assertTrue("Expected high contrast (> 10:1) for card distinction", ratio > 10.0)
    }

    @Test
    fun percentageBadge_clampedOffset_neverOutOfBounds() {
        val totalWidth = 200f
        val badgeWidth = 32f

        fun clampOffset(progress: Float): Float {
            val fillWidth = totalWidth * progress
            val tepiKananKotak = maxOf(fillWidth, badgeWidth)
            return (tepiKananKotak - badgeWidth).coerceIn(0f, (totalWidth - badgeWidth).coerceAtLeast(0f))
        }

        // 0% progress: badge right edge pinned to badgeWidth, left edge stays at 0f (left flush)
        assertEquals(0f, clampOffset(0f), 0.001f)

        // 100% progress: badge stays at totalWidth - badgeWidth (right flush, not overflowing)
        assertEquals(totalWidth - badgeWidth, clampOffset(1f), 0.001f)

        // Intermediate progress: stays strictly within [0, totalWidth - badgeWidth]
        for (i in 0..100) {
            val progress = i / 100f
            val offset = clampOffset(progress)
            assertTrue("Offset $offset must be >= 0 for progress $progress", offset >= 0f)
            assertTrue("Offset $offset must be <= ${totalWidth - badgeWidth} for progress $progress", offset <= totalWidth - badgeWidth)
        }
    }

    @Test
    fun percentageBadge_highProgress_leavesUnfilledTrackVisible() {
        val totalWidth = 200f
        val badgeWidth = 32f
        val progress = 0.98f

        val fillWidth = totalWidth * progress // 196f
        val tepiKananKotak = maxOf(fillWidth, badgeWidth) // 196f
        val tepiKiriKotak = (tepiKananKotak - badgeWidth).coerceIn(0f, totalWidth - badgeWidth) // 164f

        // Right edge of badge must be exactly at fillWidth
        assertEquals(fillWidth, tepiKananKotak, 0.001f)
        // Left edge of badge must be at 164f
        assertEquals(164f, tepiKiriKotak, 0.001f)
        // Track between tepiKananKotak and totalWidth must remain visible (> 0)
        assertTrue("Remaining unfilled track must be visible", totalWidth - tepiKananKotak > 0f)
        assertEquals(4f, totalWidth - tepiKananKotak, 0.001f)
    }

    @Test
    fun imageLoaderUtils_normalizesLocalhostUrl() {
        val originalBase = RetrofitClient.baseUrl
        try {
            RetrofitClient.baseUrl = "http://192.168.43.26:8000/api/"

            val localUrl = "http://127.0.0.1:8000/storage/uploads/posters/test.jpg"
            val normalized = ImageLoaderUtils.normalizeUrl(localUrl)
            assertEquals("http://192.168.43.26:8000/storage/uploads/posters/test.jpg", normalized)

            val relativeUrl = "/storage/uploads/posters/test.jpg"
            val normalizedRelative = ImageLoaderUtils.normalizeUrl(relativeUrl)
            assertEquals("http://192.168.43.26:8000/storage/uploads/posters/test.jpg", normalizedRelative)

            val tmdbUrl = "https://image.tmdb.org/t/p/w500/abc.jpg"
            val normalizedTmdb = ImageLoaderUtils.normalizeUrl(tmdbUrl)
            assertEquals("https://image.tmdb.org/t/p/w500/abc.jpg", normalizedTmdb)
        } finally {
            RetrofitClient.baseUrl = originalBase
        }
    }
}
