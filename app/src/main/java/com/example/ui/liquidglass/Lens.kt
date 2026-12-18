package com.example.ui.liquidglass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Liquid Glass optical lens refraction parameters.
 *
 * Exact specification:
 * - LENS_HEIGHT = 0.5
 * - LENS_AMOUNT = 0.5
 * - LENS_MAX_DP = 48.dp
 * - Effective lens height: (0.5 * 48).dp * 0.33 = 24.dp * 0.33 (7.92.dp)
 * - Effective refraction amount: (0.5 * 48).dp * 0.33 = 24.dp * 0.33 (7.92.dp)
 * - depthEffect = true (gradient directed toward center)
 * - chromaticAberration = true (7 spectral RGB samples)
 *
 * Raised Pill Lens:
 * - LENS_HEIGHT = 12.dp (glassPresence)
 * - LENS_AMOUNT = 14.dp (material)
 * - chromaticAberration = true
 */
@Immutable
data class Lens(
    val height: Dp,
    val amount: Dp,
    val depthEffect: Boolean = true,
    val chromaticAberration: Boolean = true
) {
    /** Computes effective height in scaled pixels when rendering at [resolutionScale]. */
    fun effectiveHeightPx(density: Float, resolutionScale: Float): Float =
        height.value * density * resolutionScale

    /** Computes effective refraction offset in scaled pixels when rendering at [resolutionScale]. */
    fun effectiveAmountPx(density: Float, resolutionScale: Float): Float =
        amount.value * density * resolutionScale

    companion object {
        const val LENS_HEIGHT: Float = 0.5f
        const val LENS_AMOUNT: Float = 0.5f
        const val LENS_MAX_DP_VAL: Float = 48.0f
        val LENS_MAX_DP: Dp = 48.dp

        /** Base unscaled height (0.5 * 48 = 24.dp). */
        val BASE_HEIGHT_DP: Dp = (LENS_HEIGHT * LENS_MAX_DP_VAL).dp

        /** Base unscaled refraction amount (0.5 * 48 = 24.dp). */
        val BASE_AMOUNT_DP: Dp = (LENS_AMOUNT * LENS_MAX_DP_VAL).dp

        /** Effective lens height at standard 0.33 resolution scale (7.92.dp). */
        val EFFECTIVE_HEIGHT_DP: Dp = (LENS_HEIGHT * LENS_MAX_DP_VAL * LiquidGlassDefaults.GLASS_RESOLUTION_SCALE).dp

        /** Effective refraction amount at standard 0.33 resolution scale (7.92.dp). */
        val EFFECTIVE_AMOUNT_DP: Dp = (LENS_AMOUNT * LENS_MAX_DP_VAL * LiquidGlassDefaults.GLASS_RESOLUTION_SCALE).dp

        /** Standard card/bar lens specification. */
        val Default = Lens(
            height = BASE_HEIGHT_DP,
            amount = BASE_AMOUNT_DP,
            depthEffect = true,
            chromaticAberration = true
        )

        /** Raised floating selection pill lens specification. */
        val RaisedPill = Lens(
            height = 12.dp,
            amount = 14.dp,
            depthEffect = true,
            chromaticAberration = true
        )
    }
}
