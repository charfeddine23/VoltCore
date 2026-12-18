package com.example.ui.liquidglass

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/**
 * Exact Liquid Glass shadow specification.
 *
 * Shadow.Default:
 * - radius: 24.dp
 * - offset: (0.dp, 4.dp)
 * - color: #000000 @ 0.10
 *
 * Shadow.Pill (PILL_SHADOW):
 * - radius: 12.dp
 * - offset: (0.dp, 2.dp)
 * - color: #000000 @ 0.30
 */
@Immutable
data class GlassShadow(
    val radius: Dp = 24.dp,
    val offset: DpOffset = DpOffset(0.dp, 4.dp),
    val color: Color = Color.Black.copy(alpha = 0.10f)
) {
    companion object {
        val Default = GlassShadow(
            radius = 24.dp,
            offset = DpOffset(0.dp, 4.dp),
            color = Color.Black.copy(alpha = 0.10f)
        )

        val Pill = GlassShadow(
            radius = 12.dp,
            offset = DpOffset(0.dp, 2.dp),
            color = Color.Black.copy(alpha = 0.30f)
        )

        val None = GlassShadow(
            radius = 0.dp,
            offset = DpOffset.Zero,
            color = Color.Transparent
        )
    }
}
