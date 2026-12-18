package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.CyberHapticsEngine
import com.example.ui.liquidglass.GlassPillGeometry
import com.example.ui.liquidglass.GlassSelectionPill
import com.example.ui.liquidglass.GlassSelectionPillSpec
import com.example.ui.liquidglass.GlassShadow
import com.example.ui.liquidglass.Highlight
import com.example.ui.liquidglass.Lens
import com.example.ui.liquidglass.LiquidGlassDefaults
import com.example.ui.liquidglass.LocalLiquidGlassBackdrop
import com.example.ui.liquidglass.LocalLiquidGlassSettings
import com.example.ui.liquidglass.liquidGlass
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TactileRoyalBlue
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.isActive
import kotlin.math.abs

enum class NavigationTab(val label: String, val arabicLabel: String, val icon: ImageVector, val tag: String) {
    BATTERY("Battery", "البطارية", Icons.Default.Bolt, "nav_battery"),
    BATTERY_SOH("Cell SOH", "صحة الخلية", Icons.Default.HealthAndSafety, "nav_soh"),
    CABLE_DNA("Cable DNA", "كابل DNA", Icons.Default.Cable, "nav_cable_dna"),
    MY_SPACE("My Space", "مساحتي", Icons.Default.Tune, "nav_my_space");

    fun getLocalizedLabel(isArabic: Boolean): String = if (isArabic) arabicLabel else label
}

/**
 * Exact FloatingBottomBar layout constants from the Liquid Glass specification.
 */
object FloatingBottomBarSpec {
    val NAV_BAR_GUTTER: Dp = 19.dp
    val NAV_BAR_LIFT: Dp = 6.dp
    val GESTURE_BAR_FLOOR: Dp = 15.dp
    val PILL_INSET: Dp = 4.dp
    val TAB_VERTICAL_PADDING: Dp = 6.5.dp
    val TAB_ICON_SIZE: Dp = 28.dp
    const val GLASS_SPRING_DAMPING_RATIO: Float = GlassSelectionPillSpec.BAR_SPRING_DAMPING_RATIO // 0.72f
    const val GLASS_SPRING_STIFFNESS: Float = GlassSelectionPillSpec.BAR_SPRING_STIFFNESS         // 320f
    const val STRETCH: Float = GlassSelectionPillSpec.BAR_STRETCH                                 // 0.16f
    const val SQUASH: Float = GlassSelectionPillSpec.BAR_SQUASH                                   // 0.5f
}

/**
 * Real-time spring-damper physics engine calibrated to the exact Liquid Glass selection pill spec:
 * - Travel: stiffness = 280.0, damping = 31.4
 * - Lift X/Y: stiffness = 250.0, dampingX = 19.0, dampingY = 22.1
 * - Material: stiffness = 1000.0, damping = 63.3
 * - Handover / smoothing taus: 0.92, 0.09s, 0.05s, 0.05s, 0.25s
 * - Squash & Stretch: SAMPLE_WINDOW = 0.3s, SENSITIVITY = 0.00007, MAX_DEFORMATION = 0.12, RESPONSE_TIME = 0.18s
 */
@Stable
private class LiquidPillPhysicsState {
    var pillX by mutableFloatStateOf(0f)
    var lift by mutableFloatStateOf(0f)
    var material by mutableFloatStateOf(0f)
    var scaleX by mutableFloatStateOf(1f)
    var scaleY by mutableFloatStateOf(1f)
    var targetX by mutableFloatStateOf(0f)
    var isInitialized by mutableStateOf(false)

    private var pillVel = 0f
    private var liftVel = 0f
    private var materialVel = 0f
    private var smoothedSpeed = 0f
    private var lastVelocitySign = 1f

    fun snapAllTo(x: Float) {
        pillX = x
        targetX = x
        pillVel = 0f
        lift = 0f
        liftVel = 0f
        material = 0f
        materialVel = 0f
        scaleX = 1f
        scaleY = 1f
        smoothedSpeed = 0f
        isInitialized = true
    }

