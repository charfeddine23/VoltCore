package com.example.ui.liquidglass

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Exact Liquid Glass color, vibrancy, blur, scale, and edge constants.
 */
object LiquidGlassDefaults {
    // 2. Colors & Vibrancy
    const val VIBRANCY: Float = 1.0f
    const val SATURATION: Float = 1.0f + 0.5f * VIBRANCY // 1.5f
    const val SURFACE_OPACITY: Float = 0.40f
    const val LIGHT_INDICATOR_OPACITY: Float = 0.50f
    const val DARK_INDICATOR_OPACITY: Float = 0.14f

    val LightSurfaceHex: Color = Color(0xFFFAFAFA)
    val DarkSurfaceHex: Color = Color(0xFF121212)

    fun surfaceColor(isDark: Boolean, opacity: Float = SURFACE_OPACITY): Color =
        (if (isDark) DarkSurfaceHex else LightSurfaceHex).copy(alpha = opacity)

    fun solidFallbackSurfaceColor(isDark: Boolean): Color =
        if (isDark) DarkSurfaceHex.copy(alpha = 0.94f) else LightSurfaceHex.copy(alpha = 0.94f)

    fun glassContentColor(isDark: Boolean): Color =
        if (isDark) Color(0xFFFFFFFF) else Color(0xFF000000)

    fun glassIndicatorColor(isDark: Boolean): Color =
        Color(0xFFFFFFFF).copy(alpha = if (isDark) DARK_INDICATOR_OPACITY else LIGHT_INDICATOR_OPACITY)

    // 3. Blur & Resolution Scale
    const val BLUR_RADIUS_DP_VAL: Float = 8.0f
    val BLUR_RADIUS_DP: Dp = 8.dp
    const val GLASS_RESOLUTION_SCALE: Float = 0.33f

    // Performance mode (glassPerformance = true): double frost blur, lens disabled
    const val FROST_BLUR_RADIUS_DP_VAL: Float = 16.0f
    val FROST_BLUR_RADIUS_DP: Dp = 16.dp
    const val FROST_RESOLUTION_SCALE: Float = 0.25f

    /** Exact scaled blur radius in pixels for normal mode: 8.dp.toPx() * 0.33. */
    fun normalBlurPx(density: Float): Float = BLUR_RADIUS_DP_VAL * density * GLASS_RESOLUTION_SCALE

    /** Exact scaled blur radius in pixels for performance frost mode: 16.dp.toPx() * 0.25. */
    fun frostBlurPx(density: Float): Float = FROST_BLUR_RADIUS_DP_VAL * density * FROST_RESOLUTION_SCALE

    // 5. Edges & Highlight
    val GLASS_EDGE_WIDTH: Dp = 0.5.dp
    val GLASS_EDGE_COLOR: Color = Color.White.copy(alpha = 0.10f)
}

/**
 * Shared live backdrop layer that records real content behind Liquid Glass overlays
 * (TopFadeBlur, FrostedTopBar, FloatingGlassNavBar, GlassSelectionPill, and LiquidGlassLab puck).
 */
@Stable
class LiquidGlassBackdropState(val layer: GraphicsLayer) {
    var rootOffset by mutableStateOf(Offset.Zero)
    var hasContent by mutableStateOf(false)
    @Volatile
    var isRecording: Boolean = false
}

@Composable
fun rememberLiquidGlassBackdropState(): LiquidGlassBackdropState {
    val layer = rememberGraphicsLayer()
    return remember(layer) { LiquidGlassBackdropState(layer) }
}

val LocalLiquidGlassBackdrop = staticCompositionLocalOf<LiquidGlassBackdropState?> { null }

/**
 * Records this composable's rendered content into [backdropState] so overlapping Liquid Glass
 * surfaces can blur, saturate (1.5x), and refract the REAL pixels beneath them.
 */
fun Modifier.liquidGlassBackdropSource(backdropState: LiquidGlassBackdropState): Modifier = this
    .onGloballyPositioned { coords ->
        val pos = coords.positionInRoot()
        if (backdropState.rootOffset != pos) {
            backdropState.rootOffset = pos
        }
    }
    .drawWithCache {
        onDrawWithContent {
            if (backdropState.isRecording) {
                drawContent()
                return@onDrawWithContent
            }
            val layer = backdropState.layer
            backdropState.isRecording = true
            try {
                layer.record {
                    this@onDrawWithContent.drawContent()
                }
            } finally {
                backdropState.isRecording = false
            }
            if (!backdropState.hasContent) {
                backdropState.hasContent = true
            }
            drawLayer(layer)
        }
    }

