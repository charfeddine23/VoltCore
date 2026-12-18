package com.example.ui.components

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.audio.CyberHapticsEngine
import com.example.data.GlassThemeConfig
import com.example.ui.liquidglass.GlassPillGeometry
import com.example.ui.liquidglass.GlassSelectionPill
import com.example.ui.liquidglass.GlassSelectionPillSpec
import com.example.ui.liquidglass.GlassShadow
import com.example.ui.liquidglass.Highlight
import com.example.ui.liquidglass.Lens
import com.example.ui.liquidglass.LiquidGlassAppSettings
import com.example.ui.liquidglass.LiquidGlassDefaults
import com.example.ui.liquidglass.LocalLiquidGlassSettings
import com.example.ui.liquidglass.TopFadeBlurSpec
import com.example.ui.liquidglass.liquidGlass
import com.example.ui.liquidglass.liquidGlassBackdropSource
import com.example.ui.liquidglass.rememberLiquidGlassBackdropState
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.TactileCyan
import com.example.ui.theme.TactileRoyalBlue
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Interactive Liquid Glass Lab (مختبر الزجاج السائل).
 * Allows real-time inspection and live toggling of every Liquid Glass specification parameter,
 * Light/Dark surface switching, a draggable optical refraction puck over a 7-color spectral test
 * canvas, and an interactive raised GlassSelectionPill spring playground.
 */
