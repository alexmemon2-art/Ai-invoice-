package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

@Composable
fun MyApplicationTheme(
    selectedTheme: String = "VIBRANT", // "VIBRANT" or "BLUE_WHITE"
    content: @Composable () -> Unit
) {
    val colors = if (selectedTheme == "BLUE_WHITE") {
        AppThemeColors(
            background = Color(0xFFF1F5F9), // Slate gray background
            surfacePrimary = Color(0xFFFFFFFF), // Pure white
            surfaceSecondary = Color(0xFFE2E8F0), // Card accent
            primaryAccent = Color(0xFF1D4ED8), // Deep High-Contrast Blue
            secondaryAccent = Color(0xFF0284C7), // Bright Azure
            tertiaryAccent = Color(0xFF0369A1),
            borderGlowing = Color(0xFFBACAD6), // Cool light gray border
            textClassic = Color(0xFF0F172A), // Soft dark slate text
            textSecondary = Color(0xFF475569), // Slate gray secondary text
            glowSuccess = Color(0xFF16A34A), // Rich green
            glowError = Color(0xFFDC2626), // Rich red
            glowPending = Color(0xFFD97706) // Rich amber
        )
    } else {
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

    val scheme = if (selectedTheme == "BLUE_WHITE") {
        lightColorScheme(
            primary = colors.primaryAccent,
            secondary = colors.secondaryAccent,
            tertiary = colors.tertiaryAccent,
            background = colors.background,
            surface = colors.surfacePrimary,
            onPrimary = colors.background,
            onSecondary = colors.background,
            onBackground = colors.textClassic,
            onSurface = colors.textClassic,
            surfaceVariant = colors.surfaceSecondary,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.borderGlowing
        )
    } else {
        darkColorScheme(
            primary = colors.primaryAccent,
            secondary = colors.secondaryAccent,
            tertiary = colors.tertiaryAccent,
            background = colors.background,
            surface = colors.surfacePrimary,
            onPrimary = colors.background,
            onSecondary = colors.background,
            onBackground = colors.textClassic,
            onSurface = colors.textClassic,
            surfaceVariant = colors.surfaceSecondary,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.borderGlowing
        )
    }

    CompositionLocalProvider(LocalAppThemeColors provides colors) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography,
            content = content
        )
    }
}

