/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

package com.tajemniktv.tajos.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * TajsOS Color Palette - Life Atlas
 *
 * This file contains the raw color definitions for the TajsOS design system.
 * Avoid using these directly in UI components; prefer [TajsOSTheme] tokens
 * to ensure reactive theme switching and consistency.
 *
 * Design principles in DESIGN.md
 */

internal val AtlasEvergreen = Color(0xFF236B5D)
internal val AtlasEvergreenDark = Color(0xFF90CFBD)
internal val PrimaryPurple = Color(0xFFD3BFFF)
internal val PrimaryPurpleDim = Color(0xFF8455EF)
internal val DeepBackground = Color(0xFF182521)
internal val DarkSidebarBackground = Color(0xFF22322C)
internal val SurfaceDark = Color(0xFF20312A)
internal val SurfaceContainerLowest = Color(0xFF182521)
internal val SurfaceContainerLow = Color(0xFF22322C)
internal val SurfaceContainerHigh = Color(0xFF30463B)
internal val SurfaceContainerHighest = Color(0xFF3C5448)
internal val TextPrimary = Color(0xFFE7F0EA)
internal val TextMuted = Color(0xFFA5BAB0)

// Accents
val AccentMagenta = Color(0xFFFF6FAE)
val AccentAmber = Color(0xFFF4B740)
val AccentGreen = Color(0xFF30D158)
val AccentRed = Color(0xFFFF5A7A)
val AccentBlue = Color(0xFF6EA8FF)
val AccentCyan = Color(0xFF22D3EE)

// Standard Accent Options (matched with Settings UI)
val PaletteAccentPurple = Color(0xFFD3BFFF)
val PaletteAccentBlue = Color(0xFF60A5FA)
val PaletteAccentRose = Color(0xFFFB7185)
val PaletteAccentAmber = Color(0xFFFBBF24)
val PaletteAccentGreen = Color(0xFF34D399)

// Life Atlas light palette
internal val LightBackground = Color(0xFFF2F5F3)
internal val LightSurface = Color(0xFFFFFFFF)
internal val LightSurfaceLowest = Color(0xFFF2F5F3)
internal val LightSurfaceLow = Color(0xFFFFFFFF)
internal val LightSurfaceHigh = Color(0xFFEDF3EF)
internal val LightSurfaceHighest = Color(0xFFE4EDE7)
internal val LightTextPrimary = Color(0xFF203B36)
internal val LightTextMuted = Color(0xFF5E7069)
internal val LightBorder = Color(0xFFD9E2DC).copy(alpha = 0.5f)
internal val LightOutlineVariant = Color(0xFFD9E2DC).copy(alpha = 0.25f)

// Legacy aliases kept for compatibility with [TajsOSColors] mapping.
internal val AccentSuccess = AccentGreen
internal val AccentError = AccentRed
internal val SubtleBorder = Color(0xFF425B4E)
internal val OutlineVariant = Color(0xFF354D41)
