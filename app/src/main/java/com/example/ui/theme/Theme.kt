package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.AppLanguage
import com.example.data.GlassThemeConfig
import com.example.data.GraphicsMode
import com.example.ui.liquidglass.LiquidGlassAppSettings
import com.example.ui.liquidglass.LiquidGlassDefaults
import com.example.ui.liquidglass.LocalLiquidGlassSettings

@Immutable
data class AmpereResolvedTheme(
    val themeName: String = "النهاري",
    val isDark: Boolean = false,
    val graphicsMode: GraphicsMode = GraphicsMode.STANDARD,
    val background: Color = LiquidGlassDefaults.LightSurfaceHex,
    val surface: Color = LiquidGlassDefaults.LightSurfaceHex,
    val surfaceInset: Color = Color(0xFFE7ECF3),
    val border: Color = LiquidGlassDefaults.GLASS_EDGE_COLOR,
    val textPrimary: Color = Color(0xFF000000),
    val textSecondary: Color = Color(0xFF4C5E75),
    val accent: Color = TactileRoyalBlue,
    val secondaryAccent: Color = TactileCyan
) {
    val isSimpleMode: Boolean get() = graphicsMode == GraphicsMode.SIMPLE
}

val LocalAmpereTheme = staticCompositionLocalOf { AmpereResolvedTheme() }

private val LightGlassColorScheme = lightColorScheme(
    primary = TactileRoyalBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0x222962FF),
    onPrimaryContainer = TactileRoyalBlue,
    secondary = TactileGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0x2200C853),
    onSecondaryContainer = TactileGreen,
    tertiary = TactileCoralRed,
    onTertiary = Color.White,
    background = Color(0xFFECEFF5),
    onBackground = Color(0xFF000000),
    surface = LiquidGlassDefaults.LightSurfaceHex,
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0x1AFFFFFF),
    outlineVariant = Color(0x1A2962FF)
)

private val DarkGlassColorScheme = darkColorScheme(
    primary = Color(0xFF448AFF),
    onPrimary = Color.Black,
    primaryContainer = Color(0x33448AFF),
    onPrimaryContainer = Color(0xFF82B1FF),
    secondary = Color(0xFF00E676),
    onSecondary = Color.Black,
    secondaryContainer = Color(0x3300E676),
    onSecondaryContainer = Color(0xFF69F0AE),
    tertiary = Color(0xFFFF5722),
    onTertiary = Color.Black,
    background = Color(0xFF0B0E14),
    onBackground = Color(0xFFFFFFFF),
    surface = LiquidGlassDefaults.DarkSurfaceHex,
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1F242D),
    onSurfaceVariant = Color(0xFFB0BAC9),
    outline = Color(0x1AFFFFFF),
    outlineVariant = Color(0x33448AFF)
)

/**
 * Pure Light & Dark Liquid Glass theme.
 * All legacy custom themes and Pro mode have been removed.
 */
@Composable
fun MyApplicationTheme(
    isDarkMode: Boolean = false,
    accentColor: Color = TactileRoyalBlue,
    graphicsMode: GraphicsMode = GraphicsMode.STANDARD,
    appLanguage: AppLanguage = AppLanguage.ARABIC,
    themeConfig: GlassThemeConfig = GlassThemeConfig(isDarkMode = isDarkMode, graphicsMode = graphicsMode, appLanguage = appLanguage),
    content: @Composable () -> Unit
) {
    val isSimple = graphicsMode == GraphicsMode.SIMPLE
    val liquidSettings = LiquidGlassAppSettings.fromConfig(
        liquidGlass = themeConfig.liquidGlass,
        glassPerformance = themeConfig.glassPerformance,
        progressiveBlur = themeConfig.progressiveBlur,
        reduceDynamicBlur = themeConfig.reduceDynamicBlur,
        reduceAnimation = themeConfig.reduceAnimation,
        isSimpleMode = isSimple
    )

    val targetBg = if (isDarkMode) Color(0xFF0B0E14) else Color(0xFFECEFF5)
    val targetSurface = if (isDarkMode) LiquidGlassDefaults.DarkSurfaceHex else LiquidGlassDefaults.LightSurfaceHex
    val targetInset = if (isDarkMode) Color(0xFF1D222B) else Color(0xFFE3E8F0)
    val targetBorder = LiquidGlassDefaults.GLASS_EDGE_COLOR
    val targetTextPrimary = LiquidGlassDefaults.glassContentColor(isDarkMode)
    val targetTextSecondary = if (isDarkMode) Color(0xFFB0BAC9) else Color(0xFF475569)
    val targetAccent = if (isSimple) {
        if (isDarkMode) Color(0xFF7B8FA6) else Color(0xFF475569)
    } else {
        accentColor
    }
    val targetSecondaryAccent = if (isSimple) {
        if (isDarkMode) Color(0xFF6D8299) else Color(0xFF64748B)
    } else {
        TactileCyan
    }

    val animDuration = if (liquidSettings.reduceAnimation) 0 else if (isSimple) 140 else 300
    val animSpec = tween<Color>(durationMillis = animDuration, easing = FastOutSlowInEasing)

    val animBg by animateColorAsState(targetBg, animSpec, label = "themeBg")
    val animSurface by animateColorAsState(targetSurface, animSpec, label = "themeSurface")
    val animInset by animateColorAsState(targetInset, animSpec, label = "themeInset")
    val animTextPrimary by animateColorAsState(targetTextPrimary, animSpec, label = "themeTextPrimary")
    val animTextSecondary by animateColorAsState(targetTextSecondary, animSpec, label = "themeTextSecondary")
    val animAccent by animateColorAsState(targetAccent, animSpec, label = "themeAccent")
    val animSecondaryAccent by animateColorAsState(targetSecondaryAccent, animSpec, label = "themeSecondaryAccent")

    val resolvedTheme = AmpereResolvedTheme(
        themeName = if (appLanguage.isArabic) {
            if (isDarkMode) "الوضع الليلي" else "الوضع النهاري"
        } else {
            if (isDarkMode) "Dark Mode" else "Light Mode"
        },
        isDark = isDarkMode,
        graphicsMode = graphicsMode,
        background = animBg,
        surface = animSurface,
        surfaceInset = animInset,
        border = targetBorder,
        textPrimary = animTextPrimary,
        textSecondary = animTextSecondary,
        accent = animAccent,
        secondaryAccent = animSecondaryAccent
    )

    val baseScheme = if (isDarkMode) DarkGlassColorScheme else LightGlassColorScheme
    val colorScheme = baseScheme.copy(
        primary = animAccent,
        onPrimaryContainer = animAccent,
        primaryContainer = animAccent.copy(alpha = 0.16f),
        secondary = animSecondaryAccent,
        background = animBg,
        onBackground = animTextPrimary,
        surface = animSurface,
        onSurface = animTextPrimary,
        surfaceVariant = animInset,
        onSurfaceVariant = animTextSecondary,
        outline = targetBorder
    )

    val layoutDirection = if (appLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalAmpereTheme provides resolvedTheme,
        LocalLiquidGlassSettings provides liquidSettings,
        LocalAppLanguage provides appLanguage,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
