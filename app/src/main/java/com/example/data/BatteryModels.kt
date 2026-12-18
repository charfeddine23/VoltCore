package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.TactileAmber
import com.example.ui.theme.TactileCoralRed
import com.example.ui.theme.TactileCyan
import com.example.ui.theme.TactileGreen
import com.example.ui.theme.TactileRoyalBlue
import com.example.ui.theme.TactileViolet

enum class AppLanguage(
    val code: String,
    val isRtl: Boolean,
    val nativeName: String
) {
    ARABIC("ar", true, "العربية"),
    ENGLISH("en", false, "English");

    val isArabic: Boolean
        get() = this == ARABIC

    companion object {
        fun fromCode(code: String?): AppLanguage {
            return entries.find {
                it.code.equals(code, ignoreCase = true) || it.name.equals(code, ignoreCase = true)
            } ?: ARABIC
        }
    }
}

enum class BatteryStatus(val label: String, val labelAr: String) {
    CHARGING("Charging", "قيد الشحن"),
    DISCHARGING("Discharging", "تفريغ الطاقة"),
    FULL("Fully Charged", "مشحون بالكامل"),
    NOT_CHARGING("Idle (Not Charging)", "خامل (لا يشحن)"),
    UNKNOWN("Analyzing", "قيد التحليل");

    fun localizedLabel(isArabic: Boolean): String = if (isArabic) labelAr else label
}

enum class BatteryHealth(val label: String, val labelAr: String) {
    GOOD("Good / Optimal", "جيدة / مثالية"),
    OVERHEAT("Overheat Warning", "تحذير ارتفاع الحرارة"),
    DEAD("Exhausted", "مستهلكة"),
    OVER_VOLTAGE("Over Voltage", "تجاوز الجهد الآمن"),
    COLD("Cold Sub-zero", "برودة منخفضة"),
    UNKNOWN("Nominal", "طبيعية");

    fun localizedLabel(isArabic: Boolean): String = if (isArabic) labelAr else label
}

enum class ChargePlug(val label: String, val labelAr: String) {
    AC("Ultra AC Wall Charger", "شاحن جداري AC سريع"),
    USB("USB-C Fast Data Port", "منفذ بيانات USB"),
    WIRELESS("Wireless Qi Induction Pad", "منصة شحن لاسلكي Qi"),
    DOCK("Smart Docking Station", "قاعدة شحن ذكية"),
    NONE("Battery Power (Unplugged)", "طاقة البطارية (غير موصول)");

    fun localizedLabel(isArabic: Boolean): String = if (isArabic) labelAr else label
}

enum class TemperatureUnit(val symbol: String) {
    CELSIUS("°C"),
    FAHRENHEIT("°F");

    fun convert(tempC: Float): Float =
        if (this == FAHRENHEIT) (tempC * 9f / 5f) + 32f else tempC

    fun format(tempC: Float, decimals: Int = 1): String {
        val value = convert(tempC)
        return String.format(java.util.Locale.US, "%.${decimals}f%s", value, symbol)
    }
}

enum class MetricType(val title: String, val titleAr: String, val unit: String) {
    VOLTAGE("Voltage", "الجهد", "mV"),
    CURRENT("Current", "التيار", "mA"),
    WATTAGE("Wattage", "القدرة", "W"),
    TEMPERATURE("Temperature", "الحرارة", "°C");

    fun localizedTitle(isArabic: Boolean): String = if (isArabic) titleAr else title
}

/**
 * 4 Scientific Operating States mapped to IEEE 1625 / JEITA / BU-808 electrochemistry
 */
