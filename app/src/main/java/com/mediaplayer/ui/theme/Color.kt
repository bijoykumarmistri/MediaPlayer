package com.mediaplayer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

// ============================================================================
// Material 3 Expressive Dynamic Palette Accessors
// Dynamically resolve to the active MaterialTheme.colorScheme roles.
// ============================================================================

val AudiophileCyan: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.primary

val AudiophileGold: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.tertiary

val AudiophileGoldDark: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.tertiary

val AudiophileGreen: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.secondary

val AudiophilePurple: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.tertiary

val AudiophilePink: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.secondary

val OledBlack: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.surfaceContainerLowest

val OledSurface: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.surface

val OledSurfaceVariant: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.surfaceVariant

val OledSurfaceContainer: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.surfaceContainer

val OledBorder: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.outlineVariant

// ============================================================================
// Brand Fallback Palettes (Android < 12 or when Dynamic Color is unavailable)
// ============================================================================

// Dark Tonal Palette
val BrandDarkPrimary = Color(0xFF9ECAFF)
val BrandDarkOnPrimary = Color(0xFF003258)
val BrandDarkPrimaryContainer = Color(0xFF00497D)
val BrandDarkOnPrimaryContainer = Color(0xFFD1E4FF)

val BrandDarkSecondary = Color(0xFFBAC8DB)
val BrandDarkOnSecondary = Color(0xFF243140)
val BrandDarkSecondaryContainer = Color(0xFF3B4858)
val BrandDarkOnSecondaryContainer = Color(0xFFD6E4F7)

val BrandDarkTertiary = Color(0xFFD6BEE5)
val BrandDarkOnTertiary = Color(0xFF3B2948)
val BrandDarkTertiaryContainer = Color(0xFF524060)
val BrandDarkOnTertiaryContainer = Color(0xFFF2DAFF)

val BrandDarkError = Color(0xFFFFB4AB)
val BrandDarkOnError = Color(0xFF690005)
val BrandDarkErrorContainer = Color(0xFF93000A)
val BrandDarkOnErrorContainer = Color(0xFFFFDAD6)

val BrandDarkBackground = Color(0xFF101318)
val BrandDarkOnBackground = Color(0xFFE1E2E9)
val BrandDarkSurface = Color(0xFF101318)
val BrandDarkOnSurface = Color(0xFFE1E2E9)
val BrandDarkSurfaceVariant = Color(0xFF42474E)
val BrandDarkOnSurfaceVariant = Color(0xFFC3C7CF)
val BrandDarkSurfaceDim = Color(0xFF101318)
val BrandDarkSurfaceBright = Color(0xFF36393E)
val BrandDarkSurfaceContainerLowest = Color(0xFF0B0E12)
val BrandDarkSurfaceContainerLow = Color(0xFF191C20)
val BrandDarkSurfaceContainer = Color(0xFF1D2024)
val BrandDarkSurfaceContainerHigh = Color(0xFF272A2F)
val BrandDarkSurfaceContainerHighest = Color(0xFF32353A)
val BrandDarkOutline = Color(0xFF8D9199)
val BrandDarkOutlineVariant = Color(0xFF42474E)
val BrandDarkInverseSurface = Color(0xFFE1E2E9)
val BrandDarkInverseOnSurface = Color(0xFF2E3135)
val BrandDarkInversePrimary = Color(0xFF0061A4)

// Light Tonal Palette
val BrandLightPrimary = Color(0xFF0061A4)
val BrandLightOnPrimary = Color(0xFFFFFFFF)
val BrandLightPrimaryContainer = Color(0xFFD1E4FF)
val BrandLightOnPrimaryContainer = Color(0xFF001D36)

val BrandLightSecondary = Color(0xFF535F70)
val BrandLightOnSecondary = Color(0xFFFFFFFF)
val BrandLightSecondaryContainer = Color(0xFFD6E4F7)
val BrandLightOnSecondaryContainer = Color(0xFF101C2B)

val BrandLightTertiary = Color(0xFF6B5778)
val BrandLightOnTertiary = Color(0xFFFFFFFF)
val BrandLightTertiaryContainer = Color(0xFFF2DAFF)
val BrandLightOnTertiaryContainer = Color(0xFF251432)

val BrandLightError = Color(0xFFBA1A1A)
val BrandLightOnError = Color(0xFFFFFFFF)
val BrandLightErrorContainer = Color(0xFFFFDAD6)
val BrandLightOnErrorContainer = Color(0xFF410002)

val BrandLightBackground = Color(0xFFF8F9FF)
val BrandLightOnBackground = Color(0xFF191C20)
val BrandLightSurface = Color(0xFFF8F9FF)
val BrandLightOnSurface = Color(0xFF191C20)
val BrandLightSurfaceVariant = Color(0xFFDFE2EB)
val BrandLightOnSurfaceVariant = Color(0xFF42474E)
val BrandLightSurfaceDim = Color(0xFFD8DAE0)
val BrandLightSurfaceBright = Color(0xFFF8F9FF)
val BrandLightSurfaceContainerLowest = Color(0xFFFFFFFF)
val BrandLightSurfaceContainerLow = Color(0xFFF2F3FA)
val BrandLightSurfaceContainer = Color(0xFFECEEF4)
val BrandLightSurfaceContainerHigh = Color(0xFFE6E8EE)
val BrandLightSurfaceContainerHighest = Color(0xFFE1E2E9)
val BrandLightOutline = Color(0xFF73777F)
val BrandLightOutlineVariant = Color(0xFFC3C7CF)
val BrandLightInverseSurface = Color(0xFF2E3135)
val BrandLightInverseOnSurface = Color(0xFFEFF0F7)
val BrandLightInversePrimary = Color(0xFF9ECAFF)

// Pitch-Black OLED Surface Container Tokens
val OledTokenPureBlack = Color(0xFF000000)
val OledTokenSurfaceBright = Color(0xFF14151A)
val OledTokenSurfaceVariant = Color(0xFF121318)
val OledTokenSurfaceContainerLow = Color(0xFF060709)
val OledTokenSurfaceContainer = Color(0xFF0B0C10)
val OledTokenSurfaceContainerHigh = Color(0xFF121318)
val OledTokenSurfaceContainerHighest = Color(0xFF1B1C22)
val OledTokenOutlineVariant = Color(0xFF242630)
