package com.example.ui.liquidglass

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Dp as ComposeDp

/**
 * Exact TopFadeBlur constants for the progressive top bar blur overlay.
 *
 * - TopBarContentHeight = 52.dp
 * - TopBarContentGap = 12.dp
 * - BLUR_MAX = 24.dp
 * - FADE_RUN = 16.dp
 * - FOOT_FADE_START = 0.60 (60%)
 * - FOOT_FADE_STOPS = 8 EaseInOut stops
 * - inputScale = 0.33 (Fixed)
 * - noiseFactor = 0.0
 * - tints = emptyList()
 */
object TopFadeBlurSpec {
    val TopBarContentHeight: Dp = 52.dp
    val TopBarContentGap: Dp = 12.dp
    val BLUR_MAX: ComposeDp = 24.dp
    const val BLUR_MAX_VAL: Float = 24.0f
    val FADE_RUN: Dp = 16.dp
    const val FOOT_FADE_START: Float = 0.60f
    const val FOOT_FADE_STOPS: Int = 8
    const val INPUT_SCALE: Float = 0.33f
    const val NOISE_FACTOR: Float = 0.0f
    val TINTS: List<Color> = emptyList()

    /** Cubic EaseInOut curve: smooth acceleration and deceleration across the 8 foot fade stops. */
    fun easeInOut(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        return if (x < 0.5f) {
            4f * x * x * x
        } else {
            val f = -2f * x + 2f
            1f - (f * f * f) / 2f
        }
    }

    /** Exact 8 color stops from FOOT_FADE_START (0.60) to 1.00 using EaseInOut falloff. */
    fun buildFootFadeColorStops(): Array<Pair<Float, Color>> {
        val stops = ArrayList<Pair<Float, Color>>(FOOT_FADE_STOPS + 1)
        stops.add(0.0f to Color.Black)
        for (i in 0 until FOOT_FADE_STOPS) {
            val progress = i.toFloat() / (FOOT_FADE_STOPS - 1).coerceAtLeast(1)
            val fraction = FOOT_FADE_START + (1.0f - FOOT_FADE_START) * progress
            val alpha = 1.0f - easeInOut(progress)
            stops.add(fraction to Color.Black.copy(alpha = alpha))
        }
        return stops.toTypedArray()
    }
}

/**
 * Progressive blur overlay for the top bar.
 * Samples the live backdrop layer (API 31+ RenderEffect at fixed inputScale = 0.33)
 * and fades smoothly downward using 8 EaseInOut mask stops starting at 60% height.
 * Falls back cleanly to a subtle translucent scrim when progressiveBlur is off or API < 31.
 */
@Composable
fun TopFadeBlur(
    height: Dp,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    backdropState: LiquidGlassBackdropState? = null
) {
    val settings = LocalLiquidGlassSettings.current
    val resolvedBackdrop = backdropState ?: LocalLiquidGlassBackdrop.current
    val density = LocalDensity.current
    var rootPos by remember { mutableStateOf(Offset.Zero) }

    val footStops = remember { TopFadeBlurSpec.buildFootFadeColorStops() }
    val scaledBlurPx = TopFadeBlurSpec.BLUR_MAX_VAL * density.density * TopFadeBlurSpec.INPUT_SCALE

    val baseSurface = if (isDark) LiquidGlassDefaults.DarkSurfaceHex else LiquidGlassDefaults.LightSurfaceHex

    if (settings.progressiveBlur && settings.useDynamicBlur && resolvedBackdrop != null && resolvedBackdrop.hasContent && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val blurEffect = remember(scaledBlurPx) {
            AndroidRenderEffect.createBlurEffect(
                scaledBlurPx.coerceAtLeast(1f),
                scaledBlurPx.coerceAtLeast(1f),
                Shader.TileMode.CLAMP
            ).asComposeRenderEffect()
        }

        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(height + TopFadeBlurSpec.FADE_RUN)
                .onGloballyPositioned { coords ->
                    val pos = coords.positionInRoot()
                    if (rootPos != pos) {
                        rootPos = pos
                    }
                }
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.Offscreen
                }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(colorStops = footStops),
                        blendMode = BlendMode.DstIn
                    )
                }
        ) {
            // Real blurred live backdrop layer (no tints, noiseFactor = 0.0)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height + TopFadeBlurSpec.FADE_RUN)
                    .graphicsLayer {
                        this.renderEffect = blurEffect
                        this.clip = true
                    }
                    .drawBehind {
                        if (!resolvedBackdrop.isRecording) {
                            val dx = resolvedBackdrop.rootOffset.x - rootPos.x
                            val dy = resolvedBackdrop.rootOffset.y - rootPos.y
                            drawIntoCanvas { canvas ->
                                canvas.save()
                                canvas.translate(dx, dy)
                                drawLayer(resolvedBackdrop.layer)
                                canvas.restore()
                            }
                        }
                    }
            )
            // Soft readability tint layered gracefully over blur fade
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height + TopFadeBlurSpec.FADE_RUN)
                    .background(
                        Brush.verticalGradient(
                            0.0f to baseSurface.copy(alpha = if (isDark) 0.56f else 0.62f),
                            0.60f to baseSurface.copy(alpha = if (isDark) 0.34f else 0.38f),
                            1.0f to Color.Transparent
                        )
                    )
            )
        }
    } else {
        // Fallback when progressiveBlur is off, reduceDynamicBlur is on, or API < 31
        val alphaTop = if (!settings.liquidGlass || settings.reduceDynamicBlur) 0.94f else 0.72f
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(height + if (settings.progressiveBlur) TopFadeBlurSpec.FADE_RUN else 0.dp)
                .background(
                    Brush.verticalGradient(
                        0.0f to baseSurface.copy(alpha = alphaTop),
                        0.60f to baseSurface.copy(alpha = alphaTop * 0.68f),
                        1.0f to if (settings.progressiveBlur) Color.Transparent else baseSurface.copy(alpha = alphaTop * 0.85f)
                    )
                )
        )
    }
}