enum class LivingBatteryState(
    val title: String,
    val titleAr: String,
    val neonPrimary: Color,
    val neonSecondary: Color,
    val auraDescription: String,
    val auraDescriptionAr: String
) {
    OVERDRIVE_HEATING(
        title = "Thermal Stress",
        titleAr = "إجهاد حراري",
        neonPrimary = TactileCoralRed, // #FF3D00
        neonSecondary = Color(0xFFFF6E40),
        auraDescription = "Cell temperature or voltage exceeded IEEE 1625 / JEITA safe ceiling.",
        auraDescriptionAr = "تجاوزت حرارة الخلية أو جهدها السقف الآمن لمعايير IEEE 1625 / JEITA."
    ),
    COOLING(
        title = "Thermal Recovery",
        titleAr = "استعادة حرارية",
        neonPrimary = TactileCyan, // #00B0FF
        neonSecondary = Color(0xFF40C4FF),
        auraDescription = "Active heat dissipation or low-temperature protection window.",
        auraDescriptionAr = "تبديد حراري نشط أو نافذة حماية من البرودة المنخفضة."
    ),
    ENERGY_STORING(
        title = "Active Charging",
        titleAr = "شحن نشط",
        neonPrimary = TactileGreen, // #00C853
        neonSecondary = Color(0xFF69F0AE),
        auraDescription = "Controlled CC/CV lithium intercalation within JEITA safe temperature.",
        auraDescriptionAr = "شحن منضبط بنمط CC/CV ضمن النطاق الحراري الآمن JEITA."
    ),
    DEEP_SLEEP(
        title = "Quiescent Standby",
        titleAr = "سكون كهربائي",
        neonPrimary = TactileViolet, // #7C4DFF
        neonSecondary = Color(0xFFB388FF),
        auraDescription = "Low quiescent C-rate draw preserving cathode structural stability.",
        auraDescriptionAr = "سحب خامل منخفض يحافظ على استقرار بنية الكاثود الكيميائية."
    );

    fun localizedTitle(isArabic: Boolean): String = if (isArabic) titleAr else title
    fun localizedDescription(isArabic: Boolean): String = if (isArabic) auraDescriptionAr else auraDescription
}

data class TelemetryPoint(
    val timestamp: Long,
    val value: Float
)

data class BatteryTelemetry(
    val percentage: Int = 0,
    val status: BatteryStatus = BatteryStatus.UNKNOWN,
    val plugType: ChargePlug = ChargePlug.NONE,
    val health: BatteryHealth = BatteryHealth.GOOD,
    val voltageMv: Int = 0,
    val currentMa: Int = 0,
    val wattageW: Float = 0.0f,
    val temperatureC: Float = 25.0f,
    val technology: String = "Li-Ion / Li-Poly",
    val capacityMah: Int = 5000,
    val chargeCounterUah: Long = 0L,
    val cycleCount: Int = 0,
    val estimatedMinutesRemaining: Int = 0,
    val livingState: LivingBatteryState = LivingBatteryState.DEEP_SLEEP
)

enum class GraphicsMode(val key: String, val titleAr: String, val titleEn: String) {
    STANDARD("standard", "الوضع القياسي", "Standard Mode"),
    SIMPLE("simple", "الوضع البسيط", "Simple Mode");

    fun localizedTitle(isArabic: Boolean): String = if (isArabic) titleAr else titleEn

    companion object {
        fun fromKey(key: String?): GraphicsMode {
            return entries.find { it.key.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) } ?: STANDARD
        }
    }
}

data class GlassThemeConfig(
    val isDarkMode: Boolean = false, // Light Mode (#FAFAFA) or Dark Mode (#121212)
    val glowIntensity: Float = 0.75f,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val samplingIntervalMs: Long = 1000L,
    val soundEffectsEnabled: Boolean = true,
    val backgroundServiceEnabled: Boolean = true,
    val alertOn80Percent: Boolean = true,
    val alertOnHighTemp: Boolean = true,
    val highTempThresholdC: Float = 42.0f,
    val hapticFeedbackEnabled: Boolean = true,
    val target120FpsMode: Boolean = true,
    val showFpsOverlay: Boolean = true,
    val showLiquidDroplet: Boolean = true,
    val autoUpdateEnabled: Boolean = true,
    val currentMultiplier: Float = 1.0f,
    val currentZeroOffsetMa: Float = 0.0f,
    val graphicsMode: GraphicsMode = GraphicsMode.STANDARD,
    val dropletDragNavigationEnabled: Boolean = false,
    val appLanguage: AppLanguage = AppLanguage.ARABIC,
    // Liquid Glass Settings (exact specification)
    val liquidGlass: Boolean = true,
    val glassPerformance: Boolean = false,
    val progressiveBlur: Boolean = true,
    val reduceDynamicBlur: Boolean = false,
    val reduceAnimation: Boolean = false
) {
    val isSimpleMode: Boolean
        get() = graphicsMode == GraphicsMode.SIMPLE

    val accentColor: Color
        get() = TactileRoyalBlue
}

data class SessionLog(
    val id: String,
    val title: String,
    val timestampFormatted: String,
    val description: String,
    val statTag: String,
    val type: String
)

data class UserAccount(
    val ownerName: String = "Charfeddine",
    val avatarInitials: String = "CK",
    val accountTier: String = "Pulse Pioneer"
) {
    fun localizedAccountTier(isArabic: Boolean): String =
        if (isArabic && accountTier == "Pulse Pioneer") "رائد النبض" else accountTier
}

