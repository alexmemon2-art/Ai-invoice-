package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppThemeColors(
    val background: Color,
    val surfacePrimary: Color,
    val surfaceSecondary: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val tertiaryAccent: Color,
    val borderGlowing: Color,
    val textClassic: Color,
    val textSecondary: Color,
    val glowSuccess: Color,
    val glowError: Color,
    val glowPending: Color
)

val LocalAppThemeColors = staticCompositionLocalOf {
    AppThemeColors(
        background = Color(0xFF120322),
        surfacePrimary = Color(0xFF1E0B32),
        surfaceSecondary = Color(0xFF230F3D),
        primaryAccent = Color(0xFFA855F7),
        secondaryAccent = Color(0xFFEC4899),
        tertiaryAccent = Color(0xFFE879F9),
        borderGlowing = Color(0xFF581C87),
        textClassic = Color(0xFFE9D5FF),
        textSecondary = Color(0xFFA78BFA),
        glowSuccess = Color(0xFF22C55E),
        glowError = Color(0xFFEF4444),
        glowPending = Color(0xFFEAB308)
    )
}

val ThemeBackground: Color @Composable get() = LocalAppThemeColors.current.background
val ThemeSurfacePrimary: Color @Composable get() = LocalAppThemeColors.current.surfacePrimary
val ThemeSurfaceSecondary: Color @Composable get() = LocalAppThemeColors.current.surfaceSecondary
val ThemePrimaryAccent: Color @Composable get() = LocalAppThemeColors.current.primaryAccent
val ThemeSecondaryAccent: Color @Composable get() = LocalAppThemeColors.current.secondaryAccent
val ThemeTertiaryAccent: Color @Composable get() = LocalAppThemeColors.current.tertiaryAccent
val ThemeBorderGlowing: Color @Composable get() = LocalAppThemeColors.current.borderGlowing

val TextClassic: Color @Composable get() = LocalAppThemeColors.current.textClassic
val TextSecondary: Color @Composable get() = LocalAppThemeColors.current.textSecondary

val GlowSuccess: Color @Composable get() = LocalAppThemeColors.current.glowSuccess
val GlowError: Color @Composable get() = LocalAppThemeColors.current.glowError
val GlowPending: Color @Composable get() = LocalAppThemeColors.current.glowPending


