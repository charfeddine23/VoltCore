package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Science
import com.example.BuildConfig
import com.example.data.AppLanguage
import com.example.data.DeviceHardwareProfile
import com.example.data.GraphicsMode
import com.example.ui.AmperePulseViewModel.UnsupportedModeAlert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.isActive
import kotlin.math.abs
import com.example.audio.CyberHapticsEngine
import com.example.data.GlassThemeConfig
import com.example.data.TemperatureUnit
import com.example.data.update.InAppUpdateUiState
import com.example.ui.liquidglass.FrostedTopBar
import com.example.ui.liquidglass.FrostedTopBarSpec
import com.example.ui.liquidglass.FrostedTopControlButton
import com.example.ui.liquidglass.GlassShadow
import com.example.ui.liquidglass.Highlight
import com.example.ui.liquidglass.Lens
import com.example.ui.liquidglass.LiquidGlassDefaults
import com.example.ui.liquidglass.liquidGlass
import com.example.ui.theme.LocalAmpereTheme
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.TactileAmber
import com.example.ui.theme.TactileCoralRed
import com.example.ui.theme.TactileCyan
import com.example.ui.theme.TactileGreen
import com.example.ui.theme.TactileViolet
import com.example.ui.theme.TextCharcoal
import com.example.ui.theme.TextSlate
import com.example.ui.theme.TextWhite
import java.util.Locale

private const val VOLT_RIBBON_OUTER =
    "M3.6,14.8 C3.1,13.5 4.2,12.3 6.2,12.3 L12.0,12.3 C14.6,12.3 16.5,13.7 18.0,16.4 L28.4,34.4 C29.3,35.9 31.2,35.7 32.7,34.0 L42.2,21.5 C43.2,20.3 44.3,21.0 43.2,22.8 L30.8,38.9 C27.2,43.1 23.0,44.7 19.6,43.8 C18.1,43.4 16.9,42.1 15.8,40.0 L3.9,16.2 Z"

private const val VOLT_RIBBON_HIGHLIGHT =
    "M4.2,13.3 C6.5,12.4 9.0,13.2 10.7,15.8 L21.8,35.5 C23.3,38.1 25.7,38.4 28.0,36.2 L32.2,32.0 L28.5,35.4 C25.9,37.7 23.5,37.1 22.0,34.5 L11.4,15.8 C9.8,13.3 7.2,12.6 4.2,13.3 Z"

private const val VOLT_CORE_BOLT =
    "M40.2,9.0 L21.8,25.2 L29.4,25.2 L19.6,44.4 L44.4,20.8 L35.0,20.8 Z"

/**
 * Precision-crafted, theme- & size-adaptive Volt Core emblem.
 * Features the sculptural 3D V-ribbon and electric lightning bolt, adapting cleanly
 * across Light, Dark, Standard, and Simple modes.
 */
@Composable
fun AmpereBrandEmblem(
    size: Dp,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    val resolvedTheme = LocalAmpereTheme.current
    val isDark = resolvedTheme.isDark
    val isSimple = resolvedTheme.isSimpleMode

    val parsedPaths = remember {
        val parser = PathParser()
        Triple(
            parser.parsePathString(VOLT_RIBBON_OUTER).toPath(),
            parser.parsePathString(VOLT_RIBBON_HIGHLIGHT).toPath(),
            parser.parsePathString(VOLT_CORE_BOLT).toPath()
        )
    }

    val ribbonStartColor = when {
        isSimple -> if (isDark) Color(0xFF94A3B8) else Color(0xFF1E293B)
        isDark -> lerp(Color(0xFF1C2742), resolvedTheme.surface, 0.30f)
        else -> Color(0xFF0A0F1D)
    }
    val ribbonEndColor = when {
        isSimple -> if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155)
        isDark -> lerp(Color(0xFF34476E), resolvedTheme.textPrimary, 0.22f)
        else -> Color(0xFF1D2842)
    }
    val ribbonBorderTint = when {
        isDark -> resolvedTheme.textPrimary.copy(alpha = 0.28f)
        else -> Color(0xFF3B4B6B).copy(alpha = 0.25f)
    }
    val boltTopColor = if (isSimple) resolvedTheme.accent else lerp(Color(0xFF00D4FF), resolvedTheme.secondaryAccent, 0.25f)
    val boltBottomColor = if (isSimple) resolvedTheme.accent else lerp(Color(0xFF005CFF), resolvedTheme.accent, 0.25f)

    val semanticsMod = if (contentDescription != null) {
        modifier.semantics { this.contentDescription = contentDescription }
    } else {
        modifier
    }

    Canvas(modifier = semanticsMod.size(size)) {
        val scaleFactor = minOf(this.size.width, this.size.height) / 48f
        val ribbonBrush = Brush.linearGradient(
            colors = listOf(ribbonStartColor, ribbonEndColor, ribbonStartColor),
            start = Offset(4f, 12f),
            end = Offset(34f, 44f)
        )
        val boltBrush = Brush.linearGradient(
            colors = listOf(boltTopColor, lerp(boltTopColor, boltBottomColor, 0.55f), boltBottomColor),
            start = Offset(40f, 9f),
            end = Offset(20f, 44f)
        )

        withTransform({
            scale(scaleFactor, scaleFactor, Offset.Zero)
        }) {
            // 1. Sculptural V-ribbon base
            drawPath(path = parsedPaths.first, brush = ribbonBrush, style = Fill)
            if (isDark && !isSimple) {
                drawPath(
                    path = parsedPaths.first,
                    color = ribbonBorderTint,
                    style = Stroke(width = 0.85f, join = StrokeJoin.Round)
                )
            }
            if (!isSimple) {
                drawPath(
                    path = parsedPaths.second,
                    color = Color.White.copy(alpha = if (isDark) 0.22f else 0.14f),
                    style = Fill
                )
            }

            // 2. Electric Cyan-to-Blue Lightning Bolt
            drawPath(path = parsedPaths.third, brush = boltBrush, style = Fill)
            if (!isSimple) {
                drawPath(
                    path = parsedPaths.third,
                    color = Color.White.copy(alpha = 0.28f),
                    style = Stroke(width = 0.55f, join = StrokeJoin.Miter)
                )
            }
        }
    }
}

/**
 * Liquid Glass Top Header backed by progressive TopFadeBlur (52.dp content height,
 * 44.dp circular glass buttons with >= 48.dp touch targets, 10.dp gap).
 */