enum class CableDnaTier(
    val title: String,
    val titleAr: String,
    val grade: String,
    val gradeAr: String,
    val badgeColor: Color,
    val description: String,
    val descriptionAr: String,
    val isDangerous: Boolean
) {
    LEGENDARY_ORIGINAL(
        title = "OEM High-Conductivity",
        titleAr = "كابل أصلي عالي التوصيل",
        grade = "TIER S+",
        gradeAr = "الفئة S+",
        badgeColor = TactileGreen,
        description = "Ultra-low loop resistance (<125mΩ). Minimal I²R drop compliant with IEC 62680 & USB-IF 5A PD.",
        descriptionAr = "مقاومة حلقة فائقة الانخفاض (<125mΩ) وهبوط جهد ضئيل مطابق لمعايير IEC 62680 و USB-IF 5A PD.",
        isDangerous = false
    ),
    CERTIFIED_FAST(
        title = "Certified Fast PD/PPS",
        titleAr = "كابل شحن سريع معتمد PD/PPS",
        grade = "TIER A",
        gradeAr = "الفئة A",
        badgeColor = TactileCyan,
        description = "Nominal cable resistance (126–230mΩ). Stable power delivery under sustained charging load.",
        descriptionAr = "مقاومة كابل طبيعية (126–230mΩ) مع استقرار ممتاز لنقل الطاقة تحت الحمل المستمر.",
        isDangerous = false
    ),
    DEGRADED_STANDARD(
        title = "Degraded Standard Line",
        titleAr = "كابل قياسي متراجع الأداء",
        grade = "TIER C",
        gradeAr = "الفئة C",
        badgeColor = TactileAmber,
        description = "Elevated loop resistance (231–390mΩ). Moderate voltage sag limits maximum charging wattage.",
        descriptionAr = "مقاومة حلقة مرتفعة (231–390mΩ) تسبب هبوط جهد متوسط وتحد من قدرة الشحن القصوى.",
        isDangerous = false
    ),
    DANGEROUS_COUNTERFEIT(
        title = "High-Loss / Non-Compliant",
        titleAr = "عالي الفقد / غير مطابق",
        grade = "CRITICAL",
        gradeAr = "حرج",
        badgeColor = TactileCoralRed,
        description = "Excessive loop resistance (>390mΩ) or voltage drop >750mV. Significant conductor Joule heating.",
        descriptionAr = "مقاومة مرتفعة جداً (>390mΩ) أو هبوط جهد >750mV مع تسخين ملحوظ في الموصلات.",
        isDangerous = true
    );

    fun localizedTitle(isArabic: Boolean): String = if (isArabic) titleAr else title
    fun localizedGrade(isArabic: Boolean): String = if (isArabic) gradeAr else grade
    fun localizedDescription(isArabic: Boolean): String = if (isArabic) descriptionAr else description
}

data class CableDiagnosticResult(
    val resistanceMilliOhms: Int = 0,
    val voltageDropMv: Int = 0,
    val measuredVoltageMv: Int = 0,
    val measuredCurrentMa: Int = 0,
    val maxWattageW: Float = 0.0f,
    val qualityScore: Int = 100,
    val tier: CableDnaTier = CableDnaTier.LEGENDARY_ORIGINAL,
    val usbProtocol: String = "Standby (Unplugged)",
    val pinIntegrityPercent: Int = 100,
    val thermalDissipationMilliWatts: Int = 0,
    val estimatedAwg: String = "20 AWG (5A E-Marked)",
    val lineEfficiencyPercent: Float = 100.0f,
    val standardCompliance: String = "IEC 62680 • USB-IF Ready",
    val chargingPhase: String = "Standby",
    val cellTopology: String = "1S Single-Cell",
    val tailoredDeviceNote: String = "",
    val scanTimestamp: Long = System.currentTimeMillis()
)

enum class DeviceFormFactor(val labelAr: String, val labelEn: String) {
    PHONE("هاتف ذكي", "Smartphone"),
    FOLDABLE("هاتف قابل للطي", "Foldable"),
    TABLET("جهاز لوحي", "Tablet");

    fun localizedLabel(isArabic: Boolean): String = if (isArabic) labelAr else labelEn
}

enum class DevicePerformanceTier(val key: String, val labelAr: String, val labelEn: String) {
    LOW_END("low_end", "جهاز ضعيف / اقتصادي", "Entry / Low-End Hardware"),
    MID_RANGE("mid_range", "جهاز متوسط الأداء", "Mid-Range Hardware"),
    FLAGSHIP("flagship", "جهاز قوي / رائد", "High-Performance Hardware");