    fun step(dtSeconds: Float, isDragging: Boolean, totalSpanPx: Float): Boolean {
        val dt = dtSeconds.coerceIn(0.001f, 0.032f)
        val subDt = dt * 0.5f

        val kTravel = if (isDragging) 1400f else GlassSelectionPillSpec.TRAVEL_STIFFNESS
        val cTravel = if (isDragging) {
            2f * 0.92f * kotlin.math.sqrt(kTravel)
        } else {
            GlassSelectionPillSpec.TRAVEL_DAMPING
        }

        val kLift = GlassSelectionPillSpec.LIFT_STIFFNESS
        val cLift = if (isDragging) GlassSelectionPillSpec.LIFT_DAMPING_X else GlassSelectionPillSpec.LIFT_DAMPING_Y

        val kMaterial = GlassSelectionPillSpec.MATERIAL_STIFFNESS
        val cMaterial = GlassSelectionPillSpec.MATERIAL_DAMPING

        repeat(2) {
            val accX = (targetX - pillX) * kTravel - pillVel * cTravel
            pillVel += accX * subDt
            pillX += pillVel * subDt

            val distanceFrac = if (totalSpanPx > 1f) {
                (1f - (abs(targetX - pillX) / totalSpanPx)).coerceIn(0f, 1f)
            } else {
                1f
            }
            val inHandover = !isDragging && distanceFrac >= GlassSelectionPillSpec.HANDOVER_START
            val speedNorm = (abs(pillVel) / 1400f).coerceIn(0f, 1f)
            val targetLift = when {
                isDragging -> 1f
                inHandover -> 0f
                else -> (speedNorm * 0.95f).coerceIn(0f, 1f)
            }

            val accLift = (targetLift - lift) * kLift - liftVel * cLift
            liftVel += accLift * subDt
            lift = (lift + liftVel * subDt).coerceIn(0f, 1f)

            val targetMat = if (isDragging || lift > 0.12f) 1f else 0f
            val accMat = (targetMat - material) * kMaterial - materialVel * cMaterial
            materialVel += accMat * subDt
            material = (material + materialVel * subDt).coerceIn(0f, 1f)
        }

        // Smooth speed & sign using exact spec taus (FOLLOW_TAU, SIGN_TAU, HANDOVER_TAU, GLASS_RETURN_TAU)
        val followAlpha = GlassSelectionPillSpec.smoothingAlpha(dt, GlassSelectionPillSpec.FOLLOW_TAU)
        smoothedSpeed += (abs(pillVel) - smoothedSpeed) * followAlpha

        val signAlpha = GlassSelectionPillSpec.smoothingAlpha(dt, GlassSelectionPillSpec.SIGN_TAU)
        val instSign = if (pillVel >= 0f) 1f else -1f
        lastVelocitySign += (instSign - lastVelocitySign) * signAlpha

        val deformation = GlassSelectionPillSpec.computeDeformation(smoothedSpeed)
        val returnAlpha = GlassSelectionPillSpec.smoothingAlpha(dt, GlassSelectionPillSpec.GLASS_RETURN_TAU)
        val clampedStretch = deformation.coerceIn(0f, GlassSelectionPillSpec.MAX_DEFORMATION)
        val desiredSX = 1f + clampedStretch
        val desiredSY = 1f - clampedStretch * FloatingBottomBarSpec.SQUASH

        scaleX += (desiredSX - scaleX) * returnAlpha
        scaleY += (desiredSY - scaleY) * returnAlpha

        val settled = !isDragging &&
            abs(targetX - pillX) < 0.25f &&
            abs(pillVel) < 1.5f &&
            lift < 0.008f &&
            abs(liftVel) < 0.02f &&
            material < 0.008f &&
            abs(scaleX - 1f) < 0.003f &&
            abs(scaleY - 1f) < 0.003f

        if (settled) {
            pillX = targetX
            pillVel = 0f
            lift = 0f
            liftVel = 0f
            material = 0f
            materialVel = 0f
            scaleX = 1f
            scaleY = 1f
            smoothedSpeed = 0f
            return false
        }
        return true
    }
}

/**
 * Floating Liquid Glass Bottom Navigation Bar built to the exact specification:
 * - Gutters: 19.dp, Lift: 6.dp, Gesture bar floor: 15.dp, Pill inset: 4.dp
 * - Tab padding: 6.5.dp, Icon size: 28.dp
 * - Real backdrop blur + 1.5x vibrancy + AGSL lens refraction (when API 31+/33+)
 * - Animated GlassSelectionPill with raised chromatic lens & exact spring physics
 */