@Composable
fun LuxuryTopBar(
    title: String,
    subtitle: String,
    isMenuOpen: Boolean,
    onMenuToggle: () -> Unit,
    themeConfig: GlassThemeConfig,
    isGraphicsLockedLowEnd: Boolean = false,
    onToggleDarkMode: () -> Unit = {},
    onOpenLiquidGlassLab: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDark = themeConfig.isDarkMode
    val isArabic = themeConfig.appLanguage.isArabic
    val resolvedTheme = LocalAmpereTheme.current
    val accentColor = resolvedTheme.accent
    val titleColor = LiquidGlassDefaults.glassContentColor(isDark)
    val subColor = resolvedTheme.textSecondary

    FrostedTopBar(
        isDark = isDark,
        modifier = modifier,
        leading = {
            AmpereBrandEmblem(
                size = 26.dp,
                contentDescription = if (isArabic) "شعار Volt Core" else "Volt Core Emblem",
                modifier = Modifier.testTag("in_app_brand_icon")
            )
        },
        titleContent = {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = (-0.2).sp,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (isGraphicsLockedLowEnd) TactileAmber else accentColor)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = subtitle,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.5.sp,
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        actions = {
            // Direct button to open Liquid Glass Lab (مختبر الزجاج السائل)
            FrostedTopControlButton(
                isDark = isDark,
                onClick = onOpenLiquidGlassLab,
                testTag = "open_liquid_glass_lab_button"
            ) {
                Icon(
                    imageVector = Icons.Default.Science,
                    contentDescription = if (isArabic) "فتح مختبر الزجاج السائل" else "Open Liquid Glass Lab",
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Quick Light / Dark Mode switch
            FrostedTopControlButton(
                isDark = isDark,
                onClick = onToggleDarkMode,
                testTag = "top_bar_theme_mode_button"
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = if (isArabic) {
                        if (isDark) "تبديل إلى الوضع النهاري" else "تبديل إلى الوضع الليلي"
                    } else {
                        if (isDark) "Switch to Light Mode" else "Switch to Dark Mode"
                    },
                    tint = titleColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Luxury animated hamburger menu button
            LuxuryHamburgerButton(
                isOpen = isMenuOpen,
                onClick = onMenuToggle,
                accentColor = accentColor,
                isDarkMode = isDark
            )
        }
    )
}

/**
 * Animated 3-line luxury hamburger button using Spring physics
 */
@Composable
fun LuxuryHamburgerButton(
    isOpen: Boolean,
    onClick: () -> Unit,
    accentColor: Color,
    isDarkMode: Boolean,
    modifier: Modifier = Modifier
) {
    val line1Rotate by animateFloatAsState(
        targetValue = if (isOpen) 45f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
        label = "line1Rotate"
    )
    val line2Alpha by animateFloatAsState(
        targetValue = if (isOpen) 0f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "line2Alpha"
    )
    val line3Rotate by animateFloatAsState(
        targetValue = if (isOpen) -45f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
        label = "line3Rotate"
    )
    val line1TranslateY by animateFloatAsState(
        targetValue = if (isOpen) 6.5f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
        label = "line1Y"
    )
    val line3TranslateY by animateFloatAsState(
        targetValue = if (isOpen) -6.5f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium),
        label = "line3Y"
    )

    val lineColor = LiquidGlassDefaults.glassContentColor(isDarkMode)

    Box(
        modifier = modifier
            .testTag("luxury_hamburger_button")
            .minimumInteractiveComponentSize()
            .size(FrostedTopBarSpec.TOP_CONTROL_SIZE)
            .liquidGlass(
                isDark = isDarkMode,
                cornerRadius = FrostedTopBarSpec.TOP_CONTROL_SIZE / 2f,
                lens = Lens.Default,
                highlight = Highlight.Default,
                shadow = GlassShadow.Pill.copy(color = GlassShadow.Pill.color.copy(alpha = 0.14f))
            )
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(11.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.size(22.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.2.dp)
                    .graphicsLayer {
                        rotationZ = line1Rotate
                        translationY = line1TranslateY * density
                    }
                    .clip(CircleShape)
                    .background(if (isOpen) accentColor else lineColor)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(2.2.dp)
                    .graphicsLayer { alpha = line2Alpha }
                    .clip(CircleShape)
                    .background(lineColor)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.2.dp)
                    .graphicsLayer {
                        rotationZ = line3Rotate
                        translationY = line3TranslateY * density
                    }
                    .clip(CircleShape)
                    .background(if (isOpen) accentColor else lineColor)
            )
        }
    }
}

/**
 * Modern, Simple, Dynamic & Eye-Friendly Slide-Over Luxury Settings Drawer
 */
