package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.CyberHapticsEngine
import com.example.ui.components.FloatingBottomBarSpec
import com.example.ui.components.FloatingGlassNavBar
import com.example.ui.components.InAppUpdateDialog
import com.example.ui.components.LiquidGlassLabDialog
import com.example.ui.components.LuxurySettingsDrawer
import com.example.ui.components.LuxuryTopBar
import com.example.ui.components.NavigationTab
import com.example.ui.components.UnsupportedModeDialog
import com.example.ui.components.thermalLiquidGlassBackground
import com.example.ui.liquidglass.FrostedTopBarSpec
import com.example.ui.liquidglass.LocalLiquidGlassBackdrop
import com.example.ui.liquidglass.liquidGlassBackdropSource
import com.example.ui.liquidglass.rememberLiquidGlassBackdropState
import com.example.ui.screens.Page1LivingBatteryScreen
import com.example.ui.screens.Page3BatterySohScreen
import com.example.ui.screens.Page4CableDnaScreen
import com.example.ui.screens.Page5MySpaceScreen
import com.example.ui.theme.LocalAmpereTheme
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.TactileRoyalBlue
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.isActive
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun AmperePulseApp(
    viewModel: AmperePulseViewModel,
    cloudUserEmail: String? = null,
    isGuestMode: Boolean = false,
    onUpdateCloudOwnerName: ((String) -> Unit)? = null,
    onSignOutRequested: (() -> Unit)? = null
) {
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val voltageHistory by viewModel.voltageHistory.collectAsStateWithLifecycle()
    val currentHistory by viewModel.currentHistory.collectAsStateWithLifecycle()
    val wattageHistory by viewModel.wattageHistory.collectAsStateWithLifecycle()
    val temperatureHistory by viewModel.temperatureHistory.collectAsStateWithLifecycle()
    val sessionLogs by viewModel.sessionLogs.collectAsStateWithLifecycle()

    val cableResult by viewModel.cableResult.collectAsStateWithLifecycle()
    val sohPrediction by viewModel.sohPrediction.collectAsStateWithLifecycle()
    val deviceProfile by viewModel.deviceProfile.collectAsStateWithLifecycle()

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val themeConfig by viewModel.themeConfig.collectAsStateWithLifecycle()
    val isSettingsOpen by viewModel.isSettingsMenuOpen.collectAsStateWithLifecycle()
    val isLiquidGlassLabOpen by viewModel.isLiquidGlassLabOpen.collectAsStateWithLifecycle()
    val appUsageSnapshot by viewModel.appUsageSnapshot.collectAsStateWithLifecycle()
    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()
    val updateUiState by viewModel.updateUiState.collectAsStateWithLifecycle()
    val unsupportedModeAlert by viewModel.unsupportedModeAlert.collectAsStateWithLifecycle()
    val hostContext = LocalContext.current

    val isDark = themeConfig.isDarkMode

    LaunchedEffect(selectedTab) {
        viewModel.setSohPageActive(selectedTab == NavigationTab.BATTERY_SOH)
        viewModel.setMySpacePageActive(selectedTab == NavigationTab.MY_SPACE)
    }

    // Back handling priority: close lab -> close drawer -> return to BATTERY tab
    BackHandler(enabled = isLiquidGlassLabOpen) {
        viewModel.toggleLiquidGlassLab(false)
    }

    BackHandler(enabled = !isLiquidGlassLabOpen && isSettingsOpen) {
        viewModel.toggleSettingsMenu(false)
    }

    if (!isLiquidGlassLabOpen && !isSettingsOpen && selectedTab != NavigationTab.BATTERY) {
        BackHandler {
            viewModel.selectTab(NavigationTab.BATTERY)
        }
    }

    // Clean thermal-aware accent for Light/Dark Liquid Glass UI (no custom themes, no Pro mode)
    val activeAccent = when {
        themeConfig.isSimpleMode -> if (isDark) Color(0xFF7B8FA6) else Color(0xFF475569)
        selectedTab == NavigationTab.BATTERY -> when {
            telemetry.temperatureC >= 42f -> Color(0xFFFF3D00)
            telemetry.temperatureC >= 39.5f -> Color(0xFFFF9100)
            telemetry.temperatureC <= 34f -> Color(0xFF00B0FF)
            else -> telemetry.livingState.neonPrimary
        }
        else -> if (isDark) Color(0xFF448AFF) else TactileRoyalBlue
    }

    MyApplicationTheme(
        isDarkMode = isDark,
        accentColor = activeAccent,
        graphicsMode = themeConfig.graphicsMode,
        appLanguage = themeConfig.appLanguage,
        themeConfig = themeConfig
    ) {
        val resolvedTheme = LocalAmpereTheme.current
        val rootBg = resolvedTheme.background
        val backdropState = rememberLiquidGlassBackdropState()

        val density = LocalDensity.current
        val statusBarTopDp = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
        val navBarsBottomDp = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
        val navBarsBottomPx = WindowInsets.navigationBars.getBottom(density).toFloat()
        val topOverlayPadding = statusBarTopDp + FrostedTopBarSpec.TopBarContentHeight + 12.dp
        val bottomOverlayPadding = maxOf(navBarsBottomDp, FloatingBottomBarSpec.GESTURE_BAR_FLOOR) +
            FloatingBottomBarSpec.NAV_BAR_LIFT +
            FloatingBottomBarSpec.PILL_INSET * 2 +
            FloatingBottomBarSpec.TAB_VERTICAL_PADDING * 2 +
            FloatingBottomBarSpec.TAB_ICON_SIZE + 26.dp

        CompositionLocalProvider(LocalLiquidGlassBackdrop provides backdropState) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Layer 0: Recorded live backdrop source (background + scrolling pages)
                // FrostedTopBar, TopFadeBlur, FloatingGlassNavBar, GlassSelectionPill & Drawer blur/refract REAL pixels beneath them!
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .liquidGlassBackdropSource(backdropState)
                        .then(
                            if (selectedTab == NavigationTab.BATTERY) {
                                Modifier.thermalLiquidGlassBackground(
                                    temperatureC = telemetry.temperatureC,
                                    isDarkMode = isDark,
                                    glowIntensity = if (themeConfig.isSimpleMode) 0f else themeConfig.glowIntensity,
                                    criticalTempThreshold = 42.0f,
                                    normalTempThreshold = 34.0f
                                )
                            } else if (themeConfig.isSimpleMode) {
                                Modifier.background(rootBg)
                            } else {
                                Modifier
                                    .background(rootBg)
                                    .graphicsLayer { clip = false }
                                    .drawBehind {
                                        val auraColor = activeAccent
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = if (isDark) {
                                                    listOf(
                                                        auraColor.copy(alpha = 0.14f * themeConfig.glowIntensity),
                                                        auraColor.copy(alpha = 0.04f),
                                                        Color.Transparent
                                                    )
                                                } else {
                                                    listOf(
                                                        auraColor.copy(alpha = 0.10f * themeConfig.glowIntensity),
                                                        Color.Transparent
                                                    )
                                                },
                                                center = Offset(size.width * 0.5f, size.height * 0.16f),
                                                radius = size.width * 0.90f
                                            )
                                        )
                                        // Subtle prism orb at bottom to make bottom glass bar refraction visible
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    Color(0xFF00C7BE).copy(alpha = if (isDark) 0.12f else 0.09f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(size.width * 0.22f, size.height * 0.88f),
                                                radius = size.width * 0.65f
                                            )
                                        )
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    Color(0xFFAF52DE).copy(alpha = if (isDark) 0.11f else 0.08f),
                                                    Color.Transparent
                                                ),
                                                center = Offset(size.width * 0.80f, size.height * 0.86f),
                                                radius = size.width * 0.60f
                                            )
                                        )
                                    }
                            }
                        )
                ) {
                    val bottomBannerExclusionPx = with(density) { 96.dp.toPx() } + navBarsBottomPx
                    val swipeTriggerPx = with(density) { 30.dp.toPx() }
                    val isRtlLayout = themeConfig.appLanguage.isArabic

                    Box(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .align(Alignment.TopCenter)
                            .fillMaxSize()
                            .padding(top = topOverlayPadding, bottom = bottomOverlayPadding)
                            .pointerInput(isSettingsOpen, isLiquidGlassLabOpen, bottomBannerExclusionPx, isRtlLayout) {
                                if (isSettingsOpen || isLiquidGlassLabOpen) return@pointerInput
                                val touchSlop = viewConfiguration.touchSlop
                                coroutineScope {
                                    while (isActive) {
                                        awaitPointerEventScope {
                                            val down = awaitFirstDown(
                                                requireUnconsumed = false,
                                                pass = PointerEventPass.Main
                                            )
                                            val inDrawerEdgeHalf = if (isRtlLayout) {
                                                down.position.x <= size.width * 0.5f
                                            } else {
                                                down.position.x >= size.width * 0.5f
                                            }
                                            val aboveBottomBanner = down.position.y <= (size.height - bottomBannerExclusionPx)
                                            if (!inDrawerEdgeHalf || !aboveBottomBanner) {
                                                return@awaitPointerEventScope
                                            }

                                            val startX = down.position.x
                                            val startY = down.position.y

                                            while (true) {
                                                val event = awaitPointerEvent(PointerEventPass.Main)
                                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                                if (!change.pressed || change.isConsumed) break

                                                val totalDx = change.position.x - startX
                                                val totalDy = change.position.y - startY

                                                if (abs(totalDy) > touchSlop && abs(totalDy) >= abs(totalDx)) {
                                                    break
                                                }

                                                val swipeTriggered = if (isRtlLayout) totalDx > swipeTriggerPx else totalDx < -swipeTriggerPx
                                                if (swipeTriggered && abs(totalDx) > abs(totalDy) * 1.35f) {
                                                    change.consume()
                                                    CyberHapticsEngine.triggerTactileTick(hostContext)
                                                    viewModel.toggleSettingsMenu(true)
                                                    break
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                    ) {
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                if (themeConfig.isSimpleMode || themeConfig.reduceAnimation) {
                                    fadeIn(snap()) togetherWith fadeOut(snap())
                                } else {
                                    val isMovingForward = targetState.ordinal > initialState.ordinal
                                    val dirSign = if (isRtlLayout) -1 else 1
                                    (slideInHorizontally(
                                        initialOffsetX = {
                                            (if (isMovingForward) 1 else -1) * dirSign * (it * 0.14f).toInt()
                                        },
                                        animationSpec = spring(
                                            dampingRatio = 0.94f,
                                            stiffness = 500f
                                        )
                                    ) + fadeIn(
                                        animationSpec = tween(200)
                                    )).togetherWith(
                                        slideOutHorizontally(
                                            targetOffsetX = {
                                                (if (isMovingForward) -1 else 1) * dirSign * (it * 0.10f).toInt()
                                            },
                                            animationSpec = spring(
                                                dampingRatio = 0.94f,
                                                stiffness = 500f
                                            )
                                        ) + fadeOut(
                                            animationSpec = tween(150)
                                        )
                                    )
                                }
                            },
                            label = "120HzUltraFluidPageTransition"
                        ) { tab ->
                            when (tab) {
                                NavigationTab.BATTERY -> Page1LivingBatteryScreen(
                                    telemetry = telemetry,
                                    themeConfig = themeConfig,
                                    deviceProfile = deviceProfile,
                                    appUsageSnapshot = appUsageSnapshot,
                                    onRefreshAppUsage = { viewModel.refreshAppBatteryUsage(force = true) }
                                )
                                NavigationTab.BATTERY_SOH -> Page3BatterySohScreen(
                                    telemetry = telemetry,
                                    themeConfig = themeConfig,
                                    sohPrediction = sohPrediction,
                                    onRecalibrateSoh = { addLog -> viewModel.recalibrateSohPrediction(addLog) }
                                )
                                NavigationTab.CABLE_DNA -> Page4CableDnaScreen(
                                    telemetry = telemetry,
                                    themeConfig = themeConfig,
                                    cableResult = cableResult,
                                    deviceProfile = deviceProfile,
                                    onRunDiagnosticSweep = { viewModel.runCableDiagnosticSweep() }
                                )
                                NavigationTab.MY_SPACE -> Page5MySpaceScreen(
                                    telemetry = telemetry,
                                    voltageHistory = voltageHistory,
                                    currentHistory = currentHistory,
                                    wattageHistory = wattageHistory,
                                    temperatureHistory = temperatureHistory,
                                    sessionLogs = sessionLogs,
                                    themeConfig = themeConfig,
                                    userAccount = userAccount,
                                    deviceProfile = deviceProfile,
                                    cloudUserEmail = cloudUserEmail,
                                    isGuestMode = isGuestMode,
                                    onUpdateOwnerName = { newName ->
                                        viewModel.updateOwnerName(newName)
                                        onUpdateCloudOwnerName?.invoke(newName)
                                    },
                                    onSignOutRequested = onSignOutRequested
                                )
                            }
                        }

                        if (themeConfig.showFpsOverlay && !themeConfig.isSimpleMode) {
                            FpsOverlayBadge(
                                accentColor = activeAccent,
                                isDarkMode = isDark,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 6.dp, end = 12.dp)
                            )
                        }
                    }
                }

                // Layer 1: Floating Frosted Top Bar with TopFadeBlur & Liquid Glass Lab Button
                val isArabic = themeConfig.appLanguage.isArabic
                LuxuryTopBar(
                    title = "VOLT CORE",
                    subtitle = when (selectedTab) {
                        NavigationTab.BATTERY -> if (isArabic) "مراقبة الطاقة اللحظية" else "Real-Time Power Telemetry"
                        NavigationTab.BATTERY_SOH -> if (isArabic) "صحة الخلية ودورات الشحن" else "Cell Health & Cycle Analytics"
                        NavigationTab.CABLE_DNA -> if (isArabic) "فحص الكابل وبروتوكول الشحن" else "Cable & Protocol Diagnostics"
                        NavigationTab.MY_SPACE -> if (isArabic) "وحدة القياس الحية والسجل" else "Live Oscilloscope & Logs"
                    },
                    isMenuOpen = isSettingsOpen,
                    onMenuToggle = { viewModel.toggleSettingsMenu(!isSettingsOpen) },
                    themeConfig = themeConfig,
                    isGraphicsLockedLowEnd = deviceProfile.isLowEndDevice,
                    onToggleDarkMode = {
                        CyberHapticsEngine.triggerTactileTick(hostContext)
                        viewModel.updateThemeConfig(themeConfig.copy(isDarkMode = !isDark))
                    },
                    onOpenLiquidGlassLab = {
                        CyberHapticsEngine.triggerTactileTick(hostContext)
                        viewModel.toggleLiquidGlassLab(true)
                    },
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Layer 2: Floating Liquid Glass Bottom Navigation Bar with raised selection pill
                FloatingGlassNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = { viewModel.selectTab(it) },
                    accentColor = activeAccent,
                    isDarkMode = isDark,
                    showLiquidDroplet = themeConfig.showLiquidDroplet,
                    dropletDragNavigationEnabled = themeConfig.dropletDragNavigationEnabled,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )

                // Layer 3: Slide-Over Liquid Glass Settings Drawer
                LuxurySettingsDrawer(
                    isOpen = isSettingsOpen,
                    onClose = { viewModel.toggleSettingsMenu(false) },
                    themeConfig = themeConfig,
                    deviceProfile = deviceProfile,
                    onConfigChange = { viewModel.updateThemeConfig(it) },
                    onOpenLiquidGlassLab = { viewModel.toggleLiquidGlassLab(true) },
                    onResetLiquidGlassDefaults = { viewModel.resetLiquidGlassDefaults() },
                    updateUiState = updateUiState,
                    onCheckUpdates = {
                        viewModel.checkForAppUpdates(
                            openDialogImmediatelyOnManual = true,
                            autoDownloadIfFound = true
                        )
                    },
                    onOpenUpdateDialog = { viewModel.openUpdatePreviewDialog() },
                    onTriggerUpdate = { viewModel.triggerAppUpdate(hostContext) },
                    onCancelDownload = { viewModel.cancelAppUpdateDownload() }
                )

                // Interactive Liquid Glass Lab Dialog (مختبر الزجاج السائل)
                LiquidGlassLabDialog(
                    isOpen = isLiquidGlassLabOpen,
                    themeConfig = themeConfig,
                    onClose = { viewModel.toggleLiquidGlassLab(false) },
                    onConfigChange = { viewModel.updateThemeConfig(it) },
                    onResetDefaults = { viewModel.resetLiquidGlassDefaults() }
                )

                // Compact In-App Auto-Update Modal Dialog
                InAppUpdateDialog(
                    state = updateUiState,
                    themeConfig = themeConfig,
                    accentColor = activeAccent,
                    onDismiss = { viewModel.dismissUpdateDialog() },
                    onUpdateClick = { viewModel.triggerAppUpdate(hostContext) },
                    onCancelDownload = { viewModel.cancelAppUpdateDownload() }
                )

                // Unsupported Hardware Graphics Mode Modal Alert
                UnsupportedModeDialog(
                    alert = unsupportedModeAlert,
                    deviceProfile = deviceProfile,
                    themeConfig = themeConfig,
                    onDismiss = { viewModel.dismissUnsupportedModeAlert() }
                )
            }
        }
    }
}

@Composable
private fun FpsOverlayBadge(
    accentColor: Color,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier
) {
    var displayedFps by remember { mutableIntStateOf(60) }

    LaunchedEffect(Unit) {
        var frameCount = 0
        var windowStartNanos = 0L
        while (isActive) {
            withFrameNanos { frameNanos ->
                if (windowStartNanos == 0L) {
                    windowStartNanos = frameNanos
                } else {
                    frameCount++
                    val elapsedNanos = frameNanos - windowStartNanos
                    if (elapsedNanos >= 500_000_000L) {
                        val fps = ((frameCount * 1_000_000_000.0) / elapsedNanos).roundToInt().coerceIn(1, 240)
                        displayedFps = fps
                        frameCount = 0
                        windowStartNanos = frameNanos
                    }
                }
            }
        }
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isDarkMode) Color(0xCC0F172A) else Color(0xDDEEF2F7)
            )
            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(accentColor)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = "$displayedFps FPS",
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = accentColor
        )
    }
}
