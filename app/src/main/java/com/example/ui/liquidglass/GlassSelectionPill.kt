package com.example.ui.liquidglass

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt

/**
 * Exact spring physics, handover timing, squash & stretch, and raised lens parameters
 * for the floating bottom bar's animated selection pill.
 */
object GlassSelectionPillSpec {
    val PILL_GROW_HEIGHT: Dp = 9.dp
    val RAISED_LENS_HEIGHT: Dp = 12.dp   // glassPresence
    val RAISED_LENS_AMOUNT: Dp = 14.dp   // material
    const val CHROMATIC_ABERRATION: Boolean = true

    val PILL_SHADOW: GlassShadow = GlassShadow.Pill // radius = 12.dp, offset = (0, 2.dp), Black @ 0.30

    // Spring Physics (mass = 1.0)
    const val TRAVEL_STIFFNESS: Float = 280.0f
    const val TRAVEL_DAMPING: Float = 31.4f
    const val LIFT_STIFFNESS: Float = 250.0f
    const val LIFT_DAMPING_X: Float = 19.0f
    const val LIFT_DAMPING_Y: Float = 22.1f
    const val MATERIAL_STIFFNESS: Float = 1000.0f
    const val MATERIAL_DAMPING: Float = 63.3f

    // Damping ratios derived from damping / (2 * sqrt(stiffness))
    val TRAVEL_DAMPING_RATIO: Float = TRAVEL_DAMPING / (2f * kotlin.math.sqrt(TRAVEL_STIFFNESS))
    val LIFT_DAMPING_RATIO_X: Float = LIFT_DAMPING_X / (2f * kotlin.math.sqrt(LIFT_STIFFNESS))
    val LIFT_DAMPING_RATIO_Y: Float = LIFT_DAMPING_Y / (2f * kotlin.math.sqrt(LIFT_STIFFNESS))
    val MATERIAL_DAMPING_RATIO: Float = MATERIAL_DAMPING / (2f * kotlin.math.sqrt(MATERIAL_STIFFNESS))

    // Handover / smoothing time constants (seconds)
    const val HANDOVER_START: Float = 0.92f
    const val HANDOVER_TAU: Float = 0.09f
    const val GLASS_RETURN_TAU: Float = 0.05f
    const val FOLLOW_TAU: Float = 0.05f
    const val SIGN_TAU: Float = 0.25f

    // Squash & Stretch parameters
    const val SAMPLE_WINDOW: Float = 0.3f        // s
    const val SENSITIVITY: Float = 0.00007f
    const val MAX_DEFORMATION: Float = 0.12f     // ±12%
    const val RESPONSE_TIME: Float = 0.18f       // s

    // FloatingBottomBar coupled spring & stretch/squash
    const val BAR_SPRING_DAMPING_RATIO: Float = 0.72f
    const val BAR_SPRING_STIFFNESS: Float = 320.0f
    const val BAR_STRETCH: Float = 0.16f
    const val BAR_SQUASH: Float = 0.5f

    fun travelSpring(): SpringSpec<Float> = spring(
        dampingRatio = TRAVEL_DAMPING_RATIO,
        stiffness = TRAVEL_STIFFNESS
    )

    fun liftXSpring(): SpringSpec<Float> = spring(
        dampingRatio = LIFT_DAMPING_RATIO_X,
        stiffness = LIFT_STIFFNESS
    )

    fun liftYSpring(): SpringSpec<Float> = spring(
        dampingRatio = LIFT_DAMPING_RATIO_Y,
        stiffness = LIFT_STIFFNESS
    )

    fun materialSpring(): SpringSpec<Float> = spring(
        dampingRatio = MATERIAL_DAMPING_RATIO,
        stiffness = MATERIAL_STIFFNESS
    )

    fun barGlassSpring(): SpringSpec<Float> = spring(
        dampingRatio = BAR_SPRING_DAMPING_RATIO,
        stiffness = BAR_SPRING_STIFFNESS
    )

    /**
     * Computes damped squash/stretch deformation bounded strictly to ±12% ([MAX_DEFORMATION]).
     */
    fun computeDeformation(velocityPxPerSec: Float): Float {
        val raw = abs(velocityPxPerSec) * SENSITIVITY
        return raw.coerceIn(0f, MAX_DEFORMATION)
    }