@Composable
fun LiquidGlassLabDialog(
    isOpen: Boolean,
    themeConfig: GlassThemeConfig,
    onClose: () -> Unit,
    onConfigChange: (GlassThemeConfig) -> Unit,
    onResetDefaults: () -> Unit
) {
    if (!isOpen) return

    BackHandler { onClose() }

    val context = LocalContext.current
    val density = LocalDensity.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val isDark = themeConfig.isDarkMode
    val isArabic = themeConfig.appLanguage.isArabic
    val glassSettings = LocalLiquidGlassSettings.current
    val textPrimary = LiquidGlassDefaults.glassContentColor(isDark)
    val textSecondary = if (isDark) Color(0xFFB0BAC9) else Color(0xFF475569)
    val rootBg = if (isDark) Color(0xFF0A0D12) else Color(0xFFEAEFF6)
    val accent = if (isDark) Color(0xFF448AFF) else TactileRoyalBlue

    val labBackdropState = rememberLiquidGlassBackdropState()
    var useRaisedPillLens by remember { mutableStateOf(false) }
    var selectedPlaygroundTab by remember { mutableIntStateOf(1) }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(rootBg)
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .testTag("liquid_glass_lab_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.Center)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .liquidGlass(
                                isDark = isDark,
                                cornerRadius = 14.dp,
                                lens = Lens.Default,
                                highlight = Highlight.Default,
                                shadow = GlassShadow.Pill.copy(color = GlassShadow.Pill.color.copy(alpha = 0.14f))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Science,
                            contentDescription = if (isArabic) "مختبر الزجاج السائل" else "Liquid Glass Lab",
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "مختبر الزجاج السائل" else "Liquid Glass Lab",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val apiBadge = when {
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                                if (isArabic) "Android ${Build.VERSION.RELEASE} • عدسة AGSL مفعّلة" else "API ${Build.VERSION.SDK_INT} • AGSL Lens Active"
                            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                                if (isArabic) "Android ${Build.VERSION.RELEASE} • ضبابية RenderEffect" else "API ${Build.VERSION.SDK_INT} • RenderEffect Blur"
                            else ->
                                if (isArabic) "API ${Build.VERSION.SDK_INT} • وضع التوافق" else "API ${Build.VERSION.SDK_INT} • Compatibility Fallback"
                        }
                        Text(
                            text = apiBadge,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.5.sp,
                            color = textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Reset to Spec Defaults
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .liquidGlass(
                                isDark = isDark,
                                cornerRadius = 22.dp,
                                lens = null,
                                highlight = Highlight.Default,
                                shadow = GlassShadow.None
                            )
                            .clip(CircleShape)
                            .clickable(role = Role.Button) {
                                CyberHapticsEngine.triggerTactileTick(context)
                                onResetDefaults()
                            }
                            .testTag("lab_reset_defaults_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = if (isArabic) "استعادة الإعدادات القياسية" else "Reset Spec Defaults",
                            tint = textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Close Button
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .liquidGlass(
                                isDark = isDark,
                                cornerRadius = 22.dp,
                                lens = null,
                                highlight = Highlight.Default,
                                shadow = GlassShadow.None
                            )
                            .clip(CircleShape)
                            .clickable(role = Role.Button) {
                                CyberHapticsEngine.triggerTactileTick(context)
                                onClose()
                            }
                            .testTag("lab_close_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isArabic) "إغلاق المختبر" else "Close Lab",
                            tint = textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Optical Refraction Test Stage
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "اسحب العدسة الزجاجية لاختبار الانكسار" else "Drag the glass lens to inspect refraction",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = textSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LabLensChip(
                                label = if (isArabic) "عادية" else "Default",
                                selected = !useRaisedPillLens,
                                isDark = isDark,
                                accent = accent,
                                onClick = {
                                    CyberHapticsEngine.triggerTactileTick(context)
                                    useRaisedPillLens = false
                                }
                            )
                            LabLensChip(
                                label = if (isArabic) "مرفوعة" else "Raised",
                                selected = useRaisedPillLens,
                                isDark = isDark,
                                accent = accent,
                                onClick = {
                                    CyberHapticsEngine.triggerTactileTick(context)
                                    useRaisedPillLens = true
                                }
                            )
                        }
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .border(
                                width = 0.8.dp,
                                color = if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(26.dp)
                            )
                    ) {
                        val stageWidthPx = constraints.maxWidth.toFloat()
                        val stageHeightPx = constraints.maxHeight.toFloat()
                        val puckW = 156.dp
                        val puckH = 88.dp
                        val puckWPx = with(density) { puckW.toPx() }
                        val puckHPx = with(density) { puckH.toPx() }

                        var puckX by remember { mutableFloatStateOf((stageWidthPx - puckWPx) * 0.5f) }
                        var puckY by remember { mutableFloatStateOf((stageHeightPx - puckHPx) * 0.5f) }

                        // Recorded optical test target behind the draggable glass puck
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .liquidGlassBackdropSource(labBackdropState)
                        ) {
                            OpticalSpectrumCanvas(isDark = isDark, isArabic = isArabic)
                        }

                        // Draggable real-time Liquid Glass Puck
                        val activeLens = if (useRaisedPillLens) Lens.RaisedPill else Lens.Default
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = puckX.coerceIn(0f, (stageWidthPx - puckWPx).coerceAtLeast(0f)).roundToInt(),
                                        y = puckY.coerceIn(0f, (stageHeightPx - puckHPx).coerceAtLeast(0f)).roundToInt()
                                    )
                                }
                                .size(width = puckW, height = puckH)
                                .pointerInput(stageWidthPx, stageHeightPx, puckWPx, puckHPx) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        puckX = (puckX + dragAmount.x).coerceIn(0f, (stageWidthPx - puckWPx).coerceAtLeast(0f))
                                        puckY = (puckY + dragAmount.y).coerceIn(0f, (stageHeightPx - puckHPx).coerceAtLeast(0f))
                                    }
                                }
                                .liquidGlass(
                                    isDark = isDark,
                                    cornerRadius = if (useRaisedPillLens) 44.dp else 24.dp,
                                    backdropState = labBackdropState,
                                    lens = activeLens,
                                    highlight = Highlight.Default,
                                    shadow = if (useRaisedPillLens) GlassShadow.Pill else GlassShadow.Default,
                                    settingsOverride = glassSettings
                                )
                                .testTag("lab_draggable_glass_puck"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (useRaisedPillLens) "12×14 dp" else "24×0.33",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = textPrimary
                                )
                                Text(
                                    text = when {
                                        !themeConfig.liquidGlass -> if (isArabic) "لون صلب" else "Solid Mode"
                                        themeConfig.glassPerformance -> if (isArabic) "ضبابية 16dp × 0.25" else "Frost 16dp × 0.25"
                                        else -> if (isArabic) "انكسار + 7 أطياف RGB" else "Lens + 7 RGB CA"
                                    },
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                    color = textPrimary.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                // Live GlassSelectionPill Spring Playground
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isArabic) "تجربة الكبسولة وفيزياء النابض" else "Glass Selection Pill & Spring Physics",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = textPrimary
                    )

                    val playgroundLabels = if (isArabic) {
                        listOf("الضبابية", "العدسة", "النابض")
                    } else {
                        listOf("Blur", "Lens", "Spring")
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .liquidGlass(
                                isDark = isDark,
                                cornerRadius = 30.dp,
                                lens = Lens.Default,
                                highlight = Highlight.Default,
                                shadow = GlassShadow.Default
                            )
                            .padding(4.dp)
                    ) {
                        val slotCount = playgroundLabels.size
                        val innerWidthPx = constraints.maxWidth.toFloat()
                        val slotWidthPx = innerWidthPx / slotCount
                        val slotWidthDp = with(density) { slotWidthPx.toDp() }
                        val visualSlot = if (isRtl) (slotCount - 1 - selectedPlaygroundTab) else selectedPlaygroundTab
                        val targetOffsetPx = visualSlot * slotWidthPx

                        val animatedOffsetPx by animateFloatAsState(
                            targetValue = targetOffsetPx,
                            animationSpec = if (glassSettings.reduceAnimation) {
                                androidx.compose.animation.core.snap()
                            } else {
                                GlassSelectionPillSpec.travelSpring()
                            },
                            label = "labPillOffset"
                        )
                        val travelDelta = kotlin.math.abs(targetOffsetPx - animatedOffsetPx)
                        val liftProgress = if (glassSettings.reduceAnimation) 0f else (travelDelta / (slotWidthPx * 0.65f)).coerceIn(0f, 1f)
                        val deform = if (glassSettings.reduceAnimation) 0f else (liftProgress * GlassSelectionPillSpec.MAX_DEFORMATION)

                        GlassSelectionPill(
                            geometry = GlassPillGeometry(
                                offsetXPx = animatedOffsetPx,
                                widthDp = slotWidthDp,
                                heightDp = 52.dp,
                                scaleX = 1f + deform,
                                scaleY = 1f - deform * 0.5f,
                                elevationProgress = liftProgress
                            ),
                            isDark = isDark,
                            backdropState = labBackdropState
                        )

                        Row(modifier = Modifier.fillMaxSize()) {
                            playgroundLabels.forEachIndexed { idx, label ->
                                val selected = idx == selectedPlaygroundTab
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .clickable(role = Role.Tab) {
                                            CyberHapticsEngine.triggerTactileTick(context)
                                            selectedPlaygroundTab = idx
                                        }
                                        .testTag("lab_pill_tab_$idx"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp,
                                        color = if (selected) textPrimary else textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Light / Dark Mode Switch (ONLY Light & Dark exist)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            isDark = isDark,
                            cornerRadius = 20.dp,
                            lens = null,
                            highlight = Highlight.Default,
                            shadow = GlassShadow.None
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) {
                                if (isDark) "الوضع الليلي (#121212 @ 40%)" else "الوضع النهاري (#FAFAFA @ 40%)"
                            } else {
                                if (isDark) "Dark Surface (#121212 @ 40%)" else "Light Surface (#FAFAFA @ 40%)"
                            },
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = textPrimary
                        )
                        Text(
                            text = if (isArabic) {
                                "المؤشر: ${if (isDark) "#FFFFFF @ 14%" else "#FFFFFF @ 50%"} • النص: ${if (isDark) "#FFFFFF" else "#000000"}"
                            } else {
                                "Indicator: ${if (isDark) "#FFFFFF @ 14%" else "#FFFFFF @ 50%"} • Ink: ${if (isDark) "#FFFFFF" else "#000000"}"
                            },
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            color = textSecondary
                        )
                    }
                    Switch(
                        checked = isDark,
                        onCheckedChange = {
                            CyberHapticsEngine.triggerTactileTick(context)
                            onConfigChange(themeConfig.copy(isDarkMode = it))
                        },
                        modifier = Modifier.testTag("lab_dark_mode_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = accent
                        )
                    )
                }

                // All 5 Liquid Glass AppSettings Toggles
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            isDark = isDark,
                            cornerRadius = 22.dp,
                            lens = null,
                            highlight = Highlight.Default,
                            shadow = GlassShadow.Default
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isArabic) "إعدادات الزجاج السائل الحية" else "Live Liquid Glass Settings",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = textPrimary
                    )

                    LabSettingSwitchRow(
                        icon = Icons.Default.AutoAwesome,
                        title = if (isArabic) "الزجاج السائل (liquidGlass)" else "Liquid Glass (liquidGlass)",
                        subtitle = if (isArabic) "التفعيل الرئيسي لتأثيرات الزجاج والضبابية والانكسار" else "Master toggle for blur, vibrancy, and refraction",
                        checked = themeConfig.liquidGlass,
                        isDark = isDark,
                        accent = accent,
                        testTag = "lab_switch_liquid_glass",
                        onCheckedChange = {
                            CyberHapticsEngine.triggerTactileTick(context)
                            onConfigChange(themeConfig.copy(liquidGlass = it))
                        }
                    )

                    LabSettingSwitchRow(
                        icon = Icons.Default.Speed,
                        title = if (isArabic) "وضع الأداء (glassPerformance)" else "Performance Mode (glassPerformance)",
                        subtitle = if (isArabic) "تضبيب صقيعي 16dp × 0.25 مع تعطيل العدسة" else "Double frost blur 16dp × 0.25, lens disabled",
                        checked = themeConfig.glassPerformance,
                        isDark = isDark,
                        accent = accent,
                        testTag = "lab_switch_glass_performance",
                        onCheckedChange = {
                            CyberHapticsEngine.triggerTactileTick(context)
                            onConfigChange(themeConfig.copy(glassPerformance = it))
                        }
                    )

                    LabSettingSwitchRow(
                        icon = Icons.Default.Gradient,
                        title = if (isArabic) "الضبابية المتدرجة (progressiveBlur)" else "Progressive Blur (progressiveBlur)",
                        subtitle = if (isArabic) "تدرج TopFadeBlur للشريط العلوي (24dp • 8 نقاط)" else "TopFadeBlur gradient overlay (24dp • 8 EaseInOut stops)",
                        checked = themeConfig.progressiveBlur,
                        isDark = isDark,
                        accent = accent,
                        testTag = "lab_switch_progressive_blur",
                        onCheckedChange = {
                            CyberHapticsEngine.triggerTactileTick(context)
                            onConfigChange(themeConfig.copy(progressiveBlur = it))
                        }
                    )

                    LabSettingSwitchRow(
                        icon = Icons.Default.BlurOn,
                        title = if (isArabic) "تقليل الضبابية (reduceDynamicBlur)" else "Reduce Blur (reduceDynamicBlur)",
                        subtitle = if (isArabic) "تعطيل الضبابية الديناميكية والاعتماد على سطح صلب" else "Disable dynamic blur and use solid surface",
                        checked = themeConfig.reduceDynamicBlur,
                        isDark = isDark,
                        accent = accent,
                        testTag = "lab_switch_reduce_blur",
                        onCheckedChange = {
                            CyberHapticsEngine.triggerTactileTick(context)
                            onConfigChange(themeConfig.copy(reduceDynamicBlur = it))
                        }
                    )

                    LabSettingSwitchRow(
                        icon = Icons.Default.Animation,
                        title = if (isArabic) "تقليل الحركة (reduceAnimation)" else "Reduce Motion (reduceAnimation)",
                        subtitle = if (isArabic) "تعطيل فيزياء النابض والانتقال الفوري للكبسولة" else "Disable spring physics and switch instantly",
                        checked = themeConfig.reduceAnimation,
                        isDark = isDark,
                        accent = accent,
                        testTag = "lab_switch_reduce_animation",
                        onCheckedChange = {
                            CyberHapticsEngine.triggerTactileTick(context)
                            onConfigChange(themeConfig.copy(reduceAnimation = it))
                        }
                    )
                }

                // Live Spec Constants Readout Card
                val activeBlurPx = if (themeConfig.glassPerformance) {
                    LiquidGlassDefaults.frostBlurPx(density.density)
                } else {
                    LiquidGlassDefaults.normalBlurPx(density.density)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlass(
                            isDark = isDark,
                            cornerRadius = 22.dp,
                            lens = null,
                            highlight = Highlight.Default,
                            shadow = GlassShadow.None
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isArabic) "القيم القياسية النشطة" else "Active Specification Constants",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = textPrimary
                    )
                    SpecReadoutRow(
                        label = if (isArabic) "التشبع (VIBRANCY)" else "Vibrancy / Saturation",
                        value = "1.0 → sat ${LiquidGlassDefaults.SATURATION}×",
                        isDark = isDark
                    )
                    SpecReadoutRow(
                        label = if (isArabic) "الشفافية (SURFACE_OPACITY)" else "Surface Opacity",
                        value = "${(LiquidGlassDefaults.SURFACE_OPACITY * 100).toInt()}%",
                        isDark = isDark
                    )
                    SpecReadoutRow(
                        label = if (isArabic) "الضبابية النشطة (blurPx)" else "Active Blur (blurPx)",
                        value = if (themeConfig.glassPerformance) {
                            "16dp × 0.25 = ${String.format(Locale.US, "%.1f", activeBlurPx)}px"
                        } else {
                            "8dp × 0.33 = ${String.format(Locale.US, "%.1f", activeBlurPx)}px"
                        },
                        isDark = isDark
                    )
                    SpecReadoutRow(
                        label = if (isArabic) "العدسة (LENS)" else "Lens Refraction",
                        value = "0.5 × 48dp × 0.33 = ${String.format(Locale.US, "%.2f", Lens.EFFECTIVE_HEIGHT_DP.value)}dp",
                        isDark = isDark
                    )
                    SpecReadoutRow(
                        label = if (isArabic) "التشتت اللوني (RGB)" else "Chromatic Aberration",
                        value = "7 samples • depthEffect=true",
                        isDark = isDark
                    )
                    SpecReadoutRow(
                        label = if (isArabic) "الإضاءة والظل" else "Highlight & Shadow",
                        value = "0.5dp / 45° Plus • 24dp (0,4dp)",
                        isDark = isDark
                    )
                    SpecReadoutRow(
                        label = "TopFadeBlur",
                        value = "24dp • 60% • ${TopFadeBlurSpec.FOOT_FADE_STOPS} stops • scale 0.33",
                        isDark = isDark
                    )
                    SpecReadoutRow(
                        label = if (isArabic) "النابض والتشوه" else "Spring & Squash",
                        value = "280/31.4 • ±${(GlassSelectionPillSpec.MAX_DEFORMATION * 100).toInt()}%",
                        isDark = isDark
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun OpticalSpectrumCanvas(isDark: Boolean, isArabic: Boolean) {
    val spectrumColors = listOf(
        Color(0xFFFF3B30), // Red
        Color(0xFFFF9500), // Orange
        Color(0xFFFFCC00), // Yellow
        Color(0xFF34C759), // Green
        Color(0xFF00C7BE), // Cyan
        Color(0xFF007AFF), // Blue
        Color(0xFFAF52DE)  // Violet
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xFF0F131A) else Color(0xFFF3F6FA))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Crisp diagonal 7-color spectral stripes to highlight CA and lens bending
            val stripeCount = 7
            val stripeW = size.width / stripeCount
            for (i in 0 until stripeCount) {
                drawRect(
                    color = spectrumColors[i].copy(alpha = if (isDark) 0.78f else 0.72f),
                    topLeft = Offset(i * stripeW, 0f),
                    size = Size(stripeW + 2f, size.height)
                )
            }
            // High-contrast grid lines so lens distortion is instantly visible
            val gridColor = if (isDark) Color.Black.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.55f)
            val step = 22.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5.dp.toPx())
                x += step
            }
            var y = step
            while (y < size.height) {
                drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5.dp.toPx())
                y += step
            }
            // Crisp white/black optical pill shapes behind glass
            drawRoundRect(
                color = if (isDark) Color.White.copy(alpha = 0.90f) else Color.Black.copy(alpha = 0.85f),
                topLeft = Offset(size.width * 0.10f, size.height * 0.20f),
                size = Size(size.width * 0.28f, size.height * 0.20f),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, TactileCyan, Color.Transparent)
                ),
                radius = size.minDimension * 0.28f,
                center = Offset(size.width * 0.78f, size.height * 0.70f)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "VOLT • 7 RGB",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 26.sp,
                color = if (isDark) Color.White else Color.Black
            )
            Text(
                text = if (isArabic) "انكسار حقيقي • تشبع 1.5× • 45°" else "AGSL Refraction • 1.5× Sat • 45°",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (isDark) Color.White else Color.Black
            )
        }
    }
}

@Composable
private fun LabLensChip(
    label: String,
    selected: Boolean,
    isDark: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 32.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) accent.copy(alpha = if (isDark) 0.26f else 0.16f)
                else if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
            )
            .border(
                width = 0.8.dp,
                color = if (selected) accent else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = if (selected) accent else LiquidGlassDefaults.glassContentColor(isDark).copy(alpha = 0.72f)
        )
    }
}

@Composable
private fun LabSettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    isDark: Boolean,
    accent: Color,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val textPrimary = LiquidGlassDefaults.glassContentColor(isDark)
    val textSecondary = if (isDark) Color(0xFFB0BAC9) else Color(0xFF475569)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) accent else textSecondary,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                color = textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 10.5.sp,
                color = textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent
            )
        )
    }
}

@Composable
private fun SpecReadoutRow(
    label: String,
    value: String,
    isDark: Boolean
) {
    val textPrimary = LiquidGlassDefaults.glassContentColor(isDark)
    val textSecondary = if (isDark) Color(0xFFB0BAC9) else Color(0xFF475569)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 11.5.sp,
            color = textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = textPrimary
        )
    }
}
