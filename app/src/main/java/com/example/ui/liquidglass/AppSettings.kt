package com.example.ui.liquidglass

import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Liquid Glass system settings and OS capability flags.
 *
 * OS support:
 * - Android 12+ (API 31 / RenderEffect) for real backdrop blur & vibrancy.
 * - Android 13+ (API 33 / AGSL RuntimeShader) for lens refraction, 7-sample chromatic
 *   aberration, and directional specular highlights.
 */
@Immutable
data class LiquidGlassAppSettings(
    val liquidGlass: Boolean = true,
    val glassPerformance: Boolean = false,
    val progressiveBlur: Boolean = true,
    val reduceDynamicBlur: Boolean = false,
    val reduceAnimation: Boolean = false
) {
    /** Blur-glass hardware path (API 31+ RenderEffect). */
    val isBlurSupported: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    /** Lens refraction & directional AGSL highlight path (API 33+ RuntimeShader). */
    val isLensSupported: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    /** Whether live RenderEffect blur should run right now. */
    val useDynamicBlur: Boolean
        get() = liquidGlass && !reduceDynamicBlur && isBlurSupported

    /** Whether AGSL lens refraction & chromatic aberration should run right now. */
    val useLensRefraction: Boolean
        get() = liquidGlass && !glassPerformance && !reduceDynamicBlur && isLensSupported

    /** Active blur radius in dp: normal (8dp) vs performance frost (16dp). */
    val activeBlurRadiusDp: Float
        get() = if (glassPerformance) {
            LiquidGlassDefaults.FROST_BLUR_RADIUS_DP_VAL
        } else {
            LiquidGlassDefaults.BLUR_RADIUS_DP_VAL
        }

    /** Active resolution scale: normal (0.33) vs performance frost (0.25). */
    val activeResolutionScale: Float
        get() = if (glassPerformance) {
            LiquidGlassDefaults.FROST_RESOLUTION_SCALE
        } else {
            LiquidGlassDefaults.GLASS_RESOLUTION_SCALE
        }

    companion object {
        /** Exact reference specification defaults (with Liquid Glass enabled). */
        val SpecActive = LiquidGlassAppSettings(
            liquidGlass = true,
            glassPerformance = false,
            progressiveBlur = true,
            reduceDynamicBlur = false,
            reduceAnimation = false
        )

        /** Exact baseline spec values (all toggles disabled / solid fallback). */
        val SpecDisabled = LiquidGlassAppSettings(
            liquidGlass = false,
            glassPerformance = false,
            progressiveBlur = false,
            reduceDynamicBlur = false,
            reduceAnimation = false
        )

        fun fromConfig(
            liquidGlass: Boolean,
            glassPerformance: Boolean,
            progressiveBlur: Boolean,
            reduceDynamicBlur: Boolean,
            reduceAnimation: Boolean,
            isSimpleMode: Boolean
        ): LiquidGlassAppSettings = LiquidGlassAppSettings(
            liquidGlass = liquidGlass && !isSimpleMode,
            glassPerformance = glassPerformance,
            progressiveBlur = progressiveBlur && !isSimpleMode,
            reduceDynamicBlur = reduceDynamicBlur || isSimpleMode,
            reduceAnimation = reduceAnimation || isSimpleMode
        )
    }
}

val LocalLiquidGlassSettings = staticCompositionLocalOf { LiquidGlassAppSettings.SpecActive }
