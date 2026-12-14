package com.example.filmversefe.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay

/** Interval geser otomatis section Trending Now (disamakan dengan section lain: 5 detik) */
const val AUTO_SLIDE_INTERVAL_TRENDING_MS = 5_000L

/**
 * Reusable auto-slide effect for Compose HorizontalPager.
 *
 * Rules:
 * - Slides every [intervalMs] milliseconds to currentPage + 1.
 * - Pauses when the screen/app is not in Lifecycle RESUMED state.
 * - Resets interval countdown if user interacts/swipes (detected via pagerState.isScrollInProgress).
 * - Can be manually reset via [resetKey] (e.g. when dialogs or buttons are pressed).
 * - Does not run if [enabled] is false or [pageCount] <= 1.
 */
@Composable
fun AutoSlidePagerEffect(
    pagerState: PagerState,
    pageCount: Int,
    intervalMs: Long,
    enabled: Boolean = true,
    resetKey: Any? = null
) {
    if (!enabled || pageCount <= 1) return

    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(pagerState, pageCount, intervalMs, enabled, resetKey, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                var elapsed = 0L
                val pollStep = 100L
                while (elapsed < intervalMs) {
                    delay(pollStep)
                    if (pagerState.isScrollInProgress) {
                        elapsed = 0L
                    } else {
                        elapsed += pollStep
                    }
                }

                if (!pagerState.isScrollInProgress) {
                    try {
                        pagerState.animateScrollToPage(
                            page = pagerState.currentPage + 1,
                            animationSpec = tween(
                                durationMillis = 600,
                                easing = FastOutSlowInEasing
                            )
                        )
                    } catch (_: Exception) {
                        // Ignore cancellation on user touch during scroll
                    }
                }
            }
        }
    }
}
