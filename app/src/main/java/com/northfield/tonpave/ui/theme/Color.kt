package com.northfield.tonpave.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Brand Core
val TarmacDarkSurface = Color(0xFF161719)
val ConcreteLightSurface = Color(0xFFF2F3F4)
val HiVisAmberRaw = Color(0xFFE59819)
val SteelSlate = Color(0xFF3B4252)

// Light Theme (Verified >= 4.5:1 WCAG AA contrast)
val LightPrimary = Color(0xFF7C4A00)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFF6B643)
val LightOnPrimaryContainer = Color(0xFF241400)
val LightSecondary = Color(0xFF3B4252)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFD8DEE9)
val LightOnSecondaryContainer = Color(0xFF1B2028)
val LightTertiary = Color(0xFF0F6B5E)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFA6EFE2)
val LightOnTertiaryContainer = Color(0xFF00201B)
val LightBackground = ConcreteLightSurface
val LightOnBackground = Color(0xFF161719)
val LightSurface = ConcreteLightSurface
val LightOnSurface = Color(0xFF161719)
val LightSurfaceVariant = Color(0xFFE2E5E9)
val LightOnSurfaceVariant = Color(0xFF414852)
val LightSurfaceContainerLow = Color(0xFFEAECEF)
val LightSurfaceContainer = Color(0xFFE2E5E9)
val LightSurfaceContainerHigh = Color(0xFFD7DBE0)
val LightSurfaceContainerHighest = Color(0xFFCDD2D8)
val LightOutline = Color(0xFF6B7280)
val LightError = Color(0xFFB3261E)
val LightOnError = Color(0xFFFFFFFF)

// Dark Theme (Verified >= 4.5:1 WCAG AA contrast)
val DarkPrimary = Color(0xFFF5AC2F)
val DarkOnPrimary = Color(0xFF241400)
val DarkPrimaryContainer = Color(0xFF5E3900)
val DarkOnPrimaryContainer = Color(0xFFFFE0B2)
val DarkSecondary = Color(0xFF9AA5B8)
val DarkOnSecondary = Color(0xFF161719)
val DarkSecondaryContainer = Color(0xFF3B4252)
val DarkOnSecondaryContainer = Color(0xFFECEFF4)
val DarkTertiary = Color(0xFF56C9B6)
val DarkOnTertiary = Color(0xFF002620)
val DarkTertiaryContainer = Color(0xFF0C5147)
val DarkOnTertiaryContainer = Color(0xFFB5F5EA)
val DarkBackground = TarmacDarkSurface
val DarkOnBackground = Color(0xFFF2F3F4)
val DarkSurface = TarmacDarkSurface
val DarkOnSurface = Color(0xFFF2F3F4)
val DarkSurfaceVariant = Color(0xFF24272B)
val DarkOnSurfaceVariant = Color(0xFFB8C0CC)
val DarkSurfaceContainerLow = Color(0xFF1D1F22)
val DarkSurfaceContainer = Color(0xFF24272B)
val DarkSurfaceContainerHigh = Color(0xFF2E3238)
val DarkSurfaceContainerHighest = Color(0xFF363B42)
val DarkOutline = Color(0xFF7D8593)
val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)

val TonPaveLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    error = LightError,
    onError = LightOnError,
)

val TonPaveDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    error = DarkError,
    onError = DarkOnError,
)