@Composable
fun LuxurySettingsDrawer(
    isOpen: Boolean,
    onClose: () -> Unit,
    themeConfig: GlassThemeConfig,
    deviceProfile: DeviceHardwareProfile = DeviceHardwareProfile(),
    onConfigChange: (GlassThemeConfig) -> Unit,
    onOpenLiquidGlassLab: () -> Unit = {},
    onResetLiquidGlassDefaults: () -> Unit = {},
    updateUiState: InAppUpdateUiState = InAppUpdateUiState(),
    onCheckUpdates: () -> Unit = {},
    onOpenUpdateDialog: () -> Unit = {},
    onTriggerUpdate: () -> Unit = {},
    onCancelDownload: () -> Unit = {}
) {
    if (isOpen) {
        BackHandler { onClose() }
    }

    val context = LocalContext.current
    val resolvedTheme = LocalAmpereTheme.current
    val isDark = themeConfig.isDarkMode
    val isArabic = themeConfig.appLanguage.isArabic
    val isRtl = themeConfig.appLanguage.isRtl
    val accentColor = resolvedTheme.accent

    val surfaceCardColor = resolvedTheme.surface.copy(alpha = if (isDark) 0.52f else 0.58f)
    val softTileColor = resolvedTheme.surfaceInset.copy(alpha = if (isDark) 0.65f else 0.72f)
    val subtleBorder = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.45f)
    val textColor = LiquidGlassDefaults.glassContentColor(isDark)
    val subTextColor = resolvedTheme.textSecondary

    var expandAppearance by remember { mutableStateOf(false) }
    var expandLiquidGlass by remember { mutableStateOf(true) }
    var expandGraphics by remember { mutableStateOf(false) }
    var expandNotifications by remember { mutableStateOf(false) }
    var expandAutoUpdate by remember { mutableStateOf(false) }
    var expandCalibration by remember { mutableStateOf(false) }

    AnimatedVisibility(
        visible = isOpen,
        enter = fadeIn(tween(220)) + slideInHorizontally(
            initialOffsetX = { if (isRtl) -it else it },
            animationSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
        ),
        exit = fadeOut(tween(180)) + slideOutHorizontally(
            targetOffsetX = { if (isRtl) -it else it },
            animationSpec = spring(stiffness = Spring.StiffnessMedium)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x66060B14))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onClose() },
            contentAlignment = Alignment.CenterEnd
        ) {
            val drawerDensity = LocalDensity.current
            val closeSwipeTriggerPx = with(drawerDensity) { 38.dp.toPx() }

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.86f)
                    .widthIn(max = 420.dp)
                    .pointerInput(isOpen, isRtl) {
                        val touchSlop = viewConfiguration.touchSlop
                        coroutineScope {
                            while (isActive) {
                                awaitPointerEventScope {
                                    val down = awaitFirstDown(
                                        requireUnconsumed = false,
                                        pass = PointerEventPass.Main
                                    )
                                    val startX = down.position.x
                                    val startY = down.position.y
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Main)
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed || change.isConsumed) break

                                        val totalDx = change.position.x - startX
                                        val totalDy = change.position.y - startY
                                        if (abs(totalDy) > touchSlop && abs(totalDy) >= abs(totalDx)) break

                                        // Swipe toward edge edge-end to dismiss Settings Drawer cleanly in RTL or LTR
                                        val closeSwiped = if (isRtl) totalDx < -closeSwipeTriggerPx else totalDx > closeSwipeTriggerPx
                                        if (closeSwiped && abs(totalDx) > abs(totalDy) * 1.35f) {
                                            change.consume()
                                            CyberHapticsEngine.triggerTactileTick(context)
                                            onClose()
                                            break
                                        }
                                    }
                                }
                            }
                        }
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* consume touches inside drawer */ }
                    .clip(RoundedCornerShape(topStart = 30.dp, bottomStart = 30.dp))
                    .liquidGlass(
                        isDark = isDark,
                        cornerRadius = 30.dp,
                        lens = Lens.Default,
                        highlight = Highlight.Default,
                        shadow = GlassShadow.Default,
                        surfaceOpacity = if (isDark) 0.78f else 0.76f
                    )
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .navigationBarsPadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Minimal Luxury Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            AmpereBrandEmblem(
                                size = 30.dp,
                                contentDescription = if (isArabic) "شعار Volt Core" else "Volt Core Logo"
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) "الإعدادات" else "Settings",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp,
                                    color = textColor
                                )
                                Text(
                                    text = if (isArabic) {
                                        "تخصيص شامل لتجربة Volt Core"
                                    } else {
                                        "Precision control for Volt Core"
                                    },
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 10.5.sp,
                                    color = subTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Quick Language Switch Pill (AR / EN)
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(surfaceCardColor)
                                    .border(1.dp, subtleBorder, CircleShape)
                                    .clickable {
                                        CyberHapticsEngine.triggerTactileTick(context)
                                        val nextLang = if (isArabic) AppLanguage.ENGLISH else AppLanguage.ARABIC
                                        onConfigChange(themeConfig.copy(appLanguage = nextLang))
                                    }
                                    .testTag("drawer_quick_language_toggle"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isArabic) "EN" else "ع",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = accentColor
                                )
                            }

                            // Quick Eye-Comfort Theme Switch Pill
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(surfaceCardColor)
                                    .border(1.dp, subtleBorder, CircleShape)
                                    .clickable {
                                        CyberHapticsEngine.triggerTactileTick(context)
                                        onConfigChange(themeConfig.copy(isDarkMode = !isDark))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = if (isArabic) "تبديل المظهر" else "Toggle Theme",
                                    tint = accentColor,
                                    modifier = Modifier.size(19.dp)
                                )
                            }

                            // Accessible Close Button
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(surfaceCardColor)
                                    .border(1.dp, subtleBorder, CircleShape)
                                    .clickable {
                                        CyberHapticsEngine.triggerTactileTick(context)
                                        onClose()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isArabic) "إغلاق الإعدادات" else "Close Settings",
                                    tint = subTextColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // 2. Prominent Liquid Glass Lab Entry Button (مختبر الزجاج السائل)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 66.dp)
                            .liquidGlass(
                                isDark = isDark,
                                cornerRadius = 20.dp,
                                lens = Lens.Default,
                                highlight = Highlight.Default,
                                shadow = GlassShadow.Pill.copy(color = GlassShadow.Pill.color.copy(alpha = 0.16f))
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                CyberHapticsEngine.triggerTactileTick(context)
                                onClose()
                                onOpenLiquidGlassLab()
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("drawer_liquid_glass_lab_banner")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(accentColor.copy(alpha = if (isDark) 0.24f else 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Science,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isArabic) "مختبر الزجاج السائل" else "Liquid Glass Lab",
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = textColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isArabic) {
                                            "تجربة العدسة والانكسار والطيف RGB وضبط الضبابية حياً"
                                        } else {
                                            "Interactive refraction puck, 7 RGB CA & live controls"
                                        },
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 10.5.sp,
                                        color = subTextColor,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // 3. Liquid Glass Engine Controls (all 5 settings)
                    SettingsAccordionCard(
                        title = if (isArabic) "إعدادات الزجاج السائل" else "Liquid Glass Engine",
                        summary = when {
                            !themeConfig.liquidGlass -> if (isArabic) "متوقف" else "Off"
                            themeConfig.glassPerformance -> if (isArabic) "أداء 16dp × 0.25" else "Frost 16dp × 0.25"
                            else -> if (isArabic) "قياسي 8dp × 0.33 • 7 RGB" else "Active 8dp × 0.33 • 7 RGB"
                        },
                        icon = Icons.Default.AutoAwesome,
                        expanded = expandLiquidGlass,
                        onToggle = {
                            CyberHapticsEngine.triggerTactileTick(context)
                            expandLiquidGlass = !expandLiquidGlass
                        },
                        accentColor = accentColor,
                        surfaceColor = surfaceCardColor,
                        borderColor = subtleBorder,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "settings_liquid_glass_section"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            DrawerToggleRow(
                                title = if (isArabic) "الزجاج السائل" else "Liquid Glass",
                                subtitle = if (isArabic) "التفعيل الرئيسي لتأثير الزجاج والانكسار" else "Master toggle for Liquid Glass optics",
                                checked = themeConfig.liquidGlass,
                                onCheckedChange = {
                                    CyberHapticsEngine.triggerTactileTick(context)
                                    onConfigChange(themeConfig.copy(liquidGlass = it))
                                },
                                accentColor = accentColor,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                testTag = "drawer_switch_liquid_glass"
                            )
                            DrawerToggleRow(
                                title = if (isArabic) "وضع الأداء (ضبابية مضاعفة)" else "Glass Performance",
                                subtitle = if (isArabic) "تضبيب صقيعي 16dp × 0.25 مع تعطيل العدسة" else "Double frost 16dp × 0.25, lens disabled",
                                checked = themeConfig.glassPerformance,
                                onCheckedChange = {
                                    CyberHapticsEngine.triggerTactileTick(context)
                                    onConfigChange(themeConfig.copy(glassPerformance = it))
                                },
                                accentColor = accentColor,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                testTag = "drawer_switch_glass_performance"
                            )
                            DrawerToggleRow(
                                title = if (isArabic) "الضبابية المتدرجة" else "Progressive Blur",
                                subtitle = if (isArabic) "TopFadeBlur للشريط العلوي (24dp • 8 نقاط)" else "TopFadeBlur header fade (24dp • 8 stops)",
                                checked = themeConfig.progressiveBlur,
                                onCheckedChange = {
                                    CyberHapticsEngine.triggerTactileTick(context)
                                    onConfigChange(themeConfig.copy(progressiveBlur = it))
                                },
                                accentColor = accentColor,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                testTag = "drawer_switch_progressive_blur"
                            )
                            DrawerToggleRow(
                                title = if (isArabic) "تقليل الضبابية الديناميكية" else "Reduce Dynamic Blur",
                                subtitle = if (isArabic) "الاعتماد على لون سطح صلب" else "Use solid surface tint without blur",
                                checked = themeConfig.reduceDynamicBlur,
                                onCheckedChange = {
                                    CyberHapticsEngine.triggerTactileTick(context)
                                    onConfigChange(themeConfig.copy(reduceDynamicBlur = it))
                                },
                                accentColor = accentColor,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                testTag = "drawer_switch_reduce_blur"
                            )
                            DrawerToggleRow(
                                title = if (isArabic) "تقليل الحركة" else "Reduce Animation",
                                subtitle = if (isArabic) "تعطيل فيزياء النابض والتحول الفوري" else "Disable spring physics for instant transitions",
                                checked = themeConfig.reduceAnimation,
                                onCheckedChange = {
                                    CyberHapticsEngine.triggerTactileTick(context)
                                    onConfigChange(themeConfig.copy(reduceAnimation = it))
                                },
                                accentColor = accentColor,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                testTag = "drawer_switch_reduce_animation"
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(softTileColor)
                                    .border(1.dp, subtleBorder, RoundedCornerShape(14.dp))
                                    .clickable {
                                        CyberHapticsEngine.triggerTactileTick(context)
                                        onResetLiquidGlassDefaults()
                                    }
                                    .testTag("drawer_reset_liquid_glass_defaults"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.RestartAlt,
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isArabic) "استعادة إعدادات الزجاج القياسية" else "Reset Liquid Glass Defaults",
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = accentColor
                                    )
                                }
                            }
                        }
                    }

                    // 4. Appearance: ONLY Light/Dark Mode, Language, Temperature Unit & Pill behavior
                    SettingsAccordionCard(
                        title = if (isArabic) "المظهر واللغة" else "Appearance & Language",
                        summary = "${if (isDark) (if (isArabic) "ليلي" else "Dark") else (if (isArabic) "نهاري" else "Light")} • ${themeConfig.appLanguage.nativeName} • ${themeConfig.temperatureUnit.symbol}",
                        icon = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                        expanded = expandAppearance,
                        onToggle = {
                            CyberHapticsEngine.triggerTactileTick(context)
                            expandAppearance = !expandAppearance
                        },
                        accentColor = accentColor,
                        surfaceColor = surfaceCardColor,
                        borderColor = subtleBorder,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "settings_appearance_section"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Light / Dark Mode ONLY segmented switcher
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    false to (if (isArabic) "الوضع النهاري" else "Light Mode"),
                                    true to (if (isArabic) "الوضع الليلي" else "Dark Mode")
                                ).forEach { (targetDark, label) ->
                                    val selected = isDark == targetDark
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (selected) accentColor.copy(alpha = if (isDark) 0.24f else 0.14f)
                                                else softTileColor
                                            )
                                            .border(
                                                1.1.dp,
                                                if (selected) accentColor.copy(alpha = 0.75f) else subtleBorder,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                CyberHapticsEngine.triggerTactileTick(context)
                                                onConfigChange(themeConfig.copy(isDarkMode = targetDark))
                                            }
                                            .testTag(if (targetDark) "mode_dark_option" else "mode_light_option"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (targetDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                                                contentDescription = null,
                                                tint = if (selected) accentColor else subTextColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = label,
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (selected) accentColor else subTextColor
                                            )
                                        }
                                    }
                                }
                            }

                            // Language Selector (العربية / English)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_language_selector"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppLanguage.entries.forEach { langOption ->
                                    val selected = themeConfig.appLanguage == langOption
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (selected) accentColor.copy(alpha = if (isDark) 0.24f else 0.14f)
                                                else softTileColor
                                            )
                                            .border(
                                                1.1.dp,
                                                if (selected) accentColor.copy(alpha = 0.75f) else subtleBorder,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable {
                                                CyberHapticsEngine.triggerTactileTick(context)
                                                onConfigChange(themeConfig.copy(appLanguage = langOption))
                                            }
                                            .testTag("language_option_${langOption.code}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = accentColor,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                            }
                                            Text(
                                                text = langOption.nativeName,
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (selected) accentColor else subTextColor
                                            )
                                        }
                                    }
                                }
                            }

                            // Temperature Unit Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "وحدة الحرارة" else "Temperature Unit",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.5.sp,
                                    color = textColor
                                )
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(softTileColor)
                                        .padding(3.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(
                                        TemperatureUnit.CELSIUS to "°C",
                                        TemperatureUnit.FAHRENHEIT to "°F"
                                    ).forEach { (unit, label) ->
                                        val selected = themeConfig.temperatureUnit == unit
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (selected) accentColor.copy(alpha = 0.22f) else Color.Transparent)
                                                .clickable {
                                                    CyberHapticsEngine.triggerTactileTick(context)
                                                    onConfigChange(themeConfig.copy(temperatureUnit = unit))
                                                }
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontFamily = OutfitFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (selected) accentColor else subTextColor
                                            )
                                        }
                                    }
                                }
                            }

                            DrawerToggleRow(
                                title = if (isArabic) "كبسولة الزجاج المتحركة" else "Glass Selection Pill",
                                subtitle = if (isArabic) "إظهار الكبسولة الزجاجية في شريط التنقل" else "Show animated pill in bottom bar",
                                checked = themeConfig.showLiquidDroplet,
                                onCheckedChange = { onConfigChange(themeConfig.copy(showLiquidDroplet = it)) },
                                accentColor = accentColor,
                                textColor = textColor,
                                subTextColor = subTextColor
                            )

                            DrawerToggleRow(
                                title = if (isArabic) "التنقل بسحب الكبسولة" else "Pill Drag Navigation",
                                subtitle = if (isArabic) {
                                    if (themeConfig.dropletDragNavigationEnabled) "سحب الكبسولة يبدّل الصفحات" else "النقر فقط للتنقل"
                                } else {
                                    if (themeConfig.dropletDragNavigationEnabled) "Dragging pill switches tabs" else "Tap only to switch tabs"
                                },
                                checked = themeConfig.dropletDragNavigationEnabled,
                                onCheckedChange = { onConfigChange(themeConfig.copy(dropletDragNavigationEnabled = it)) },
                                accentColor = accentColor,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                testTag = "droplet_drag_nav_switch"
                            )
                        }
                    }

                    // 3. GRAPHICS SECTION: Simple Mode and 120Hz Refresh
                    SettingsAccordionCard(
                        title = if (isArabic) "الرسوميات والأداء" else "Graphics & Engine",
                        summary = "${themeConfig.graphicsMode.localizedTitle(isArabic)} • ${if (themeConfig.target120FpsMode) "120Hz" else (if (isArabic) "قياسي" else "Standard")}",
                        icon = Icons.Default.DisplaySettings,
                        expanded = expandGraphics,
                        onToggle = {
                            CyberHapticsEngine.triggerTactileTick(context)
                            expandGraphics = !expandGraphics
                        },
                        accentColor = TactileCyan,
                        surfaceColor = surfaceCardColor,
                        borderColor = subtleBorder,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "settings_graphics_section"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Hardware Capability Identification Card
                            val isLowEndDevice = deviceProfile.isLowEndDevice
                            val hwAccent = if (isLowEndDevice) TactileAmber else TactileGreen
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(hwAccent.copy(alpha = if (isDark) 0.14f else 0.09f))
                                    .border(1.dp, hwAccent.copy(alpha = 0.42f), RoundedCornerShape(15.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("device_hardware_tier_card"),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${deviceProfile.brand} ${deviceProfile.model}",
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = textColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(hwAccent.copy(alpha = 0.22f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = deviceProfile.performanceTier.localizedLabel(isArabic),
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            color = hwAccent
                                        )
                                    }
                                }
                                Text(
                                    text = "${deviceProfile.chipset} • ${String.format(Locale.US, "%.1f", deviceProfile.totalRamGb)} GB RAM • ${deviceProfile.cpuCores} ${if (isArabic) "أنوية" else "Cores"}",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = 10.sp,
                                    color = subTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isLowEndDevice) {
                                    Text(
                                        text = if (isArabic) {
                                            "مواصفات الهاتف محدودة: تم فرض الوضع البسيط وتعطيل الوضع العادي."
                                        } else {
                                            "Entry hardware detected: Simple Mode is enforced; Normal mode is disabled."
                                        },
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 10.sp,
                                        color = hwAccent,
                                        lineHeight = 14.sp
                                    )
                                }
                            }

                            // 3a. Simple Mode Toggle Card
                            val isSimpleSelected = themeConfig.graphicsMode == GraphicsMode.SIMPLE
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 58.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSimpleSelected) accentColor.copy(alpha = if (isDark) 0.18f else 0.12f)
                                        else softTileColor.copy(alpha = 0.65f)
                                    )
                                    .border(
                                        1.1.dp,
                                        if (isSimpleSelected) accentColor.copy(alpha = 0.65f) else subtleBorder,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        CyberHapticsEngine.triggerTactileTick(context)
                                        val nextMode = if (isSimpleSelected) GraphicsMode.STANDARD else GraphicsMode.SIMPLE
                                        onConfigChange(
                                            themeConfig.copy(
                                                graphicsMode = nextMode,
                                                samplingIntervalMs = 1000L
                                            )
                                        )
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("simple_mode_card"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isArabic) "الوضع البسيط" else "Simple Mode",
                                            fontFamily = OutfitFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = textColor
                                        )
                                        if (isLowEndDevice) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(TactileAmber.copy(alpha = 0.22f))
                                                    .padding(horizontal = 5.dp, vertical = 1.5.dp)
                                            ) {
                                                Text(
                                                    text = if (isArabic) "إجباري لهذا الجهاز" else "REQUIRED",
                                                    fontFamily = OutfitFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 9.sp,
                                                    color = TactileAmber
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (isArabic) {
                                            "مظهر عادي وهادئ يميل إلى البساطة بدون ألوان زاهية أو حركات لامعة"
                                        } else {
                                            "Clean minimalist surface with muted tones and zero distracting animations"
                                        },
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 10.sp,
                                        color = subTextColor,
                                        lineHeight = 14.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = isSimpleSelected,
                                    onCheckedChange = { checked ->
                                        CyberHapticsEngine.triggerTactileTick(context)
                                        onConfigChange(
                                            themeConfig.copy(
                                                graphicsMode = if (checked) GraphicsMode.SIMPLE else GraphicsMode.STANDARD,
                                                samplingIntervalMs = 1000L
                                            )
                                        )
                                    },
                                    modifier = Modifier.testTag("simple_mode_switch"),
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = accentColor,
                                        uncheckedThumbColor = subTextColor,
                                        uncheckedTrackColor = Color(0x3394A3B8)
                                    )
                                )
                            }

                            // 3b. 120Hz Smoothness (PRO Mode removed permanently)
                            DrawerToggleRow(
                                title = if (isArabic) "سلاسة 120Hz" else "120Hz Smoothness",
                                subtitle = if (isArabic) {
                                    if (themeConfig.target120FpsMode) "مفعّل: سلاسة حركة فائقة 120 إطار" else "قياسي: استجابة موفرة للطاقة"
                                } else {
                                    if (themeConfig.target120FpsMode) "Enabled: Ultra-fluid 120 FPS motion" else "Standard: Power-saving frame rate"
                                },
                                checked = themeConfig.target120FpsMode,
                                onCheckedChange = {
                                    CyberHapticsEngine.triggerTactileTick(context)
                                    onConfigChange(themeConfig.copy(target120FpsMode = it))
                                },
                                accentColor = TactileCyan,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                testTag = "fps_120_toggle_row"
                            )

                            DrawerToggleRow(
                                title = if (isArabic) "مؤشر معدل الإطارات (FPS)" else "Live FPS Badge",
                                subtitle = if (isArabic) {
                                    "عرض شارة معدل الإطارات الحي في الوضع العادي"
                                } else {
                                    "Show live frame-rate badge in Normal mode"
                                },
                                checked = themeConfig.showFpsOverlay,
                                onCheckedChange = {
                                    CyberHapticsEngine.triggerTactileTick(context)
                                    onConfigChange(themeConfig.copy(showFpsOverlay = it))
                                },
                                accentColor = accentColor,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                testTag = "fps_overlay_toggle_row"
                            )
                        }
                    }

                    // 4. NOTIFICATIONS SECTION: Sounds, Vibration & Battery Protection Alerts
                    val activeNotifCount = listOf(
                        themeConfig.soundEffectsEnabled,
                        themeConfig.hapticFeedbackEnabled,
                        themeConfig.backgroundServiceEnabled,
                        themeConfig.alertOn80Percent,
                        themeConfig.alertOnHighTemp
                    ).count { it }

                    SettingsAccordionCard(
                        title = if (isArabic) "التنبيهات" else "Notifications",
                        summary = if (isArabic) "$activeNotifCount من 5 مفعّلة" else "$activeNotifCount of 5 active",
                        icon = Icons.Default.Notifications,
                        expanded = expandNotifications,
                        onToggle = {
                            CyberHapticsEngine.triggerTactileTick(context)
                            expandNotifications = !expandNotifications
                        },
                        accentColor = TactileGreen,
                        surfaceColor = surfaceCardColor,
                        borderColor = subtleBorder,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "settings_notifications_section"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DrawerToggleRow(
                                title = if (isArabic) "الاهتزاز" else "Haptic Vibration",
                                subtitle = if (isArabic) {
                                    if (themeConfig.hapticFeedbackEnabled) "استجابة لمسية تفاعلية مفعّلة" else "الاهتزاز معطّل"
                                } else {
                                    if (themeConfig.hapticFeedbackEnabled) "Tactile haptic feedback enabled" else "Vibration muted"
                                },
                                checked = themeConfig.hapticFeedbackEnabled,
                                onCheckedChange = {
                                    onConfigChange(themeConfig.copy(hapticFeedbackEnabled = it))
                                    if (it) CyberHapticsEngine.triggerTactileTick(context)
                                },
                                accentColor = TactileGreen,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                testTag = "notifications_vibration_switch"
                            )
                            DrawerToggleRow(
                                title = if (isArabic) "الأصوات" else "Sound Effects",
                                subtitle = if (isArabic) {
                                    if (themeConfig.soundEffectsEnabled) "مؤثرات صوتية تفاعلية مفعّلة" else "الوضع الصامت مفعّل"
                                } else {
                                    if (themeConfig.soundEffectsEnabled) "Interactive acoustic feedback enabled" else "Silent mode enabled"
                                },
                                checked = themeConfig.soundEffectsEnabled,
                                onCheckedChange = {
                                    CyberHapticsEngine.triggerTactileTick(context)
                                    onConfigChange(themeConfig.copy(soundEffectsEnabled = it))
                                },
                                accentColor = TactileViolet,
                                textColor = textColor,
                                subTextColor = subTextColor,
                                testTag = "notifications_sound_switch"
                            )
                            DrawerToggleRow(
                                title = if (isArabic) "خدمة القياس في الخلفية 24/7" else "24/7 Background Telemetry",
                                subtitle = if (isArabic) "رصد استقرار الشحن والبطارية باستمرار" else "Continuous charge stability & battery tracking",
                                checked = themeConfig.backgroundServiceEnabled,
                                onCheckedChange = { onConfigChange(themeConfig.copy(backgroundServiceEnabled = it)) },
                                accentColor = accentColor,
                                textColor = textColor,
                                subTextColor = subTextColor
                            )
                            DrawerToggleRow(
                                title = if (isArabic) "تنبيه حماية البطارية 80%" else "80% Cell Protection Alert",
                                subtitle = if (isArabic) "إشعار لطيف لإطالة عمر خلايا الليثيوم" else "Gentle chime to extend lithium cell longevity",
                                checked = themeConfig.alertOn80Percent,
                                onCheckedChange = { onConfigChange(themeConfig.copy(alertOn80Percent = it)) },
                                accentColor = accentColor,
                                textColor = textColor,
                                subTextColor = subTextColor
                            )
                            val thresholdLabel = themeConfig.temperatureUnit.format(themeConfig.highTempThresholdC, decimals = 0)
                            DrawerToggleRow(
                                title = if (isArabic) "تحذير الحرارة المرتفعة (>$thresholdLabel)" else "Thermal Stress Warning (>$thresholdLabel)",
                                subtitle = if (isArabic) "تنبيه فوري عند ارتفاع حرارة المستشعر" else "Immediate alert when cell exceeds JEITA ceiling",
                                checked = themeConfig.alertOnHighTemp,
                                onCheckedChange = { onConfigChange(themeConfig.copy(alertOnHighTemp = it)) },
                                accentColor = accentColor,
                                textColor = textColor,
                                subTextColor = subTextColor
                            )
                        }
                    }

                    // (Premium redeem banner removed)

                    // 6. Expandable Accordion: Auto-Update (collapsed by default)
                    SettingsAccordionCard(
                        title = if (isArabic) "التحديث التلقائي" else "Auto-Update",
                        summary = "v${updateUiState.currentVersionName} • ${if (themeConfig.autoUpdateEnabled) (if (isArabic) "تلقائي" else "Auto") else (if (isArabic) "يدوي" else "Manual")}",
                        icon = Icons.Default.SystemUpdate,
                        expanded = expandAutoUpdate,
                        onToggle = {
                            CyberHapticsEngine.triggerTactileTick(context)
                            expandAutoUpdate = !expandAutoUpdate
                        },
                        accentColor = accentColor,
                        surfaceColor = surfaceCardColor,
                        borderColor = subtleBorder,
                        textColor = textColor,
                        subTextColor = subTextColor,
                        testTag = "settings_auto_update_section"
                    ) {
                        LuxuriousAutoUpdateStatusCard(
                            updateUiState = updateUiState,
                            autoUpdateEnabled = themeConfig.autoUpdateEnabled,
                            isArabic = isArabic,
                            onToggleAutoUpdate = { enabled ->
                                CyberHapticsEngine.triggerTactileTick(context)
                                onConfigChange(themeConfig.copy(autoUpdateEnabled = enabled))
                            },
                            accentColor = accentColor,
                            isDark = isDark,
                            textColor = textColor,
                            onCheckUpdates = onCheckUpdates,
                            onTriggerUpdate = onTriggerUpdate,
                            onCancelDownload = onCancelDownload,
                            onOpenUpdateDialog = {
                                onClose()
                                onOpenUpdateDialog()
                            }
                        )
                    }

                    // 7. Expandable Accordion: Sensor Calibration
                    SettingsAccordionCard(
                        title = if (isArabic) "معايرة مقياس التيار" else "Current Calibration",
                        summary = "${String.format(Locale.US, "%.2fx", themeConfig.currentMultiplier)} • ${themeConfig.currentZeroOffsetMa.toInt()} mA",
                        icon = Icons.Default.Tune,
                        expanded = expandCalibration,
                        onToggle = {
                            CyberHapticsEngine.triggerTactileTick(context)
                            expandCalibration = !expandCalibration
                        },
                        accentColor = TactileCyan,
                        surfaceColor = surfaceCardColor,
                        borderColor = subtleBorder,
                        textColor = textColor,
                        subTextColor = subTextColor
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "معامل الضبط (Gain)" else "Gain Multiplier",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = textColor
                                )
                                Text(
                                    text = String.format(Locale.US, "%.2fx", themeConfig.currentMultiplier),
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = accentColor
                                )
                            }
                            Slider(
                                value = themeConfig.currentMultiplier,
                                onValueChange = {
                                    onConfigChange(themeConfig.copy(currentMultiplier = ((it * 100).toInt() / 100f)))
                                },
                                valueRange = 0.70f..1.40f,
                                steps = 14,
                                colors = SliderDefaults.colors(
                                    thumbColor = accentColor,
                                    activeTrackColor = accentColor,
                                    inactiveTrackColor = softTileColor
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isArabic) "معايرة الصفر (Offset)" else "Zero Offset",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = textColor
                                )
                                Text(
                                    text = "${if (themeConfig.currentZeroOffsetMa >= 0) "+" else ""}${themeConfig.currentZeroOffsetMa.toInt()} mA",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = accentColor
                                )
                            }
                            Slider(
                                value = themeConfig.currentZeroOffsetMa,
                                onValueChange = {
                                    onConfigChange(themeConfig.copy(currentZeroOffsetMa = it.toInt().toFloat()))
                                },
                                valueRange = -150f..150f,
                                steps = 15,
                                colors = SliderDefaults.colors(
                                    thumbColor = accentColor,
                                    activeTrackColor = accentColor,
                                    inactiveTrackColor = softTileColor
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(accentColor.copy(alpha = if (isDark) 0.18f else 0.10f))
                                        .border(1.dp, accentColor.copy(alpha = 0.40f), RoundedCornerShape(12.dp))
                                        .clickable {
                                            CyberHapticsEngine.triggerTactileTick(context)
                                            onConfigChange(
                                                themeConfig.copy(
                                                    currentMultiplier = 1.0f,
                                                    currentZeroOffsetMa = 0.0f
                                                )
                                            )
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isArabic) "إعادة ضبط المصنع" else "Factory Reset",
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = accentColor
                                    )
                                }
                            }
                        }
                    }

                    // 8. Developer Info, App Version & Pulse Ecosystem Showcase
                    SettingsDeveloperFooterCard(
                        isDark = isDark,
                        isArabic = isArabic,
                        accentColor = accentColor,
                        surfaceColor = surfaceCardColor,
                        softColor = softTileColor,
                        borderColor = subtleBorder,
                        textColor = textColor,
                        subTextColor = subTextColor
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}