    /** Exponential smoothing factor for a given time constant tau (seconds) and frame dt (seconds). */
    fun smoothingAlpha(dtSeconds: Float, tauSeconds: Float): Float =
        if (tauSeconds <= 0f) 1f else (1f - exp(-dtSeconds / tauSeconds)).coerceIn(0f, 1f)
}

@Immutable
data class GlassPillGeometry(
    val offsetXPx: Float,
    val widthDp: Dp,
    val heightDp: Dp,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val elevationProgress: Float = 0f
)

/**
 * Animated Liquid Glass selection pill with raised lens (12dp/14dp + 7-sample CA),
 * PILL_SHADOW (12dp, (0, 2dp), Black @ 30%), and exact indicator color
 * (Light: #FFFFFF @ 50%, Dark: #FFFFFF @ 14%).
 */
@Composable
fun GlassSelectionPill(
    geometry: GlassPillGeometry,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    accentTint: Color? = null,
    backdropState: LiquidGlassBackdropState? = null
) {
    val settings = LocalLiquidGlassSettings.current
    val growExtra = if (settings.reduceAnimation) 0.dp else GlassSelectionPillSpec.PILL_GROW_HEIGHT * geometry.elevationProgress
    val pillHeight = geometry.heightDp + growExtra
    val cornerRadius = pillHeight / 2f

    var smoothedScaleX by remember { mutableFloatStateOf(1f) }
    var smoothedScaleY by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(geometry.scaleX, geometry.scaleY, settings.reduceAnimation) {
        if (settings.reduceAnimation) {
            smoothedScaleX = 1f
            smoothedScaleY = 1f
        } else {
            smoothedScaleX = geometry.scaleX.coerceIn(
                1f - GlassSelectionPillSpec.MAX_DEFORMATION,
                1f + GlassSelectionPillSpec.MAX_DEFORMATION
            )
            smoothedScaleY = geometry.scaleY.coerceIn(
                1f - GlassSelectionPillSpec.MAX_DEFORMATION,
                1f + GlassSelectionPillSpec.MAX_DEFORMATION
            )
        }
    }

    val indicatorBase = LiquidGlassDefaults.glassIndicatorColor(isDark)
    val lensForState = if (geometry.elevationProgress > 0.08f && settings.useLensRefraction) {
        Lens(
            height = GlassSelectionPillSpec.RAISED_LENS_HEIGHT * geometry.elevationProgress.coerceIn(0.35f, 1f),
            amount = GlassSelectionPillSpec.RAISED_LENS_AMOUNT * geometry.elevationProgress.coerceIn(0.35f, 1f),
            depthEffect = true,
            chromaticAberration = GlassSelectionPillSpec.CHROMATIC_ABERRATION
        )
    } else {
        null
    }

    val pillShadow = if (geometry.elevationProgress > 0.05f || !isDark) {
        GlassSelectionPillSpec.PILL_SHADOW.copy(
            color = GlassSelectionPillSpec.PILL_SHADOW.color.copy(
                alpha = if (geometry.elevationProgress > 0.05f) {
                    GlassSelectionPillSpec.PILL_SHADOW.color.alpha * geometry.elevationProgress.coerceIn(0.35f, 1f)
                } else {
                    0.12f
                }
            )
        )
    } else {
        GlassShadow.None
    }

    Box(
        modifier = modifier
            .offset {
                IntOffset(
                    x = geometry.offsetXPx.roundToInt(),
                    y = -(growExtra.toPx() * 0.5f).roundToInt()
                )
            }
            .width(geometry.widthDp)
            .height(pillHeight)
            .graphicsLayer {
                scaleX = smoothedScaleX
                scaleY = smoothedScaleY
            }
            .liquidGlass(
                isDark = isDark,
                cornerRadius = cornerRadius,
                backdropState = backdropState,
                lens = lensForState,
                highlight = Highlight.Default,
                shadow = pillShadow,
                surfaceOpacity = if (isDark) LiquidGlassDefaults.DARK_INDICATOR_OPACITY else LiquidGlassDefaults.LIGHT_INDICATOR_OPACITY,
                edgeWidth = LiquidGlassDefaults.GLASS_EDGE_WIDTH,
                edgeColor = LiquidGlassDefaults.GLASS_EDGE_COLOR
            )
            .clip(CircleShape)
            .background(
                if (accentTint != null) {
                    accentTint.copy(alpha = if (isDark) 0.14f else 0.08f)
                } else {
                    indicatorBase
                }
            )
    )
}
