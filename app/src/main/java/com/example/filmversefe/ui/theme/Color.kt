package com.example.filmversefe.ui.theme

import androidx.compose.ui.graphics.Color

// ========== FILMVERSE COLOR SYSTEM - MODERN DARK CINEMATIC THEME ==========
// Design Rule: Use these colors throughout the entire app for a premium, modern look

/**
 * PRIMARY COLOR - Deep Black with blue tint
 * Usage: Main background, app base color
 */
val FilmverseMidnightBlack = Color(0xFF0A0E17)

/**
 * SURFACE COLOR - Dark Slate with subtle warmth
 * Usage: Cards, surfaces, secondary backgrounds
 */
val FilmverseDarkSlateGray = Color(0xFF1A1F2E)

/**
 * ACCENT COLOR - Vibrant Crimson Red
 * Usage: Primary CTA, active states, highlights, ratings
 */
val FilmverseCrimsonRed = Color(0xFFE50914)

/**
 * TEXT COLOR - Pure White
 * Usage: All text, icons, foreground elements
 */
val FilmverseOffWhite = Color(0xFFF5F5F5)

// ========== DERIVED COLORS (FROM 4 BASE COLORS) ==========
// These are variations of the main colors for different states

/** Light Gray - for secondary text */
val FilmverseLightGray = Color(0xFF9CA3AF)

/** Muted Gray - for disabled states */
val FilmverseMutedGray = Color(0xFF6B7280)

/** Surface Variant - slightly lighter than dark gray for layered cards */
val FilmverseSurfaceVariant = Color(0xFF252A3B)

/** Border color - subtle gray for dividers */
val FilmverseBorder = Color(0xFF374151)

/** Overlay - semi-transparent black for modals */
val FilmverseOverlay = Color(0xCC0A0E17)

/** Dark Gray - for secondary surfaces */
val FilmverseDarkGray = Color(0xFF2E2E2E)

// DEPRECATED - DO NOT USE THESE COLORS
@Deprecated("Use FilmverseCrimsonRed instead")
val FilmverseCinemaGold = FilmverseCrimsonRed

@Deprecated("Use FilmverseCrimsonRed instead")
val FilmverseSuccess = FilmverseCrimsonRed

@Deprecated("Use FilmverseCrimsonRed instead")
val FilmverseWarning = FilmverseCrimsonRed

@Deprecated("Use FilmverseCrimsonRed instead")
val FilmverseError = FilmverseCrimsonRed