/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

package com.tajemniktv.tajos.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import tajsos.composeapp.generated.resources.JetBrainsMono_Bold
import tajsos.composeapp.generated.resources.JetBrainsMono_ExtraBold
import tajsos.composeapp.generated.resources.JetBrainsMono_ExtraLight
import tajsos.composeapp.generated.resources.JetBrainsMono_Light
import tajsos.composeapp.generated.resources.JetBrainsMono_Medium
import tajsos.composeapp.generated.resources.JetBrainsMono_Regular
import tajsos.composeapp.generated.resources.JetBrainsMono_SemiBold
import tajsos.composeapp.generated.resources.JetBrainsMono_Thin
import tajsos.composeapp.generated.resources.Outfit_Black
import tajsos.composeapp.generated.resources.Outfit_Bold
import tajsos.composeapp.generated.resources.Outfit_ExtraBold
import tajsos.composeapp.generated.resources.Outfit_ExtraLight
import tajsos.composeapp.generated.resources.Outfit_Light
import tajsos.composeapp.generated.resources.Outfit_Medium
import tajsos.composeapp.generated.resources.Outfit_Regular
import tajsos.composeapp.generated.resources.Outfit_SemiBold
import tajsos.composeapp.generated.resources.Outfit_Thin
import tajsos.composeapp.generated.resources.Res
import tajsos.composeapp.generated.resources.SpaceGrotesk_Bold
import tajsos.composeapp.generated.resources.SpaceGrotesk_Light
import tajsos.composeapp.generated.resources.SpaceGrotesk_Medium
import tajsos.composeapp.generated.resources.SpaceGrotesk_Regular

/**
 * Provides the Space Grotesk font family used by the app.
 *
 * The family contains Space Grotesk font resources mapped to their corresponding weights:
 * Light, Regular (Normal), Medium, and Bold.
 *
 * @return A `FontFamily` composed of Space Grotesk fonts with matching `FontWeight` values.
 */
@Composable
fun spaceGroteskFontFamily() =
    FontFamily(
        Font(Res.font.SpaceGrotesk_Light, FontWeight.Light),
        Font(Res.font.SpaceGrotesk_Regular, FontWeight.Normal),
        Font(Res.font.SpaceGrotesk_Medium, FontWeight.Medium),
        Font(Res.font.SpaceGrotesk_Bold, FontWeight.Bold),
    )

/**
 * Provides a FontFamily composed of the Outfit font family across available weight variants.
 *
 * @return A FontFamily containing Outfit font resources mapped to their corresponding `FontWeight` values (Thin through Black).
 */
@Composable
fun outfitFontFamily() =
    FontFamily(
        Font(Res.font.Outfit_Thin, FontWeight.Thin),
        Font(Res.font.Outfit_ExtraLight, FontWeight.ExtraLight),
        Font(Res.font.Outfit_Light, FontWeight.Light),
        Font(Res.font.Outfit_Regular, FontWeight.Normal),
        Font(Res.font.Outfit_Medium, FontWeight.Medium),
        Font(Res.font.Outfit_SemiBold, FontWeight.SemiBold),
        Font(Res.font.Outfit_Bold, FontWeight.Bold),
        Font(Res.font.Outfit_ExtraBold, FontWeight.ExtraBold),
        Font(Res.font.Outfit_Black, FontWeight.Black),
    )

/**
 * Provides a FontFamily composed of JetBrains Mono font resources used by the app.
 *
 * @return A `FontFamily` that maps JetBrains Mono font resources to weights `Thin`, `ExtraLight`, `Light`,
 * `Normal` (Regular), `Medium`, `SemiBold`, `Bold`, and `ExtraBold`.
 */
@Composable
fun jetBrainsMonoFontFamily() =
    FontFamily(
        Font(Res.font.JetBrainsMono_Thin, FontWeight.Thin),
        Font(Res.font.JetBrainsMono_ExtraLight, FontWeight.ExtraLight),
        Font(Res.font.JetBrainsMono_Light, FontWeight.Light),
        Font(Res.font.JetBrainsMono_Regular, FontWeight.Normal),
        Font(Res.font.JetBrainsMono_Medium, FontWeight.Medium),
        Font(Res.font.JetBrainsMono_SemiBold, FontWeight.SemiBold),
        Font(Res.font.JetBrainsMono_Bold, FontWeight.Bold),
        Font(Res.font.JetBrainsMono_ExtraBold, FontWeight.ExtraBold),
    )

/**
 * Provides the app's Material3 typography styles used across TajsOS.
 *
 * Configures font families, weights, sizes, and spacing for standard text style slots
 * (display, headline, title, body, label) and their expressive emphasized variants.
 *
 * @return A `Typography` instance with the configured `TextStyle` entries.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun tajsOSTypography(): Typography {
    val outfit = outfitFontFamily()
    val jetBrainsMono = jetBrainsMonoFontFamily()

    return Typography(
        displayLarge =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                lineHeight = 48.sp,
            ),
        displayMedium =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 40.sp,
            ),
        displaySmall =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 36.sp,
            ),
        headlineLarge =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 40.sp,
            ),
        headlineMedium =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 34.sp,
            ),
        headlineSmall =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 30.sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 28.sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 24.sp,
            ),
        titleSmall =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.5.sp,
                fontSize = 16.sp,
                lineHeight = 26.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 22.sp,
            ),
        bodySmall =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            ),
        labelSmall =
            TextStyle(
                fontFamily = jetBrainsMono,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
                fontSize = 11.sp,
                lineHeight = 16.sp,
            ),
        // Expressive variants
        displayLargeEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                lineHeight = 48.sp,
            ),
        displayMediumEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 40.sp,
            ),
        displaySmallEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 36.sp,
            ),
        headlineLargeEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 40.sp,
            ),
        headlineMediumEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 34.sp,
            ),
        headlineSmallEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 30.sp,
            ),
        titleLargeEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 28.sp,
            ),
        titleMediumEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 24.sp,
            ),
        titleSmallEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        bodyLargeEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 26.sp,
            ),
        bodyMediumEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 22.sp,
            ),
        bodySmallEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            ),
        labelLargeEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        labelMediumEmphasized =
            TextStyle(
                fontFamily = outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            ),
        labelSmallEmphasized =
            TextStyle(
                fontFamily = jetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 16.sp,
            ),
    )
}