@Composable
fun FloatingGlassNavBar(
    selectedTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit,
    modifier: Modifier = Modifier,
    isDarkMode: Boolean = false,
    accentColor: Color = TactileRoyalBlue,
    showLiquidDroplet: Boolean = true,
    dropletDragNavigationEnabled: Boolean = false
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val isArabic = LocalAppLanguage.current.isArabic
    val glassSettings = LocalLiquidGlassSettings.current
    val backdropState = LocalLiquidGlassBackdrop.current

    val bottomInsetDp = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
    val floorPadding = maxOf(bottomInsetDp, FloatingBottomBarSpec.GESTURE_BAR_FLOOR) + FloatingBottomBarSpec.NAV_BAR_LIFT

    val iconSize = FloatingBottomBarSpec.TAB_ICON_SIZE
    val barHeight = FloatingBottomBarSpec.PILL_INSET * 2 +
        FloatingBottomBarSpec.TAB_VERTICAL_PADDING * 2 + iconSize + 18.dp
    val cornerRadius = barHeight / 2f

    val physics = remember { LiquidPillPhysicsState() }
    var isDragging by remember { mutableStateOf(false) }
    var activeHoveredIndex by remember { mutableIntStateOf(selectedTab.ordinal) }
    var physicsEpoch by remember { mutableIntStateOf(0) }

    val contentInk = LiquidGlassDefaults.glassContentColor(isDarkMode)
    val inactiveInk = if (isDarkMode) Color(0xFFB4C0D2) else Color(0xFF475569)

    Box(
        modifier = modifier
            .widthIn(max = 680.dp)
            .fillMaxWidth()
            .padding(
                start = FloatingBottomBarSpec.NAV_BAR_GUTTER,
                end = FloatingBottomBarSpec.NAV_BAR_GUTTER,
                bottom = floorPadding
            )
            .height(barHeight)
            .graphicsLayer { clip = false },
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .liquidGlass(
                    isDark = isDarkMode,
                    cornerRadius = cornerRadius,
                    backdropState = backdropState,
                    lens = Lens.Default,
                    highlight = Highlight.Default,
                    shadow = GlassShadow.Default
                )
                .padding(FloatingBottomBarSpec.PILL_INSET)
        ) {
            val innerWidthPx = constraints.maxWidth.toFloat()
            val innerHeightDp = maxHeight
            val totalTabs = NavigationTab.entries.size
            val tabWidthPx = if (totalTabs > 0) innerWidthPx / totalTabs else 1f
            val tabWidthDp = with(density) { tabWidthPx.toDp() }

            fun slotStartX(index: Int): Float {
                val visualIndex = if (isRtl) (totalTabs - 1 - index) else index
                return visualIndex * tabWidthPx
            }

            fun xToTabIndex(x: Float): Int {
                val visualSlot = (x / tabWidthPx).toInt().coerceIn(0, totalTabs - 1)
                return if (isRtl) (totalTabs - 1 - visualSlot) else visualSlot
            }

            LaunchedEffect(innerWidthPx, isRtl, glassSettings.reduceAnimation) {
                if (innerWidthPx > 0f) {
                    val target = slotStartX(selectedTab.ordinal)
                    if (!physics.isInitialized || glassSettings.reduceAnimation) {
                        physics.snapAllTo(target)
                        activeHoveredIndex = selectedTab.ordinal
                    } else if (!isDragging) {
                        physics.targetX = target
                        physicsEpoch++
                    }
                }
            }

            LaunchedEffect(selectedTab, glassSettings.reduceAnimation) {
                if (physics.isInitialized && !isDragging) {
                    activeHoveredIndex = selectedTab.ordinal
                    val target = slotStartX(selectedTab.ordinal)
                    if (glassSettings.reduceAnimation) {
                        physics.snapAllTo(target)
                    } else if (abs(target - physics.targetX) > 0.5f) {
                        physics.targetX = target
                        physicsEpoch++
                    }
                }
            }

            LaunchedEffect(physicsEpoch, isDragging, innerWidthPx, glassSettings.reduceAnimation) {
                if (!physics.isInitialized || innerWidthPx <= 0f) return@LaunchedEffect
                if (glassSettings.reduceAnimation) {
                    physics.snapAllTo(physics.targetX)
                    return@LaunchedEffect
                }
                var lastNanos = 0L
                while (isActive) {
                    var keepRunning = true
                    withFrameNanos { frameNanos ->
                        val dt = if (lastNanos == 0L) 0.016f else (frameNanos - lastNanos) / 1_000_000_000f
                        lastNanos = frameNanos
                        keepRunning = physics.step(dt, isDragging, innerWidthPx)
                    }
                    if (!keepRunning) break
                }
            }

            val currentSelectedTab by rememberUpdatedState(selectedTab)
            val currentOnTabSelected by rememberUpdatedState(onTabSelected)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(innerWidthPx, isRtl, dropletDragNavigationEnabled) {
                        val touchSlopPx = viewConfiguration.touchSlop
                        coroutineScope {
                            while (isActive) {
                                awaitPointerEventScope {
                                    val down = awaitFirstDown(
                                        requireUnconsumed = false,
                                        pass = PointerEventPass.Initial
                                    )
                                    val startX = down.position.x
                                    val clampedCenter = (startX - tabWidthPx * 0.5f)
                                        .coerceIn(0f, (innerWidthPx - tabWidthPx).coerceAtLeast(0f))
                                    val initialIndex = xToTabIndex(startX.coerceIn(0f, innerWidthPx))

                                    var didDrag = false
                                    var lastHapticIndex = currentSelectedTab.ordinal

                                    if (dropletDragNavigationEnabled) {
                                        isDragging = true
                                        physicsEpoch++
                                        physics.targetX = clampedCenter
                                        activeHoveredIndex = initialIndex
                                    }

                                    try {
                                        while (true) {
                                            val event = awaitPointerEvent(PointerEventPass.Initial)
                                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                            if (!change.pressed) break

                                            val currentX = change.position.x
                                            if (!didDrag && abs(currentX - startX) > touchSlopPx) {
                                                didDrag = true
                                                if (!isDragging) {
                                                    isDragging = true
                                                    physicsEpoch++
                                                }
                                            }

                                            if (didDrag || dropletDragNavigationEnabled) {
                                                val targetSlotStart = (currentX - tabWidthPx * 0.5f)
                                                    .coerceIn(0f, (innerWidthPx - tabWidthPx).coerceAtLeast(0f))
                                                physics.targetX = targetSlotStart

                                                val hoveredIndex = xToTabIndex(currentX.coerceIn(0f, innerWidthPx))
                                                if (dropletDragNavigationEnabled) {
                                                    if (hoveredIndex != activeHoveredIndex) {
                                                        activeHoveredIndex = hoveredIndex
                                                        CyberHapticsEngine.triggerTactileTick(context)
                                                        currentOnTabSelected(NavigationTab.entries[hoveredIndex])
                                                    }
                                                } else if (hoveredIndex != lastHapticIndex) {
                                                    lastHapticIndex = hoveredIndex
                                                    CyberHapticsEngine.triggerTactileTick(context)
                                                }

                                                if (didDrag) {
                                                    change.consume()
                                                }
                                            }
                                        }
                                    } finally {
                                        isDragging = false
                                    }

                                    if (dropletDragNavigationEnabled) {
                                        val finalIndex = activeHoveredIndex
                                        physics.targetX = slotStartX(finalIndex)
                                        physicsEpoch++
                                        CyberHapticsEngine.triggerTactileTick(context)
                                        currentOnTabSelected(NavigationTab.entries[finalIndex])
                                    } else if (didDrag) {
                                        val currentIdx = currentSelectedTab.ordinal
                                        activeHoveredIndex = currentIdx
                                        physics.targetX = slotStartX(currentIdx)
                                        physicsEpoch++
                                    } else {
                                        activeHoveredIndex = initialIndex
                                        physics.targetX = slotStartX(initialIndex)
                                        physicsEpoch++
                                    }
                                }
                            }
                        }
                    }
            ) {
                // Layer 1: Raised Liquid Glass Selection Pill
                if (showLiquidDroplet && physics.isInitialized) {
                    GlassSelectionPill(
                        geometry = GlassPillGeometry(
                            offsetXPx = physics.pillX,
                            widthDp = tabWidthDp,
                            heightDp = innerHeightDp,
                            scaleX = physics.scaleX,
                            scaleY = physics.scaleY,
                            elevationProgress = maxOf(physics.lift, physics.material * 0.6f)
                        ),
                        isDark = isDarkMode,
                        accentTint = accentColor,
                        backdropState = backdropState
                    )
                }

                // Layer 2: Navigation Tabs Row
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavigationTab.entries.forEachIndexed { index, tab ->
                        val isCurrentActive = if (isDragging) index == activeHoveredIndex else tab == selectedTab
                        val iconTint by animateColorAsState(
                            targetValue = if (isCurrentActive) accentColor else inactiveInk,
                            animationSpec = if (glassSettings.reduceAnimation) {
                                snap()
                            } else {
                                spring(
                                    dampingRatio = FloatingBottomBarSpec.GLASS_SPRING_DAMPING_RATIO,
                                    stiffness = FloatingBottomBarSpec.GLASS_SPRING_STIFFNESS
                                )
                            },
                            label = "tabIconTint"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag(tab.tag)
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    activeHoveredIndex = index
                                    CyberHapticsEngine.triggerTactileTick(context)
                                    onTabSelected(tab)
                                }
                                .padding(
                                    horizontal = 2.dp,
                                    vertical = FloatingBottomBarSpec.TAB_VERTICAL_PADDING
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.getLocalizedLabel(isArabic),
                                    tint = iconTint,
                                    modifier = Modifier.size(iconSize)
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = tab.getLocalizedLabel(isArabic),
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = if (isCurrentActive) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.2.sp,
                                    color = if (isCurrentActive) contentInk else inactiveInk,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
