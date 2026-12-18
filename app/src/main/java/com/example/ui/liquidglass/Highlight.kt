package com.example.ui.liquidglass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Defines directional specular highlight styling for Liquid Glass edges.
 */
@Immutable
data class HighlightStyle(
    val color: Color,
    val frameAlpha: Float = 1.0f,
    val blendMode: BlendMode = BlendMode.Plus,
    val angleDegrees: Float = 45.0f,
    val falloff: Float = 1.0f
) {
    companion object {
        val Default = HighlightStyle(
            color = Color.White.copy(alpha = 0.50f),
            frameAlpha = 1.0f,
            blendMode = BlendMode.Plus,
            angleDegrees = 45.0f,
            falloff = 1.0f
        )

        val Subtle = HighlightStyle(
            color = Color.White.copy(alpha = 0.28f),
            frameAlpha = 1.0f,
            blendMode = BlendMode.Plus,
            angleDegrees = 45.0f,
            falloff = 1.25f
        )
    }
}

/**
 * Exact Liquid Glass specular highlight specification.
 *
 * Highlight.Default:
 * - width: 0.5.dp
 * - blurRadius: 0.25.dp (width / 2)
 * - color: #FFFFFF @ 0.50 (with alpha = 1.0 for the frame)
 * - blendMode: BlendMode.Plus
 * - angle: 45°
 * - falloff: 1.0
 */
@Immutable
data class Highlight(
    val width: Dp = 0.5.dp,
    val blurRadius: Dp = width / 2f,
    val style: HighlightStyle = HighlightStyle.Default
) {
    val color: Color get() = style.color
    val frameAlpha: Float get() = style.frameAlpha
    val blendMode: BlendMode get() = style.blendMode
    val angleDegrees: Float get() = style.angleDegrees
    val falloff: Float get() = style.falloff

    companion object {
        val Default = Highlight(
            width = 0.5.dp,
            blurRadius = 0.25.dp,
            style = HighlightStyle.Default
        )
    }
}
