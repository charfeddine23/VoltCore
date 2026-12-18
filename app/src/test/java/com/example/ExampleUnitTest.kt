package com.example

import com.example.data.AppLanguage
import com.example.data.BatteryHealth
import com.example.data.BatteryMonitorRepository
import com.example.data.BatteryStatus
import com.example.data.BatteryTelemetry
import com.example.data.CableDnaTier
import com.example.data.CellHealthStatus
import com.example.data.ChargePlug
import com.example.data.DeviceFormFactor
import com.example.data.DeviceHardwareProfile
import com.example.data.DevicePerformanceTier
import com.example.data.GlassThemeConfig
import com.example.data.GraphicsMode
import com.example.data.LivingBatteryState
import com.example.data.MetricType
import com.example.data.telemetry.AppBatteryUsageTracker
import com.example.data.telemetry.BatteryScienceClassifier
import com.example.data.telemetry.CableDnaStandardsEngine
import com.example.data.telemetry.CurrentCalibrationEngine
import com.example.data.telemetry.DeviceHardwareProfiler
import com.example.data.telemetry.RawAppUsageMetric
import com.example.data.update.InAppUpdateEngine
import com.example.ui.AmperePulseViewModel
import com.example.ui.components.FloatingBottomBarSpec
import com.example.ui.liquidglass.FrostedTopBarSpec
import com.example.ui.liquidglass.GlassSelectionPillSpec
import com.example.ui.liquidglass.GlassShadow
import com.example.ui.liquidglass.Highlight
import com.example.ui.liquidglass.Lens
import com.example.ui.liquidglass.LiquidGlassDefaults
import com.example.ui.liquidglass.LiquidGlassShaders
import com.example.ui.liquidglass.TopFadeBlurSpec
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testBatteryTelemetryModel() {
        val telemetry = BatteryTelemetry(
            percentage = 84,
            status = BatteryStatus.CHARGING,
            plugType = ChargePlug.AC,
            health = BatteryHealth.GOOD,
            voltageMv = 4182,
            currentMa = 2340,
            wattageW = 9.78f,
            livingState = LivingBatteryState.ENERGY_STORING
        )
        assertEquals(84, telemetry.percentage)
        assertEquals(BatteryStatus.CHARGING, telemetry.status)
        assertEquals(ChargePlug.AC, telemetry.plugType)
        assertEquals(LivingBatteryState.ENERGY_STORING, telemetry.livingState)
        assertTrue(telemetry.wattageW > 0f)
    }

    @Test
    fun testLivingBatteryStates() {
        assertEquals(4, LivingBatteryState.entries.size)
        assertEquals("Thermal Stress", LivingBatteryState.OVERDRIVE_HEATING.title)
        assertEquals("Thermal Recovery", LivingBatteryState.COOLING.title)
        assertEquals("Active Charging", LivingBatteryState.ENERGY_STORING.title)
        assertEquals("Quiescent Standby", LivingBatteryState.DEEP_SLEEP.title)
    }

    @Test
    fun testPureScientificBatteryClassificationAndOrdering() {
        val profile = DeviceHardwareProfile(
            brand = "Samsung",
            model = "Galaxy Test",
            safeThermalCeilingC = 42.0f,
            nominalDesignCapacityMah = 5000
        )

        val warmFastChargeState = BatteryScienceClassifier.classifyState(
            temperatureC = 38.5f,
            voltageMv = 4150,
            currentMa = 2600,
            percentage = 48,
            isCharging = true,
            isScreenInteractive = true,
            tempDropRatePerTick = 0.0f,
            deviceThermalCeilingC = profile.safeThermalCeilingC,
            nominalCapacityMah = profile.nominalDesignCapacityMah
        )
        assertEquals(LivingBatteryState.ENERGY_STORING, warmFastChargeState)

        val stressState = BatteryScienceClassifier.classifyState(
            temperatureC = 42.5f,
            voltageMv = 4200,
            currentMa = 2400,
            percentage = 55,
            isCharging = true,
            isScreenInteractive = true,
            tempDropRatePerTick = -0.05f,
            deviceThermalCeilingC = profile.safeThermalCeilingC,
            nominalCapacityMah = profile.nominalDesignCapacityMah
        )
        assertEquals(LivingBatteryState.OVERDRIVE_HEATING, stressState)

        val coldState = BatteryScienceClassifier.classifyState(
            temperatureC = 12.0f,
            voltageMv = 3900,
            currentMa = 900,
            percentage = 40,
            isCharging = true,
            isScreenInteractive = true,
            tempDropRatePerTick = 0.0f,
            deviceThermalCeilingC = profile.safeThermalCeilingC,
            nominalCapacityMah = profile.nominalDesignCapacityMah
        )
        assertEquals(LivingBatteryState.COOLING, coldState)

        val idleState = BatteryScienceClassifier.classifyState(
            temperatureC = 26.0f,
            voltageMv = 3890,
            currentMa = -180,
            percentage = 72,
            isCharging = false,
            isScreenInteractive = false,
            tempDropRatePerTick = 0.0f,
            deviceThermalCeilingC = profile.safeThermalCeilingC,
            nominalCapacityMah = profile.nominalDesignCapacityMah
        )
        assertEquals(LivingBatteryState.DEEP_SLEEP, idleState)

        val stressProfile = BatteryScienceClassifier.buildScienceProfile(
            telemetry = BatteryTelemetry(
                percentage = 55,
                voltageMv = 4200,
                currentMa = 2400,
                temperatureC = 43.0f,
                livingState = LivingBatteryState.OVERDRIVE_HEATING
            ),
            deviceProfile = profile
        )
        assertEquals(4, stressProfile.orderedMetrics.size)
        assertEquals(MetricType.TEMPERATURE, stressProfile.orderedMetrics.first().type)

        val chargingProfile = BatteryScienceClassifier.buildScienceProfile(
            telemetry = BatteryTelemetry(
                percentage = 45,
                voltageMv = 4150,
                currentMa = 3000,
                temperatureC = 32.0f,
                status = BatteryStatus.CHARGING,
                plugType = ChargePlug.AC,
                livingState = LivingBatteryState.ENERGY_STORING
            ),
            deviceProfile = profile
        )
        assertEquals(4, chargingProfile.orderedMetrics.size)
        assertEquals(MetricType.CURRENT, chargingProfile.orderedMetrics.first().type)
        assertEquals(0.60f, chargingProfile.cRate, 0.001f)
    }

    @Test
    fun testGlassThemeConfigAndOnlyLightDarkDefaults() {
        val config = GlassThemeConfig()
        assertFalse(config.isDarkMode)
        assertTrue(config.liquidGlass)
        assertFalse(config.glassPerformance)
        assertTrue(config.progressiveBlur)
        assertFalse(config.reduceDynamicBlur)
        assertFalse(config.reduceAnimation)
        assertTrue(config.glowIntensity in 0.3f..1.0f)
        assertTrue(config.target120FpsMode)
        assertTrue(config.showLiquidDroplet)
        assertEquals(1.0f, config.currentMultiplier, 0.001f)
        assertEquals(0.0f, config.currentZeroOffsetMa, 0.001f)
        assertEquals(42.0f, config.highTempThresholdC, 0.001f)
        assertTrue(config.copy(isDarkMode = true).isDarkMode)
    }

    @Test
    fun testLiquidGlassExactSpecificationConstants() {
        // 2. Colors & Vibrancy
        assertEquals(1.0f, LiquidGlassDefaults.VIBRANCY, 0.0001f)
        assertEquals(1.5f, LiquidGlassDefaults.SATURATION, 0.0001f)
        assertEquals(0.40f, LiquidGlassDefaults.SURFACE_OPACITY, 0.0001f)
        assertEquals(0.50f, LiquidGlassDefaults.LIGHT_INDICATOR_OPACITY, 0.0001f)
        assertEquals(0.14f, LiquidGlassDefaults.DARK_INDICATOR_OPACITY, 0.0001f)

        // 3. Blur & Resolution Scale
        assertEquals(8.dp, LiquidGlassDefaults.BLUR_RADIUS_DP)
        assertEquals(0.33f, LiquidGlassDefaults.GLASS_RESOLUTION_SCALE, 0.0001f)
        assertEquals(16.dp, LiquidGlassDefaults.FROST_BLUR_RADIUS_DP)
        assertEquals(0.25f, LiquidGlassDefaults.FROST_RESOLUTION_SCALE, 0.0001f)
        assertEquals(8f * 3f * 0.33f, LiquidGlassDefaults.normalBlurPx(3f), 0.001f)
        assertEquals(16f * 3f * 0.25f, LiquidGlassDefaults.frostBlurPx(3f), 0.001f)

        // 4. Lens & 7-sample chromatic aberration
        assertEquals(0.5f, Lens.LENS_HEIGHT, 0.0001f)
        assertEquals(0.5f, Lens.LENS_AMOUNT, 0.0001f)
        assertEquals(48.dp, Lens.LENS_MAX_DP)
        assertEquals(24f * 0.33f, Lens.EFFECTIVE_HEIGHT_DP.value, 0.001f)
        assertEquals(24f * 0.33f, Lens.EFFECTIVE_AMOUNT_DP.value, 0.001f)
        assertEquals(12.dp, Lens.RaisedPill.height)
        assertEquals(14.dp, Lens.RaisedPill.amount)
        assertEquals(7, LiquidGlassShaders.SPECTRAL_SAMPLE_COUNT)

        // 5. Edges, Highlight, Shadow
        assertEquals(0.5.dp, LiquidGlassDefaults.GLASS_EDGE_WIDTH)
        assertEquals(0.10f, LiquidGlassDefaults.GLASS_EDGE_COLOR.alpha, 0.005f)
        assertEquals(0.5.dp, Highlight.Default.width)
        assertEquals(0.25.dp, Highlight.Default.blurRadius)
        assertEquals(45.0f, Highlight.Default.angleDegrees, 0.001f)
        assertEquals(1.0f, Highlight.Default.falloff, 0.001f)
        assertEquals(24.dp, GlassShadow.Default.radius)
        assertEquals(4.dp, GlassShadow.Default.offset.y)
        assertEquals(0.10f, GlassShadow.Default.color.alpha, 0.005f)

        // 6. Pill & FloatingBottomBar
        assertEquals(9.dp, GlassSelectionPillSpec.PILL_GROW_HEIGHT)
        assertEquals(280.0f, GlassSelectionPillSpec.TRAVEL_STIFFNESS, 0.001f)
        assertEquals(31.4f, GlassSelectionPillSpec.TRAVEL_DAMPING, 0.001f)
        assertEquals(250.0f, GlassSelectionPillSpec.LIFT_STIFFNESS, 0.001f)
        assertEquals(19.0f, GlassSelectionPillSpec.LIFT_DAMPING_X, 0.001f)
        assertEquals(22.1f, GlassSelectionPillSpec.LIFT_DAMPING_Y, 0.001f)
        assertEquals(1000.0f, GlassSelectionPillSpec.MATERIAL_STIFFNESS, 0.001f)
        assertEquals(63.3f, GlassSelectionPillSpec.MATERIAL_DAMPING, 0.001f)
        assertEquals(0.92f, GlassSelectionPillSpec.HANDOVER_START, 0.001f)
        assertEquals(0.12f, GlassSelectionPillSpec.MAX_DEFORMATION, 0.001f)
        assertEquals(19.dp, FloatingBottomBarSpec.NAV_BAR_GUTTER)
        assertEquals(6.dp, FloatingBottomBarSpec.NAV_BAR_LIFT)
        assertEquals(15.dp, FloatingBottomBarSpec.GESTURE_BAR_FLOOR)
        assertEquals(4.dp, FloatingBottomBarSpec.PILL_INSET)
        assertEquals(6.5.dp, FloatingBottomBarSpec.TAB_VERTICAL_PADDING)
        assertEquals(28.dp, FloatingBottomBarSpec.TAB_ICON_SIZE)

        // 7. TopFadeBlur & FrostedTopBar
        assertEquals(52.dp, TopFadeBlurSpec.TopBarContentHeight)
        assertEquals(12.dp, TopFadeBlurSpec.TopBarContentGap)
        assertEquals(24.dp, TopFadeBlurSpec.BLUR_MAX)
        assertEquals(16.dp, TopFadeBlurSpec.FADE_RUN)
        assertEquals(0.60f, TopFadeBlurSpec.FOOT_FADE_START, 0.001f)
        assertEquals(8, TopFadeBlurSpec.FOOT_FADE_STOPS)
        assertEquals(0.33f, TopFadeBlurSpec.INPUT_SCALE, 0.001f)
        assertEquals(0.0f, TopFadeBlurSpec.NOISE_FACTOR, 0.001f)
        assertTrue(TopFadeBlurSpec.TINTS.isEmpty())
        assertEquals(44.dp, FrostedTopBarSpec.TOP_CONTROL_SIZE)
        assertEquals(10.dp, FrostedTopBarSpec.ACTION_GAP)
        assertEquals(1.5.dp, FrostedTopBarSpec.ACTION_EDGE_INSET)
    }

    @Test
    fun testCurrentCalibrationEngineMath() {
        val engine = CurrentCalibrationEngine(
            context = null,
            initialMultiplier = 1.0f,
            initialOffsetMa = 0.0f
        )

        // Pure hardware policy: returns 0 (never fabricates fake current) when BatteryManager is absent
        assertEquals(0, engine.sampleCurrentMa(null, isCharging = false))
        assertEquals(0, engine.sampleCurrentMa(null, isCharging = true))

        engine.updateCalibration(newMultiplier = 1.10f, newOffsetMa = 20.0f)
        assertEquals(1.10f, engine.multiplier, 0.01f)
        assertEquals(20.0f, engine.zeroOffsetMa, 0.01f)
    }

    @Test
    fun testAutoUpdateVersionComparison() {
        val config = GlassThemeConfig()
        assertTrue(config.autoUpdateEnabled)

        assertTrue(InAppUpdateEngine.compareSemanticVersions("1.0.1", "1.0.0") > 0)
        assertTrue(InAppUpdateEngine.compareSemanticVersions("1.1.0", "1.0.99") > 0)
        assertEquals(0, InAppUpdateEngine.compareSemanticVersions("1.0.5", "1.0.5"))
        assertTrue(InAppUpdateEngine.compareSemanticVersions("1.0.4", "1.0.5") < 0)
    }

    @Test
    fun testAppBatteryUsageStrictDescendingSort() {
        val raw = listOf(
            RawAppUsageMetric(
                packageName = "com.example.notes",
                appName = "Notes",
                foregroundTimeMs = 15L * 60_000L,
                wakeEventsCount = 2,
                powerMultiplier = 0.9f
            ),
            RawAppUsageMetric(
                packageName = "com.example.heavygame",
                appName = "Heavy Game",
                foregroundTimeMs = 120L * 60_000L,
                wakeEventsCount = 15,
                powerMultiplier = 1.65f
            ),
            RawAppUsageMetric(
                packageName = "com.example.video",
                appName = "Video Stream",
                foregroundTimeMs = 60L * 60_000L,
                wakeEventsCount = 5,
                powerMultiplier = 1.40f
            )
        )

        val sorted = AppBatteryUsageTracker.calculateAndSortConsumption(
            metrics = raw,
            batteryCapacityMah = 5000
        )
        assertEquals(3, sorted.size)
        assertEquals(1, sorted[0].rank)
        assertEquals("Heavy Game", sorted[0].appName)
        assertEquals(2, sorted[1].rank)
        assertEquals("Video Stream", sorted[1].appName)
        assertEquals(3, sorted[2].rank)
        assertEquals("Notes", sorted[2].appName)
        assertTrue(sorted[0].consumptionPercent > sorted[1].consumptionPercent)
        assertTrue(sorted[1].consumptionPercent > sorted[2].consumptionPercent)
        assertTrue(sorted.all { it.estimatedMah > 0 })
    }

    @Test
    fun testInternationalCableDnaStandardsEngine() {
        val profile = DeviceHardwareProfile(
            brand = "Google",
            model = "Pixel Test",
            chargingEcosystemEn = "USB-IF PD 3.0 + PPS",
            recommendedPowerWatts = 27,
            safeThermalCeilingC = 41.0f
        )

        val oemCable = CableDnaStandardsEngine.evaluate(
            telemetry = BatteryTelemetry(
                percentage = 50,
                status = BatteryStatus.CHARGING,
                plugType = ChargePlug.AC,
                voltageMv = 4130,
                currentMa = 3500,
                temperatureC = 33.0f
            ),
            deviceProfile = profile,
            observedBaselineOcvMv = 3830,
            dynamicDeltaImpedanceMilliOhms = 90,
            currentRipplePercent = 2.0f,
            isArabic = false
        )
        assertEquals(CableDnaTier.LEGENDARY_ORIGINAL, oemCable.tier)
        assertTrue(oemCable.estimatedAwg.contains("20 AWG"))
        assertTrue(oemCable.standardCompliance.contains("PASS"))

        // Zero voltage or <50mA current MUST NOT fabricate fake resistance or current
        val zeroVoltCable = CableDnaStandardsEngine.evaluate(
            telemetry = BatteryTelemetry(
                percentage = 50,
                status = BatteryStatus.CHARGING,
                plugType = ChargePlug.AC,
                voltageMv = 0,
                currentMa = 20,
                temperatureC = 30.0f
            ),
            deviceProfile = profile,
            observedBaselineOcvMv = 3830,
            dynamicDeltaImpedanceMilliOhms = 0,
            currentRipplePercent = 0f,
            isArabic = false
        )
        assertEquals(0, zeroVoltCable.measuredCurrentMa)
        assertEquals(0, zeroVoltCable.resistanceMilliOhms)
    }

    @Test
    fun testGraphicsModeHasNoProMode() {
        assertEquals(2, GraphicsMode.entries.size)
        assertTrue(GraphicsMode.entries.contains(GraphicsMode.STANDARD))
        assertTrue(GraphicsMode.entries.contains(GraphicsMode.SIMPLE))
        assertEquals(GraphicsMode.SIMPLE, GraphicsMode.fromKey("simple"))
        assertEquals(GraphicsMode.STANDARD, GraphicsMode.fromKey("pro"))
        assertEquals(GraphicsMode.STANDARD, GraphicsMode.fromKey("invalid"))

        val defaultConfig = GlassThemeConfig()
        assertEquals(GraphicsMode.STANDARD, defaultConfig.graphicsMode)
        assertFalse(defaultConfig.isSimpleMode)
        assertFalse(defaultConfig.dropletDragNavigationEnabled)

        val simpleConfig = defaultConfig.copy(graphicsMode = GraphicsMode.SIMPLE)
        assertTrue(simpleConfig.isSimpleMode)
    }

    @Test
    fun testVoltageNormalizationPrecisionUnits() {
        assertEquals(4182, BatteryMonitorRepository.normalizeVoltageMv(4182L))
        assertEquals(4185, BatteryMonitorRepository.normalizeVoltageMv(4_185_000L))
        assertEquals(8420, BatteryMonitorRepository.normalizeVoltageMv(8_420_000L))
        assertEquals(4000, BatteryMonitorRepository.normalizeVoltageMv(4L))
        assertEquals(0, BatteryMonitorRepository.normalizeVoltageMv(42L)) // Reject bogus intermediate value
        assertEquals(0, BatteryMonitorRepository.normalizeVoltageMv(-1L))
        assertEquals(0, BatteryMonitorRepository.normalizeVoltageMv(0L))
    }

    @Test
    fun testFluidCurveMathSuppressesMicroOscillations() {
        val tinyJitter = (0 until 24).map { idx ->
            com.example.data.TelemetryPoint(
                timestamp = idx * 1000L,
                value = if (idx % 2 == 0) 4180f else 4181f
            )
        }
        val calmKnots = com.example.ui.components.FluidCurveMath.computeNormalizedKnots(
            points = tinyJitter,
            minVisualSpan = 80f,
            knotCount = 12
        )
        assertEquals(12, calmKnots.size)
        val calmSpread = calmKnots.max() - calmKnots.min()
        assertTrue("Tiny 1mV jitter should compress to < 0.03 visual amplitude, got $calmSpread", calmSpread < 0.03f)

        val risingTrend = (0 until 24).map { idx ->
            com.example.data.TelemetryPoint(
                timestamp = idx * 1000L,
                value = 3800f + idx * 15f
            )
        }
        val trendKnots = com.example.ui.components.FluidCurveMath.computeNormalizedKnots(
            points = risingTrend,
            minVisualSpan = 80f,
            knotCount = 12
        )
        assertEquals(12, trendKnots.size)
        assertTrue(trendKnots.last() > trendKnots.first() + 0.45f)
        for (i in 1 until trendKnots.size) {
            assertTrue(trendKnots[i] >= trendKnots[i - 1])
        }
    }

    @Test
    fun testBilingualLocalizationSupport() {
        assertEquals("ar", AppLanguage.ARABIC.code)
        assertTrue(AppLanguage.ARABIC.isRtl)
        assertTrue(AppLanguage.ARABIC.isArabic)
        assertEquals("en", AppLanguage.ENGLISH.code)
        assertFalse(AppLanguage.ENGLISH.isRtl)
        assertFalse(AppLanguage.ENGLISH.isArabic)
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.ARABIC, AppLanguage.fromCode("ar"))
        assertEquals(AppLanguage.ARABIC, GlassThemeConfig().appLanguage)

        val telemetry = BatteryTelemetry(
            percentage = 52,
            voltageMv = 4150,
            currentMa = 2500,
            temperatureC = 33.5f,
            status = BatteryStatus.CHARGING,
            plugType = ChargePlug.AC,
            livingState = LivingBatteryState.ENERGY_STORING
        )
        val profile = DeviceHardwareProfile(
            brand = "Samsung",
            model = "Galaxy Ultra",
            safeThermalCeilingC = 42.0f,
            nominalDesignCapacityMah = 5000
        )

        val scienceAr = BatteryScienceClassifier.buildScienceProfile(telemetry, profile, isArabic = true)
        val scienceEn = BatteryScienceClassifier.buildScienceProfile(telemetry, profile, isArabic = false)
        assertTrue(scienceAr.reasonAr != scienceEn.reasonAr)
        assertTrue(scienceAr.phaseLabelAr != scienceEn.phaseLabelAr)
        assertTrue(scienceAr.scienceReference != scienceEn.scienceReference)
        assertTrue(scienceAr.thermalAssessment.zoneTitleAr != scienceEn.thermalAssessment.zoneTitleAr)

        assertTrue(LivingBatteryState.ENERGY_STORING.localizedTitle(true) != LivingBatteryState.ENERGY_STORING.localizedTitle(false))
        assertTrue(CableDnaTier.LEGENDARY_ORIGINAL.localizedTitle(true) != CableDnaTier.LEGENDARY_ORIGINAL.localizedTitle(false))
        assertTrue(CellHealthStatus.PRISTINE.localizedLabel(true) != CellHealthStatus.PRISTINE.localizedLabel(false))
        assertTrue(DeviceFormFactor.PHONE.localizedLabel(true) != DeviceFormFactor.PHONE.localizedLabel(false))
    }

    @Test
    fun testInAppUpdateUrlSecurity() {
        assertTrue(InAppUpdateEngine.isTrustedUpdateUrl("https://api.github.com/repos/charfeddine23/Ampere/releases/latest"))
        assertTrue(InAppUpdateEngine.isTrustedUpdateUrl("https://github.com/charfeddine23/Ampere/releases/download/v1.0.1/VoltCore.apk"))
        assertTrue(InAppUpdateEngine.isTrustedUpdateUrl("https://objects.githubusercontent.com/github-production-release-asset-2e65be/app.apk"))

        assertFalse(InAppUpdateEngine.isTrustedUpdateUrl("http://github.com/charfeddine23/Ampere/releases/latest"))
        assertFalse(InAppUpdateEngine.isTrustedUpdateUrl("https://evil.example.com/VoltCore.apk"))
        assertFalse(InAppUpdateEngine.isTrustedUpdateUrl("https://github.com@evil.example.com/VoltCore.apk"))
        assertFalse(InAppUpdateEngine.isTrustedUpdateUrl("file:///sdcard/Download/evil.apk"))
        assertFalse(InAppUpdateEngine.isTrustedUpdateUrl(""))
        assertFalse(InAppUpdateEngine.isTrustedUpdateUrl(null))
    }

    @Test
    fun testCooldownsAndHardwareTierDetection() {
        assertEquals(6L * 60L * 60L * 1000L, AmperePulseViewModel.AUTO_UPDATE_COOLDOWN_MS)
        assertEquals(45_000L, AmperePulseViewModel.APP_USAGE_REFRESH_COOLDOWN_MS)

        val flagshipEval = DeviceHardwareProfiler.evaluatePerformanceTier(
            isLowRamDevice = false,
            totalRamGb = 8.0f,
            cpuCores = 8,
            sdkInt = 34,
            primaryAbi = "arm64-v8a",
            chipset = "Snapdragon 8 Gen 3",
            model = "Galaxy S24"
        )
        assertEquals(DevicePerformanceTier.FLAGSHIP, flagshipEval.tier)
        assertFalse(DeviceHardwareProfile(performanceTier = flagshipEval.tier).isLowEndDevice)

        val lowRamEval = DeviceHardwareProfiler.evaluatePerformanceTier(
            isLowRamDevice = true,
            totalRamGb = 2.0f,
            cpuCores = 4,
            sdkInt = 31,
            primaryAbi = "armeabi-v7a",
            chipset = "MT6739",
            model = "Galaxy A01 Core"
        )
        assertEquals(DevicePerformanceTier.LOW_END, lowRamEval.tier)
        assertTrue(DeviceHardwareProfile(performanceTier = lowRamEval.tier).isLowEndDevice)
    }

    @Test
    fun testCurrentNormalizationAndFullBatteryDischarge() {
        val dischargeMa = CurrentCalibrationEngine.normalizeHardwareCurrentMa(
            rawVal = -1_450_000,
            isCharging = false,
            isFull = false
        )
        assertEquals(-1450f, dischargeMa, 0.01f)

        val fullNetDischargeMa = CurrentCalibrationEngine.normalizeHardwareCurrentMa(
            rawVal = -220_000,
            isCharging = true,
            isFull = true
        )
        assertEquals(-220f, fullNetDischargeMa, 0.01f)

        val reversedChargeMa = CurrentCalibrationEngine.normalizeHardwareCurrentMa(
            rawVal = -2_400_000,
            isCharging = true,
            isFull = false
        )
        assertEquals(2400f, reversedChargeMa, 0.01f)
    }

    @Test
    fun testCableDnaHeavyUnpluggedDischargeRemainsStandby() {
        val profile = DeviceHardwareProfile(
            brand = "Samsung",
            model = "Galaxy S24",
            chargingEcosystemEn = "USB-IF PD 3.0 + PPS",
            recommendedPowerWatts = 25,
            safeThermalCeilingC = 42.0f
        )

        val standbyResult = CableDnaStandardsEngine.evaluate(
            telemetry = BatteryTelemetry(
                percentage = 64,
                status = BatteryStatus.DISCHARGING,
                plugType = ChargePlug.NONE,
                voltageMv = 3920,
                currentMa = -1800,
                temperatureC = 31.0f
            ),
            deviceProfile = profile,
            observedBaselineOcvMv = 3920,
            dynamicDeltaImpedanceMilliOhms = 0,
            currentRipplePercent = 0f,
            isArabic = false
        )
        assertEquals(0, standbyResult.measuredCurrentMa)
        assertEquals(0, standbyResult.resistanceMilliOhms)
        assertEquals("Standby (Unplugged)", standbyResult.chargingPhase)
    }

    @Test
    fun testGoogleServicesSecretConfigParsingAndValidation() {
        val pkg = "com.aistudio.amperepulse.kzqv"
        val cfg = com.example.data.config.GoogleServicesSecretConfig

        // Missing or placeholder secret -> MissingSecret
        assertEquals(
            com.example.data.config.GoogleServicesSecretConfig.State.MissingSecret,
            cfg.parse("", pkg)
        )
        assertEquals(
            com.example.data.config.GoogleServicesSecretConfig.State.MissingSecret,
            cfg.parse(cfg.PLACEHOLDER, pkg)
        )

        // Invalid JSON -> InvalidJson
        assertTrue(
            cfg.parse("not-valid-json", pkg) is
                com.example.data.config.GoogleServicesSecretConfig.State.InvalidJson
        )

        // Synthetic valid JSON matching app package -> Ready
        val sampleJson = """
            {
              "project_info": { "project_number": "123456", "project_id": "demo-proj", "storage_bucket": "demo.appspot.com" },
              "client": [{
                "client_info": { "mobilesdk_app_id": "1:123456:android:abc", "android_client_info": { "package_name": "$pkg" } },
                "oauth_client": [
                  { "client_id": "android-id", "client_type": 1, "android_info": { "package_name": "$pkg", "certificate_hash": "deadbeef" } },
                  { "client_id": "web-id", "client_type": 3 }
                ],
                "api_key": [{ "current_key": "SYNTHETIC_TEST_KEY" }]
              }]
            }
        """.trimIndent()
        val parsed = cfg.parse(sampleJson, pkg)
        assertTrue(parsed is com.example.data.config.GoogleServicesSecretConfig.State.Ready)
        val ready = (parsed as com.example.data.config.GoogleServicesSecretConfig.State.Ready).config
        assertEquals("demo-proj", ready.projectId)
        assertEquals("123456", ready.projectNumber)
        assertEquals(pkg, ready.packageName)
        assertEquals("SYNTHETIC_TEST_KEY", ready.apiKey)
        assertEquals("android-id", ready.androidOauthClientId)
        assertEquals("web-id", ready.webOauthClientId)
        assertEquals("deadbeef", ready.certificateHash)

        // Base64-encoded JSON -> Ready
        val b64 = java.util.Base64.getEncoder().encodeToString(sampleJson.toByteArray(Charsets.UTF_8))
        assertTrue(
            cfg.parse(b64, pkg) is
                com.example.data.config.GoogleServicesSecretConfig.State.Ready
        )

        // Package mismatch -> PackageMismatch
        val mismatch = cfg.parse(sampleJson, "com.other.app")
        assertTrue(mismatch is com.example.data.config.GoogleServicesSecretConfig.State.PackageMismatch)
    }
}