    fun localizedLabel(isArabic: Boolean): String = if (isArabic) labelAr else labelEn
}

data class DeviceHardwareProfile(
    val manufacturer: String = "Android",
    val brand: String = "Generic",
    val model: String = "Device",
    val codeName: String = "unknown",
    val chipset: String = "ARM64 SoC",
    val androidVersion: String = "Android",
    val sdkInt: Int = 24,
    val totalRamGb: Float = 8.0f,
    val cpuCores: Int = 8,
    val primaryAbi: String = "arm64-v8a",
    val formFactor: DeviceFormFactor = DeviceFormFactor.PHONE,
    val chargingEcosystemAr: String = "USB-IF PD 3.0 / PPS القياسي",
    val chargingEcosystemEn: String = "USB-IF PD 3.0 / PPS",
    val recommendedCableAr: String = "كابل Type-C 3A/5A متوافق مع USB-IF (مقاومة < 180 mΩ)",
    val recommendedCableEn: String = "USB-IF certified Type-C 3A/5A cable (resistance < 180 mΩ)",
    val recommendedPowerWatts: Int = 25,
    val safeThermalCeilingC: Float = 41.0f,
    val nominalDesignCapacityMah: Int = 5000,
    val isDualCellSuspected: Boolean = false,
    val isLowRamDevice: Boolean = false,
    val performanceTier: DevicePerformanceTier = DevicePerformanceTier.FLAGSHIP,
    val lowEndReasonAr: String = "",
    val lowEndReasonEn: String = ""
) {
    val isLowEndDevice: Boolean
        get() = performanceTier == DevicePerformanceTier.LOW_END

    fun localizedEcosystem(isArabic: Boolean): String = if (isArabic) chargingEcosystemAr else chargingEcosystemEn
    fun localizedRecommendedCable(isArabic: Boolean): String = if (isArabic) recommendedCableAr else recommendedCableEn
    fun localizedLowEndReason(isArabic: Boolean): String = if (isArabic) lowEndReasonAr else lowEndReasonEn
}

enum class CellHealthStatus(
    val label: String,
    val labelAr: String,
    val color: Color,
    val description: String,
    val descriptionAr: String
) {
    PRISTINE(
        "Pristine Medical Grade",
        "حالة نقية ممتازة",
        TactileGreen,
        "Solid crystal cathode lattice. Zero measurable dendrite formation.",
        "بنية كاثود بلورية سليمة مع انعدام ترسبات التشعب الليثيومي."
    ),
    OPTIMAL(
        "Optimal Operating Matrix",
        "مصفوفة تشغيل مثالية",
        TactileCyan,
        "Nominal cycle degradation within manufacturer design specifications.",
        "تآكل دورات طبيعي ضمن المواصفات التصميمية القياسية للشركة المصنعة."
    ),
    MODERATE(
        "Aging Cell Matrix",
        "تراجع تدريجي في الخلية",
        TactileAmber,
        "Slight capacity fade detected. Recommend 20%-80% charging habits.",
        "رصد تراجع طفيف في السعة الكيميائية؛ يُنصح بالشحن بين 20% و 80%."
    ),
    CRITICAL(
        "Severe Cell Degradation",
        "تآكل حرج في الخلية",
        TactileCoralRed,
        "Noticeable internal resistance buildup. Replacement recommended.",
        "ارتفاع ملحوظ في المقاومة الداخلية للخلية؛ يُوصى بفحص أو استبدال البطارية."
    );

    fun localizedLabel(isArabic: Boolean): String = if (isArabic) labelAr else label
    fun localizedDescription(isArabic: Boolean): String = if (isArabic) descriptionAr else description
}

data class BatterySohPrediction(
    val healthPercentage: Float = 100.0f,
    val originalCapacityMah: Int = 5000,
    val estimatedCurrentCapacityMah: Int = 5000,
    val totalCyclesCompleted: Int = 0,
    val estimatedRemainingCycles: Int = 1000,
    val estimatedLifespanDays: Int = 1000,
    val coulombicEfficiencyPercent: Float = 99.5f,
    val internalResistanceEstimateMilliOhms: Int = 45,
    val cellStatus: CellHealthStatus = CellHealthStatus.PRISTINE,
    val projectedReplacementDate: String = "--",
    val chemistryType: String = "Li-Ion / Li-Poly (NMC)"
)