private const val PULSE_TELEGRAM_URL = "https://t.me/pulseprojectdz"

@Composable
private fun SettingsDeveloperFooterCard(
    isDark: Boolean,
    isArabic: Boolean,
    accentColor: Color,
    surfaceColor: Color,
    softColor: Color,
    borderColor: Color,
    textColor: Color,
    subTextColor: Color
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_developer_footer")
            .clip(RoundedCornerShape(20.dp))
            .background(surfaceColor)
            .border(1.1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Developer Signature Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accentColor.copy(alpha = if (isDark) 0.20f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isArabic) "معلومات المطور" else "Developer Info",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp,
                        color = subTextColor
                    )
                    Text(
                        text = "Developed by Charfeddine Ka",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Version, Release Number & Last Update Metadata Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DeveloperMetaChip(
                label = if (isArabic) "رقم النسخة" else "Version",
                value = "v${BuildConfig.VERSION_NAME}",
                accentColor = accentColor,
                softColor = softColor,
                textColor = textColor,
                subTextColor = subTextColor,
                modifier = Modifier.weight(1f)
            )
            DeveloperMetaChip(
                label = if (isArabic) "رقم الإصدار" else "Build",
                value = "#${BuildConfig.VERSION_CODE}",
                accentColor = accentColor,
                softColor = softColor,
                textColor = textColor,
                subTextColor = subTextColor,
                modifier = Modifier.weight(0.85f)
            )
            DeveloperMetaChip(
                label = if (isArabic) "آخر تحديث" else "Last Update",
                value = BuildConfig.LAST_UPDATE_DATE,
                accentColor = accentColor,
                softColor = softColor,
                textColor = textColor,
                subTextColor = subTextColor,
                modifier = Modifier.weight(1.25f)
            )
        }

        // More Apps & Telegram Showcase Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(15.dp))
                .background(softColor.copy(alpha = if (isDark) 0.72f else 0.65f))
                .border(1.dp, borderColor, RoundedCornerShape(15.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isArabic) "للمزيد من التطبيقات" else "More Apps",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = accentColor
            )
            Text(
                text = "🚀 Welcome to the Pulse Apps Ecosystem | Crafting Android apps with a stunning Pulse identity. 💎",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 11.sp,
                color = textColor,
                lineHeight = 16.sp
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = if (isDark) 0.22f else 0.13f))
                    .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .clickable {
                        CyberHapticsEngine.triggerTactileTick(context)
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PULSE_TELEGRAM_URL)).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("developer_telegram_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isArabic) "قناة تيليغرام Pulse Apps" else "Telegram • Pulse Apps",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = textColor
                            )
                            Text(
                                text = PULSE_TELEGRAM_URL,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 10.sp,
                                color = accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = if (isArabic) "فتح رابط تيليغرام" else "Open Telegram link",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DeveloperMetaChip(
    label: String,
    value: String,
    accentColor: Color,
    softColor: Color,
    textColor: Color,
    subTextColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(softColor.copy(alpha = 0.72f))
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 9.5.sp,
            color = subTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = accentColor.takeIf { it != Color.Unspecified } ?: textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}


@Composable
private fun SettingsAccordionCard(
    title: String,
    summary: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    accentColor: Color,
    surfaceColor: Color,
    borderColor: Color,
    textColor: Color,
    subTextColor: Color,
    testTag: String? = null,
    content: @Composable () -> Unit
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
        label = "accordionArrow"
    )
    val activeBorder by animateColorAsState(
        targetValue = if (expanded) accentColor.copy(alpha = 0.45f) else borderColor,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "accordionBorder"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .clip(RoundedCornerShape(20.dp))
            .background(surfaceColor)
            .border(1.1.dp, activeBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(onClick = onToggle),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = summary,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 10.5.sp,
                        color = subTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = subTextColor,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer { rotationZ = arrowRotation }
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun DrawerToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color,
    textColor: Color,
    subTextColor: Color = TextSlate,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable { onCheckedChange(!checked) },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                color = textColor
            )
            Text(
                text = subtitle,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 10.sp,
                color = subTextColor,
                lineHeight = 14.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = subTextColor,
                uncheckedTrackColor = Color(0x3394A3B8)
            )
        )
    }
}