/**
 * Builds the API 31+ RenderEffect chain:
 *   blur -> vibrancy saturation (1.5x) -> optional API 33+ AGSL lens refraction + 7-sample CA.
 */
@RequiresApi(Build.VERSION_CODES.S)
fun createLiquidGlassRenderEffect(
    blurPx: Float,
    saturation: Float = LiquidGlassDefaults.SATURATION,
    useLens: Boolean = false,
    widthPx: Float = 0f,
    heightPx: Float = 0f,
    cornerRadiusPx: Float = 0f,
    refractionHeightPx: Float = 0f,
    refractionAmountPx: Float = 0f,
    depthEffect: Boolean = true,
    chromaticAberration: Boolean = true
): AndroidRenderEffect {
    val safeBlur = blurPx.coerceAtLeast(0.5f)
    val blurEffect = AndroidRenderEffect.createBlurEffect(
        safeBlur,
        safeBlur,
        Shader.TileMode.CLAMP
    )
    val colorMatrix = ColorMatrix().apply { setSaturation(saturation) }
    val vibrancyEffect = AndroidRenderEffect.createColorFilterEffect(
        ColorMatrixColorFilter(colorMatrix)
    )
    var chain = AndroidRenderEffect.createChainEffect(vibrancyEffect, blurEffect)

    if (useLens && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && widthPx > 2f && heightPx > 2f) {
        val lensEffect = createLensRuntimeShaderEffect(
            widthPx = widthPx,
            heightPx = heightPx,
            cornerRadiusPx = cornerRadiusPx,
            refractionHeightPx = refractionHeightPx,
            refractionAmountPx = refractionAmountPx,
            depthEffect = depthEffect,
            chromaticAberration = chromaticAberration
        )
        if (lensEffect != null) {
            chain = AndroidRenderEffect.createChainEffect(lensEffect, chain)
        }
    }
    return chain
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private fun createLensRuntimeShaderEffect(
    widthPx: Float,
    heightPx: Float,
    cornerRadiusPx: Float,
    refractionHeightPx: Float,
    refractionAmountPx: Float,
    depthEffect: Boolean,
    chromaticAberration: Boolean
): AndroidRenderEffect? {
    return runCatching {
        val shader = RuntimeShader(LiquidGlassShaders.REFRACTION_WITH_DISPERSION_AGSL).apply {
            setFloatUniform("size", widthPx, heightPx)
            setFloatUniform("cornerRadius", cornerRadiusPx.coerceAtLeast(0f))
            setFloatUniform("refractionHeight", refractionHeightPx.coerceAtLeast(1f))
            setFloatUniform("refractionAmount", refractionAmountPx.coerceAtLeast(0f))
            setFloatUniform("depthEffect", if (depthEffect) 1.0f else 0.0f)
            setFloatUniform("chromaticAberration", if (chromaticAberration) 1.0f else 0.0f)
        }
        AndroidRenderEffect.createRuntimeShaderEffect(shader, "content")
    }.getOrNull()
}

/**
 * Draws the exact Liquid Glass surface:
 * - Soft directional shadow (Shadow.Default or Shadow.Pill)
 * - Live backdrop blur/vibrancy/refraction when [backdropState] is provided & API 31+
 * - #FAFAFA / #121212 surface tint at 40% opacity (or solid fallback when reduced)
 * - Subtle edge rim (0.5.dp, #FFFFFF @ 0.10)
 * - Directional 45° specular highlight (0.5.dp, blurRadius 0.25.dp, #FFFFFF @ 0.50, BlendMode.Plus)
 */
fun Modifier.liquidGlass(
    isDark: Boolean,
    cornerRadius: Dp = 20.dp,
    backdropState: LiquidGlassBackdropState? = null,
    useBackdrop: Boolean = true,
    lens: Lens? = Lens.Default,
    highlight: Highlight = Highlight.Default,
    shadow: GlassShadow = GlassShadow.Default,
    surfaceOpacity: Float = LiquidGlassDefaults.SURFACE_OPACITY,
    edgeWidth: Dp = LiquidGlassDefaults.GLASS_EDGE_WIDTH,
    edgeColor: Color = LiquidGlassDefaults.GLASS_EDGE_COLOR,
    settingsOverride: LiquidGlassAppSettings? = null
): Modifier = composed {
    val settings = settingsOverride ?: LocalLiquidGlassSettings.current
    val resolvedBackdrop = if (useBackdrop) (backdropState ?: LocalLiquidGlassBackdrop.current) else null
    val density = LocalDensity.current
    val canSampleBackdrop = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        useBackdrop &&
        settings.useDynamicBlur &&
        resolvedBackdrop != null
    val localBackdropLayer: GraphicsLayer? = if (canSampleBackdrop) rememberGraphicsLayer() else null
    var surfaceRootPos by remember { mutableStateOf(Offset.Zero) }
    var surfaceSize by remember { mutableStateOf(Size.Zero) }

    val cornerPx = with(density) { cornerRadius.toPx() }
    val scale = settings.activeResolutionScale
    val blurPx = if (settings.glassPerformance) {
        LiquidGlassDefaults.frostBlurPx(density.density)
    } else {
        LiquidGlassDefaults.normalBlurPx(density.density)
    }

    val surfaceTint = when {
        !settings.liquidGlass || settings.reduceDynamicBlur ->
            LiquidGlassDefaults.solidFallbackSurfaceColor(isDark)
        else -> LiquidGlassDefaults.surfaceColor(isDark, surfaceOpacity)
    }

    val useLiveBackdrop = canSampleBackdrop && resolvedBackdrop.hasContent && localBackdropLayer != null
    val useLensNow = useLiveBackdrop && settings.useLensRefraction && lens != null

    val renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && useLiveBackdrop && surfaceSize.width > 2f && surfaceSize.height > 2f) {
        remember(
            blurPx,
            scale,
            useLensNow,
            surfaceSize,
            cornerPx,
            lens
        ) {
            val effLensHeight = lens?.effectiveHeightPx(density.density, scale) ?: 0f
            val effLensAmount = lens?.effectiveAmountPx(density.density, scale) ?: 0f
            runCatching {
                createLiquidGlassRenderEffect(
                    blurPx = blurPx,
                    saturation = LiquidGlassDefaults.SATURATION,
                    useLens = useLensNow,
                    widthPx = surfaceSize.width,
                    heightPx = surfaceSize.height,
                    cornerRadiusPx = cornerPx,
                    refractionHeightPx = effLensHeight,
                    refractionAmountPx = effLensAmount,
                    depthEffect = lens?.depthEffect ?: true,
                    chromaticAberration = lens?.chromaticAberration ?: true
                ).asComposeRenderEffect()
            }.getOrNull()
        }
    } else {
        null
    }

    val shadowModifier = if (shadow.radius > 0.dp && shadow.color.alpha > 0f && settings.liquidGlass) {
        Modifier.drawBehind {
            val cr = CornerRadius(cornerPx, cornerPx)
            val offsetX = shadow.offset.x.toPx()
            val offsetY = shadow.offset.y.toPx()
            val spread = (shadow.radius.toPx() * 0.42f).coerceAtLeast(1f)
            // 3 soft concentric halo passes for smooth GPU-cheap ambient shadow without clipping
            val alphas = floatArrayOf(0.45f, 0.30f, 0.25f)
            val factors = floatArrayOf(0.35f, 0.68f, 1.0f)
            for (i in 0..2) {
                val pad = spread * factors[i]
                drawRoundRect(
                    color = shadow.color.copy(alpha = shadow.color.alpha * alphas[i]),
                    topLeft = Offset(offsetX - pad * 0.5f, offsetY - pad * 0.25f),
                    size = Size(size.width + pad, size.height + pad),
                    cornerRadius = CornerRadius(cornerPx + pad * 0.35f, cornerPx + pad * 0.35f)
                )
            }
            // Subtle contact shadow directly beneath glass edge
            drawRoundRect(
                color = shadow.color.copy(alpha = shadow.color.alpha * 0.55f),
                topLeft = Offset(offsetX, offsetY * 0.6f),
                size = size,
                cornerRadius = cr
            )
        }
    } else {
        Modifier
    }

    val backdropRenderLayer = if (useLiveBackdrop && renderEffect != null && resolvedBackdrop != null && localBackdropLayer != null) {
        val clipRoundPath = remember { Path() }
        Modifier.drawWithContent {
            if (size.width > 2f && size.height > 2f && !resolvedBackdrop.isRecording) {
                val rect = Rect(Offset.Zero, size)
                val cr = CornerRadius(cornerPx, cornerPx)
                clipRoundPath.reset()
                clipRoundPath.addRoundRect(RoundRect(rect, cr))
                val dx = resolvedBackdrop.rootOffset.x - surfaceRootPos.x
                val dy = resolvedBackdrop.rootOffset.y - surfaceRootPos.y
                localBackdropLayer.renderEffect = renderEffect
                localBackdropLayer.record {
                    translate(left = dx, top = dy) {
                        drawLayer(resolvedBackdrop.layer)
                    }
                }
                clipPath(clipRoundPath) {
                    drawLayer(localBackdropLayer)
                }
            }
            drawContent()
        }
    } else {
        Modifier
    }

    this
        .onGloballyPositioned { coords ->
            if (canSampleBackdrop) {
                val newPos = coords.positionInRoot()
                if (surfaceRootPos != newPos) {
                    surfaceRootPos = newPos
                }
                val newSize = coords.size.toSize()
                if (surfaceSize != newSize) {
                    surfaceSize = newSize
                }
            }
        }
        .then(shadowModifier)
        .then(backdropRenderLayer)
        .drawBehind {
            val cr = CornerRadius(cornerPx, cornerPx)
            // Base glass tint (#FAFAFA or #121212 @ 40% opacity, or solid fallback)
            drawRoundRect(
                color = surfaceTint,
                cornerRadius = cr
            )

            // Soft specular body sheen for authentic translucent glass depth
            if (settings.liquidGlass && !settings.reduceDynamicBlur) {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.02f),
                                Color.Black.copy(alpha = 0.06f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color.White.copy(alpha = 0.08f),
                                Color.White.copy(alpha = 0.02f)
                            )
                        }
                    ),
                    cornerRadius = cr
                )

                // Subtle spectral rim hint when lens chromatic aberration is enabled on API < 33
                if (!settings.glassPerformance && lens != null && lens.chromaticAberration && !settings.isLensSupported) {
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0x20FF4D4D),
                                Color(0x1600E5FF),
                                Color(0x209D4EDD)
                            ),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height)
                        ),
                        cornerRadius = cr,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }

            // Glass edge stroke: 0.5.dp, #FFFFFF @ 0.10
            if (edgeWidth > 0.dp && edgeColor.alpha > 0f) {
                drawRoundRect(
                    color = if (isDark) edgeColor else Color.White.copy(alpha = 0.35f),
                    cornerRadius = cr,
                    style = Stroke(width = edgeWidth.toPx())
                )
            }

            // Highlight.Default: 45° directional specular rim, width 0.5.dp, blurRadius 0.25.dp, BlendMode.Plus
            if (settings.liquidGlass && highlight.width > 0.dp) {
                val rad = highlight.angleDegrees * (PI / 180.0)
                val vx = cos(rad).toFloat()
                val vy = sin(rad).toFloat()
                val start = Offset(
                    x = size.width * (0.5f - vx * 0.5f),
                    y = size.height * (0.5f - vy * 0.5f)
                )
                val end = Offset(
                    x = size.width * (0.5f + vx * 0.5f),
                    y = size.height * (0.5f + vy * 0.5f)
                )
                val hiColor = highlight.color
                val hiBrush = Brush.linearGradient(
                    0.0f to hiColor.copy(alpha = (hiColor.alpha * highlight.frameAlpha).coerceIn(0f, 1f)),
                    0.35f to hiColor.copy(alpha = hiColor.alpha * 0.22f * highlight.falloff.coerceIn(0.2f, 1.5f)),
                    0.65f to Color.Transparent,
                    1.0f to hiColor.copy(alpha = hiColor.alpha * 0.42f),
                    start = start,
                    end = end
                )
                // Soft inner halo mimicking blurRadius = 0.25.dp (width / 2)
                drawRoundRect(
                    brush = hiBrush,
                    cornerRadius = cr,
                    style = Stroke(width = (highlight.width + highlight.blurRadius * 2f).toPx()),
                    alpha = 0.38f,
                    blendMode = highlight.blendMode
                )
                // Crisp specular hairline
                drawRoundRect(
                    brush = hiBrush,
                    cornerRadius = cr,
                    style = Stroke(width = highlight.width.toPx()),
                    blendMode = highlight.blendMode
                )
            }
        }
}
