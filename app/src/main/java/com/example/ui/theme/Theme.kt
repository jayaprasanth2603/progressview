package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    AUTO("Auto")
}

enum class AccentPreset(
    val label: String,
    val primaryDark: Color,
    val primaryLight: Color,
    val secondaryDark: Color,
    val secondaryLight: Color,
    val tertiary: Color
) {
    INDIGO_PURPLE("Indigo / Purple", ElectricIndigoSoft, ElectricIndigo, RoyalPurpleSoft, RoyalPurple, SunsetPink),
    CYAN_BLUE("Cyan / Blue", ElectricCyan, Color(0xFF0077C2), ElectricPurple, Color(0xFF5E35B1), NeonMagenta),
    ELECTRIC_PURPLE("Purple / Violet", ElectricViolet, Color(0xFF651FFF), ElectricCyan, Color(0xFF00838F), NeonMagenta),
    MAGENTA_ROSE("Magenta / Indigo", NeonMagenta, Color(0xFFC2185B), ElectricPurple, Color(0xFF512DA8), ElectricCyan),
    EMERALD_TEAL("Emerald / Teal", NeonTeal, Color(0xFF00796B), ElectricBlue, Color(0xFF1565C0), ElectricPurple)
}

enum class PerformanceMode(val label: String, val description: String) {
    HIGH_QUALITY("High Quality", "Full 3D tilt, floating particles & glow"),
    BALANCED("Balanced", "Smooth 3D depth with moderate effects"),
    PERFORMANCE("Performance", "Fastest rendering, minimal particles")
}

@Immutable
data class PvExtendedColors(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val accentCyan: Color,
    val accentPurple: Color,
    val accentMagenta: Color,
    val accentTeal: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val info: Color,
    val textMuted: Color,
    val shadowColor: Color,
    val cardInner: Color
)

@Immutable
data class PvRenderConfig(
    val performanceMode: PerformanceMode = PerformanceMode.HIGH_QUALITY,
    val reducedMotion: Boolean = false
)

val LocalPvColors = staticCompositionLocalOf {
    PvExtendedColors(
        isDark = true,
        bgTop = DeepNavy950,
        bgMid = DeepNavy900,
        bgBottom = DeepNavy850,
        glassSurface = Color(0xB8111B42),
        glassSurfaceStrong = Color(0xE014204E),
        glassBorder = Color(0x387AA2FF),
        glassHighlight = Color(0x28FFFFFF),
        primaryGlow = ElectricCyan,
        secondaryGlow = ElectricPurple,
        accentCyan = ElectricCyan,
        accentPurple = ElectricPurple,
        accentMagenta = NeonMagenta,
        accentTeal = NeonTeal,
        success = EmeraldSuccess,
        warning = AmberWarning,
        danger = CoralDanger,
        info = SkyInfo,
        textMuted = DarkTextMuted,
        shadowColor = Color(0xAA02040D),
        cardInner = Color(0x66090F29)
    )
}

val LocalPvRenderConfig = staticCompositionLocalOf { PvRenderConfig() }

val PvShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun ProgressViewTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentPreset: AccentPreset = AccentPreset.INDIGO_PURPLE,
    performanceMode: PerformanceMode = PerformanceMode.HIGH_QUALITY,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.AUTO -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accentPreset.primaryDark,
            onPrimary = DeepNavy950,
            primaryContainer = accentPreset.primaryDark.copy(alpha = 0.18f),
            onPrimaryContainer = Color(0xFFEAF6FF),
            secondary = accentPreset.secondaryDark,
            onSecondary = Color.White,
            secondaryContainer = accentPreset.secondaryDark.copy(alpha = 0.22f),
            onSecondaryContainer = Color(0xFFF0E8FF),
            tertiary = accentPreset.tertiary,
            onTertiary = Color.White,
            background = DeepNavy950,
            onBackground = DarkTextPrimary,
            surface = DeepNavy900,
            onSurface = DarkTextPrimary,
            surfaceVariant = DeepNavy800,
            onSurfaceVariant = DarkTextSecondary,
            outline = Color(0x3D6D90DF),
            outlineVariant = Color(0x1F6D90DF),
            error = CoralDanger,
            onError = DeepNavy950,
            errorContainer = CoralDanger.copy(alpha = 0.2f),
            onErrorContainer = Color(0xFFFFD8D8)
        )
    } else {
        lightColorScheme(
            primary = accentPreset.primaryLight,
            onPrimary = Color.White,
            primaryContainer = accentPreset.primaryLight.copy(alpha = 0.13f),
            onPrimaryContainer = SlateInk900,
            secondary = accentPreset.secondaryLight,
            onSecondary = Color.White,
            secondaryContainer = accentPreset.secondaryLight.copy(alpha = 0.13f),
            onSecondaryContainer = SlateInk900,
            tertiary = accentPreset.tertiary,
            onTertiary = Color.White,
            background = SlateLight50,
            onBackground = SlateInk900,
            surface = Color.White,
            onSurface = SlateInk900,
            surfaceVariant = SlateLight100,
            onSurfaceVariant = SlateInk700,
            outline = Color(0xFFC5D2EC),
            outlineVariant = Color(0xFFE2E9F7),
            error = CoralDangerDark,
            onError = Color.White,
            errorContainer = CoralDangerDark.copy(alpha = 0.12f),
            onErrorContainer = CoralDangerDark
        )
    }

    val extendedColors = if (isDark) {
        PvExtendedColors(
            isDark = true,
            bgTop = DeepNavy950,
            bgMid = Color(0xFF0C1030),
            bgBottom = DeepIndigoSurface,
            glassSurface = Color(0xD112183B),
            glassSurfaceStrong = Color(0xF0171E47),
            glassBorder = Color(0x40818CF8),
            glassHighlight = Color(0x2BFFFFFF),
            primaryGlow = accentPreset.primaryDark,
            secondaryGlow = accentPreset.secondaryDark,
            accentCyan = VibrantCyan,
            accentPurple = RoyalPurpleSoft,
            accentMagenta = SunsetPink,
            accentTeal = EmeraldGreen,
            success = EmeraldGreen,
            warning = AmberGold,
            danger = CoralRed,
            info = SkyInfo,
            textMuted = DarkTextMuted,
            shadowColor = Color(0xB302040D),
            cardInner = Color(0x7A0B102E)
        )
    } else {
        PvExtendedColors(
            isDark = false,
            bgTop = IndigoSurfaceLight,
            bgMid = Color(0xFFF1F5F9),
            bgBottom = Color(0xFFEEF2FF),
            glassSurface = Color(0xF5FFFFFF),
            glassSurfaceStrong = Color(0xFFFFFFFF),
            glassBorder = IndigoBorderLight,
            glassHighlight = Color(0xCCFFFFFF),
            primaryGlow = accentPreset.primaryLight,
            secondaryGlow = accentPreset.secondaryLight,
            accentCyan = Color(0xFF0891B2),
            accentPurple = RoyalPurple,
            accentMagenta = Color(0xFFDB2777),
            accentTeal = Color(0xFF059669),
            success = EmeraldSuccessDark,
            warning = AmberWarningDark,
            danger = CoralDangerDark,
            info = SkyInfoDark,
            textMuted = IndigoInk600,
            shadowColor = Color(0x1F1E1B4B),
            cardInner = Color(0xFFF1F5F9)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalPvColors provides extendedColors,
        LocalPvRenderConfig provides PvRenderConfig(
            performanceMode = performanceMode,
            reducedMotion = reducedMotion
        )
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ProgressViewTypography,
            shapes = PvShapes,
            content = content
        )
    }
}

object PvTheme {
    val colors: PvExtendedColors
        @Composable get() = LocalPvColors.current

    val renderConfig: PvRenderConfig
        @Composable get() = LocalPvRenderConfig.current
}