/**
 * Luxurious, breathing, smooth & dynamic In-App Auto-Update Status container.
 * Features breathing glass aura, sweeping specular sheen, live status orb,
 * version pill, spring progress indicator, and direct in-app download/install actions.
 */
@Composable
private fun LuxuriousAutoUpdateStatusCard(
    updateUiState: InAppUpdateUiState,
    autoUpdateEnabled: Boolean,
    isArabic: Boolean,
    onToggleAutoUpdate: (Boolean) -> Unit,
    accentColor: Color,
    isDark: Boolean,
    textColor: Color,
    onCheckUpdates: () -> Unit,
    onTriggerUpdate: () -> Unit,
    onCancelDownload: () -> Unit,
    onOpenUpdateDialog: () -> Unit
) {
    val context = LocalContext.current

    val targetStatusColor = when {
        updateUiState.isDownloadedReadyToInstall -> TactileGreen
        updateUiState.isDownloading -> accentColor
        updateUiState.isChecking -> TactileCyan
        updateUiState.updateAvailable -> TactileAmber
        else -> TactileGreen
    }
    val statusColor by animateColorAsState(
        targetValue = targetStatusColor,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "updateCardStatusColor"
    )

    val isSimpleMode = LocalAmpereTheme.current.isSimpleMode
    val breathPhase: Float
    val sheenSweep: Float
    if (isSimpleMode) {
        breathPhase = 0.5f
        sheenSweep = -1f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "luxuriousUpdateCardAnim")
        breathPhase = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "cardBreathPhase"
        ).value
        sheenSweep = infiniteTransition.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "cardSheenSweep"
        ).value
    }
    val animatedDownloadProgress by animateFloatAsState(
        targetValue = updateUiState.downloadProgress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "drawerDownloadProgress"
    )

    val cardBaseBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF1B2436),
                Color(0xFF141C2B)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFFECF0F6),
                Color(0xFFE0E7F0)
            )
        )
    }

    val breathingBorderBrush = Brush.linearGradient(
        colors = listOf(
            statusColor.copy(alpha = 0.28f + 0.42f * breathPhase),
            accentColor.copy(alpha = 0.16f + 0.28f * (1f - breathPhase)),
            statusColor.copy(alpha = 0.22f + 0.34f * breathPhase)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("auto_update_status_card")
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.80f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .clip(RoundedCornerShape(20.dp))
            .background(cardBaseBrush)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            statusColor.copy(alpha = (if (isDark) 0.22f else 0.12f) * (0.55f + 0.45f * breathPhase)),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.86f, size.height * 0.20f),
                        radius = size.width * (0.44f + 0.14f * breathPhase)
                    ),
                    radius = size.width * 0.6f,
                    center = Offset(size.width * 0.86f, size.height * 0.20f)
                )

                val sweepStart = Offset(size.width * sheenSweep - size.width * 0.3f, 0f)
                val sweepEnd = Offset(size.width * sheenSweep + size.width * 0.25f, size.height)
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFFF3F6FA).copy(alpha = if (isDark) 0.045f else 0.20f),
                            Color.Transparent
                        ),
                        start = sweepStart,
                        end = sweepEnd
                    ),
                    cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
                )
            }
            .border(1.35.dp, breathingBorderBrush, RoundedCornerShape(20.dp))
            .padding(15.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Header: Breathing Status Orb + Title + Version Capsule
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier.size(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .graphicsLayer {
                                    val s = 0.88f + 0.24f * breathPhase
                                    scaleX = s
                                    scaleY = s
                                    alpha = 0.55f - 0.30f * breathPhase
                                }
                                .clip(CircleShape)
                                .background(statusColor.copy(alpha = 0.35f))
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(statusColor.copy(alpha = if (isDark) 0.24f else 0.15f))
                                .border(1.dp, statusColor.copy(alpha = 0.65f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (updateUiState.isDownloadedReadyToInstall) {
                                    Icons.Default.DownloadDone
                                } else {
                                    Icons.Default.SystemUpdate
                                },
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "حالة التحديث التلقائي" else "Auto-Update Status",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isArabic) {
                                when {
                                    updateUiState.isDownloading -> "تنزيل عبر Google Play"
                                    updateUiState.isDownloadedReadyToInstall -> "الحزمة جاهزة للتثبيت الفوري"
                                    updateUiState.isChecking -> "جاري الفحص السحابي..."
                                    updateUiState.updateAvailable && updateUiState.hasPlayUpdatePayload -> "تحديث متوفر عبر Google Play"
                                    updateUiState.updateAvailable -> "إصدار جديد متاح على GitHub"
                                    else -> "قناة تحديثات موثقة وآمنة"
                                }
                            } else {
                                when {
                                    updateUiState.isDownloading -> "Google Play download"
                                    updateUiState.isDownloadedReadyToInstall -> "Package ready to install"
                                    updateUiState.isChecking -> "Checking cloud release..."
                                    updateUiState.updateAvailable && updateUiState.hasPlayUpdatePayload -> "Update ready via Google Play"
                                    updateUiState.updateAvailable -> "New GitHub release available"
                                    else -> "Verified Play & GitHub updater"
                                }
                            },
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 10.sp,
                            color = statusColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Compact Auto-Update Toggle Pill
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (autoUpdateEnabled) {
                                    accentColor.copy(alpha = if (isDark) 0.22f else 0.12f)
                                } else {
                                    if (isDark) Color(0xFF232F45) else Color(0xFFD2DBE6)
                                }
                            )
                            .border(
                                1.dp,
                                if (autoUpdateEnabled) accentColor.copy(alpha = 0.50f) else Color.Transparent,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onToggleAutoUpdate(!autoUpdateEnabled) }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (autoUpdateEnabled) (if (isArabic) "تلقائي" else "Auto") else (if (isArabic) "يدوي" else "Manual"),
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = if (autoUpdateEnabled) accentColor else TextSlate
                        )
                    }

                    // Dynamic Version Pill
                    val versionLabel = if (updateUiState.updateAvailable && !updateUiState.availableVersionName.isNullOrBlank()) {
                        "v${updateUiState.currentVersionName} → v${updateUiState.availableVersionName}"
                    } else {
                        "v${updateUiState.currentVersionName}"
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(statusColor.copy(alpha = if (isDark) 0.18f else 0.12f))
                            .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = versionLabel,
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = statusColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            AnimatedContent(
                targetState = updateUiState.lastCheckSummary,
                transitionSpec = { fadeIn(tween(220)).togetherWith(fadeOut(tween(180))) },
                label = "updateSummaryTransition"
            ) { summary ->
                Text(
                    text = summary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp,
                    color = if (isDark) Color(0xFFCBD5E1) else TextSlate,
                    lineHeight = 16.sp
                )
            }

            // Live In-App Download Progress Section inside the Drawer Card
            AnimatedVisibility(
                visible = updateUiState.isDownloading,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { animatedDownloadProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = statusColor,
                        trackColor = if (isDark) Color(0xFF1E293B) else Color(0xFFCED8E5),
                        strokeCap = StrokeCap.Round
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val pct = (animatedDownloadProgress * 100).toInt()
                        Text(
                            text = if (updateUiState.totalMb > 0f) {
                                String.format(
                                    Locale.US,
                                    "%.1f / %.1f MB",
                                    updateUiState.downloadedMb,
                                    updateUiState.totalMb
                                )
                            } else {
                                String.format(Locale.US, "%.1f MB", updateUiState.downloadedMb)
                            },
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 10.5.sp,
                            color = TextSlate
                        )
                        Text(
                            text = "$pct%",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = statusColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Row with >= 48dp accessible hit targets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val primaryLabel = if (isArabic) {
                    when {
                        updateUiState.isDownloadedReadyToInstall -> "تثبيت الآن"
                        updateUiState.isDownloading -> "إلغاء التنزيل"
                        updateUiState.isChecking -> "جاري الفحص..."
                        updateUiState.updateAvailable && updateUiState.hasPlayUpdatePayload -> "تحديث عبر المتجر"
                        updateUiState.updateAvailable -> "عرض صفحة التحديث"
                        else -> "فحص التحديثات"
                    }
                } else {
                    when {
                        updateUiState.isDownloadedReadyToInstall -> "Install Now"
                        updateUiState.isDownloading -> "Cancel Download"
                        updateUiState.isChecking -> "Checking..."
                        updateUiState.updateAvailable && updateUiState.hasPlayUpdatePayload -> "Update via Play"
                        updateUiState.updateAvailable -> "Open Release"
                        else -> "Check Updates"
                    }
                }

                val primaryBg = when {
                    updateUiState.isDownloading -> if (isDark) Color(0xFF334155) else Color(0xFFD2DBE6)
                    updateUiState.isDownloadedReadyToInstall -> TactileGreen
                    updateUiState.updateAvailable -> statusColor
                    else -> accentColor
                }

                val primaryTextColor = if (updateUiState.isDownloading) {
                    if (isDark) TextWhite else TextCharcoal
                } else {
                    Color(0xFFF2F6FA)
                }

                Box(
                    modifier = Modifier
                        .weight(1.15f)
                        .heightIn(min = 48.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(primaryBg)
                        .clickable(enabled = !updateUiState.isChecking) {
                            CyberHapticsEngine.triggerTactileTick(context)
                            when {
                                updateUiState.isDownloading -> onCancelDownload()
                                updateUiState.isDownloadedReadyToInstall || updateUiState.updateAvailable -> onTriggerUpdate()
                                else -> onCheckUpdates()
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 11.dp)
                        .testTag("check_updates_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = primaryLabel,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(0.85f)
                        .heightIn(min = 48.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(statusColor.copy(alpha = if (isDark) 0.16f else 0.10f))
                        .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable {
                            CyberHapticsEngine.triggerTactileTick(context)
                            onOpenUpdateDialog()
                        }
                        .padding(horizontal = 8.dp, vertical = 11.dp)
                        .testTag("open_update_dialog_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isArabic) "نافذة التحديث" else "Update Details",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = statusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Hardware Compatibility Alert Dialog displayed when low-end devices attempt to
 * enable Normal (Standard) Mode. Enforces Simple Mode cleanly.
 */
@Composable
fun UnsupportedModeDialog(
    alert: UnsupportedModeAlert?,
    deviceProfile: DeviceHardwareProfile,
    themeConfig: GlassThemeConfig,
    onDismiss: () -> Unit
) {
    if (alert == null) return

    BackHandler { onDismiss() }

    val context = LocalContext.current
    val resolvedTheme = LocalAmpereTheme.current
    val isDark = resolvedTheme.isDark
    val isArabic = themeConfig.appLanguage.isArabic
    val cardBg = resolvedTheme.surface.copy(alpha = if (isDark) 0.90f else 0.92f)
    val softInset = resolvedTheme.surfaceInset
    val textColor = LiquidGlassDefaults.glassContentColor(isDark)
    val subTextColor = resolvedTheme.textSecondary

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(cardBg)
                .border(1.2.dp, TactileAmber.copy(alpha = 0.65f), RoundedCornerShape(26.dp))
                .padding(22.dp)
                .testTag("unsupported_mode_dialog")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(TactileAmber.copy(alpha = if (isDark) 0.20f else 0.14f))
                        .border(1.2.dp, TactileAmber.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = TactileAmber,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = if (isArabic) "هاتفك لايدعم هذا الوضع" else "Your phone does not support this mode",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = textColor,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (isArabic) {
                        "لا يمكن تفعيل ${alert.attemptedMode.localizedTitle(true)} على هذا الجهاز. تم فرض الوضع البسيط تلقائياً لضمان أفضل أداء واستقرار للبطارية."
                    } else {
                        "${alert.attemptedMode.localizedTitle(false)} is disabled on this device. Simple Mode is enforced automatically for stability and power efficiency."
                    },
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.5.sp,
                    color = subTextColor,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(softInset)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${deviceProfile.brand} ${deviceProfile.model}",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = textColor
                    )
                    Text(
                        text = "${deviceProfile.chipset} • ${String.format(Locale.US, "%.1f", deviceProfile.totalRamGb)} GB RAM • ${deviceProfile.cpuCores} ${if (isArabic) "أنوية" else "Cores"} • ${deviceProfile.androidVersion}",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 10.5.sp,
                        color = subTextColor
                    )
                    val reasonText = deviceProfile.localizedLowEndReason(isArabic)
                    if (reasonText.isNotBlank()) {
                        Text(
                            text = reasonText,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp,
                            color = TactileAmber
                        )
                    }
                }

                Button(
                    onClick = {
                        CyberHapticsEngine.triggerTactileTick(context)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("unsupported_mode_dismiss_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TactileAmber,
                        contentColor = Color(0xFF101827)
                    )
                ) {
                    Text(
                        text = if (isArabic) "حسناً، المتابعة بالوضع البسيط" else "OK, Keep Simple Mode",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                }
            }
        }
    }
}
