package com.example.ui.liquidglass

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Exact FrostedTopBar dimensions from Liquid Glass specification.
 *
 * - TopBarContentHeight = 52.dp
 * - TopBarContentGap = 12.dp
 * - TOP_CONTROL_SIZE = 44.dp (with minimumInteractiveComponentSize() for >= 48.dp touch target)
 * - ACTION_GAP = 10.dp
 * - ACTION_EDGE_INSET = 1.5.dp
 */
object FrostedTopBarSpec {
    val TopBarContentHeight: Dp = TopFadeBlurSpec.TopBarContentHeight // 52.dp
    val TopBarContentGap: Dp = TopFadeBlurSpec.TopBarContentGap       // 12.dp
    val TOP_CONTROL_SIZE: Dp = 44.dp
    val ACTION_GAP: Dp = 10.dp
    val ACTION_EDGE_INSET: Dp = 1.5.dp
}

/**
 * Reusable Liquid Glass top bar with progressive backdrop blur (`TopFadeBlur`).
 */
@Composable
fun FrostedTopBar(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit = {},
    titleContent: @Composable RowScope.() -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val density = LocalDensity.current
    val statusBarHeight = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
    val totalHeight = statusBarHeight + FrostedTopBarSpec.TopBarContentHeight + 6.dp

    Box(modifier = modifier.fillMaxWidth()) {
        TopFadeBlur(
            height = totalHeight,
            isDark = isDark
        )

        androidx.compose.foundation.layout.Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(FrostedTopBarSpec.TopBarContentHeight)
                    .padding(horizontal = 12.dp + FrostedTopBarSpec.ACTION_EDGE_INSET),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(FrostedTopBarSpec.ACTION_GAP)
            ) {
                leading()
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    content = titleContent
                )
                actions()
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

/**
 * Circular Liquid Glass action button sized visually to TOP_CONTROL_SIZE (44.dp)
 * while strictly reserving a >= 48.dp accessible touch target via minimumInteractiveComponentSize().
 */
@Composable
fun FrostedTopControlButton(
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .size(FrostedTopBarSpec.TOP_CONTROL_SIZE)
            .liquidGlass(
                isDark = isDark,
                cornerRadius = FrostedTopBarSpec.TOP_CONTROL_SIZE / 2f,
                lens = Lens.Default,
                highlight = Highlight.Default,
                shadow = GlassShadow.Pill.copy(color = GlassShadow.Pill.color.copy(alpha = 0.14f))
            )
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}
