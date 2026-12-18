package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.data.AppLanguage
import com.example.data.GlassThemeConfig
import com.example.data.GraphicsMode
import com.example.data.TemperatureUnit

/**
 * SharedPreferences storage for user settings & theme preferences.
 * Ensures that dark mode, active cyber skin, app tier, accent color,
 * alert triggers, and preferences persist across app swipe-away and restarts.
 */
class SettingsPreferencesManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadThemeConfig(): GlassThemeConfig {
        val isDarkMode = prefs.getBoolean(KEY_IS_DARK_MODE, false)
        val glowIntensity = prefs.getFloat(KEY_GLOW_INTENSITY, 0.75f)

        val tempUnitStr = prefs.getString(KEY_TEMP_UNIT, TemperatureUnit.CELSIUS.name) ?: TemperatureUnit.CELSIUS.name
        val temperatureUnit = try {
            TemperatureUnit.valueOf(tempUnitStr)
        } catch (_: Exception) {
            TemperatureUnit.CELSIUS
        }

        val soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true)
        val bgServiceEnabled = prefs.getBoolean(KEY_BG_SERVICE_ENABLED, true)
        val alertOn80 = prefs.getBoolean(KEY_ALERT_80, true)
        val alertOnHighTemp = prefs.getBoolean(KEY_ALERT_HIGH_TEMP, true)
        val highTempThreshold = prefs.getFloat(KEY_HIGH_TEMP_THRESHOLD, 42.0f)
        val hapticEnabled = prefs.getBoolean(KEY_HAPTIC_ENABLED, true)
        val showFpsOverlay = prefs.getBoolean(KEY_SHOW_FPS, true)

        val graphicsMode = GraphicsMode.fromKey(prefs.getString(KEY_GRAPHICS_MODE, GraphicsMode.STANDARD.key))
        val appLanguage = AppLanguage.fromCode(prefs.getString(KEY_APP_LANGUAGE, AppLanguage.ARABIC.code))
        return GlassThemeConfig(
            isDarkMode = isDarkMode,
            glowIntensity = glowIntensity,
            temperatureUnit = temperatureUnit,
            samplingIntervalMs = 1000L,
            soundEffectsEnabled = soundEnabled,
            backgroundServiceEnabled = bgServiceEnabled,
            alertOn80Percent = alertOn80,
            alertOnHighTemp = alertOnHighTemp,
            highTempThresholdC = highTempThreshold,
            hapticFeedbackEnabled = hapticEnabled,
            target120FpsMode = prefs.getBoolean(KEY_TARGET_120FPS, true),
            showFpsOverlay = showFpsOverlay,
            showLiquidDroplet = prefs.getBoolean(KEY_SHOW_LIQUID_DROPLET, true),
            autoUpdateEnabled = prefs.getBoolean(KEY_AUTO_UPDATE_ENABLED, true),
            currentMultiplier = prefs.getFloat(KEY_CURRENT_MULTIPLIER, 1.0f),
            currentZeroOffsetMa = prefs.getFloat(KEY_CURRENT_ZERO_OFFSET, 0.0f),
            graphicsMode = graphicsMode,
            dropletDragNavigationEnabled = prefs.getBoolean(KEY_DROPLET_DRAG_NAV, false),
            appLanguage = appLanguage,
            liquidGlass = prefs.getBoolean(KEY_LIQUID_GLASS, true),
            glassPerformance = prefs.getBoolean(KEY_GLASS_PERFORMANCE, false),
            progressiveBlur = prefs.getBoolean(KEY_PROGRESSIVE_BLUR, true),
            reduceDynamicBlur = prefs.getBoolean(KEY_REDUCE_DYNAMIC_BLUR, false),
            reduceAnimation = prefs.getBoolean(KEY_REDUCE_ANIMATION, false)
        )
    }

    fun saveThemeConfig(config: GlassThemeConfig) {
        prefs.edit().apply {
            putBoolean(KEY_IS_DARK_MODE, config.isDarkMode)
            putFloat(KEY_GLOW_INTENSITY, config.glowIntensity)
            putString(KEY_TEMP_UNIT, config.temperatureUnit.name)
            putBoolean(KEY_SOUND_ENABLED, config.soundEffectsEnabled)
            putBoolean(KEY_BG_SERVICE_ENABLED, config.backgroundServiceEnabled)
            putBoolean(KEY_ALERT_80, config.alertOn80Percent)
            putBoolean(KEY_ALERT_HIGH_TEMP, config.alertOnHighTemp)
            putFloat(KEY_HIGH_TEMP_THRESHOLD, config.highTempThresholdC)
            putBoolean(KEY_HAPTIC_ENABLED, config.hapticFeedbackEnabled)
            putBoolean(KEY_TARGET_120FPS, config.target120FpsMode)
            putBoolean(KEY_SHOW_FPS, config.showFpsOverlay)
            putBoolean(KEY_SHOW_LIQUID_DROPLET, config.showLiquidDroplet)
            putBoolean(KEY_AUTO_UPDATE_ENABLED, config.autoUpdateEnabled)
            putFloat(KEY_CURRENT_MULTIPLIER, config.currentMultiplier)
            putFloat(KEY_CURRENT_ZERO_OFFSET, config.currentZeroOffsetMa)
            putString(KEY_GRAPHICS_MODE, config.graphicsMode.key)
            putBoolean(KEY_DROPLET_DRAG_NAV, config.dropletDragNavigationEnabled)
            putString(KEY_APP_LANGUAGE, config.appLanguage.code)
            putBoolean(KEY_LIQUID_GLASS, config.liquidGlass)
            putBoolean(KEY_GLASS_PERFORMANCE, config.glassPerformance)
            putBoolean(KEY_PROGRESSIVE_BLUR, config.progressiveBlur)
            putBoolean(KEY_REDUCE_DYNAMIC_BLUR, config.reduceDynamicBlur)
            putBoolean(KEY_REDUCE_ANIMATION, config.reduceAnimation)
            apply()
        }
    }

    fun loadOwnerName(): String {
        return prefs.getString(KEY_OWNER_NAME, "Charfeddine")?.trim()?.ifBlank { "Charfeddine" } ?: "Charfeddine"
    }

    fun saveOwnerName(name: String) {
        val cleaned = name.trim().ifBlank { "Charfeddine" }
        prefs.edit().putString(KEY_OWNER_NAME, cleaned).apply()
    }

    fun isAlert80Triggered(): Boolean = prefs.getBoolean(KEY_ALERT_80_TRIGGERED, false)

    fun setAlert80Triggered(triggered: Boolean) {
        prefs.edit().putBoolean(KEY_ALERT_80_TRIGGERED, triggered).apply()
    }

    fun getLastHighTempAlertMs(): Long = prefs.getLong(KEY_LAST_HIGH_TEMP_ALERT_MS, 0L)

    fun setLastHighTempAlertMs(timestampMs: Long) {
        prefs.edit().putLong(KEY_LAST_HIGH_TEMP_ALERT_MS, timestampMs).apply()
    }

    companion object {
        private const val PREFS_NAME = "ampere_pulse_preferences"
        private const val KEY_IS_DARK_MODE = "is_dark_mode"
        private const val KEY_GLOW_INTENSITY = "glow_intensity"
        private const val KEY_TEMP_UNIT = "temp_unit"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_BG_SERVICE_ENABLED = "bg_service_enabled"
        private const val KEY_ALERT_80 = "alert_80"
        private const val KEY_ALERT_HIGH_TEMP = "alert_high_temp"
        private const val KEY_HIGH_TEMP_THRESHOLD = "high_temp_threshold"
        private const val KEY_HAPTIC_ENABLED = "haptic_enabled"
        private const val KEY_TARGET_120FPS = "target_120fps"
        private const val KEY_SHOW_FPS = "show_fps"
        private const val KEY_SHOW_LIQUID_DROPLET = "show_liquid_droplet"
        private const val KEY_AUTO_UPDATE_ENABLED = "auto_update_enabled"
        private const val KEY_CURRENT_MULTIPLIER = "current_multiplier"
        private const val KEY_CURRENT_ZERO_OFFSET = "current_zero_offset"
        private const val KEY_GRAPHICS_MODE = "graphics_mode"
        private const val KEY_DROPLET_DRAG_NAV = "droplet_drag_nav"
        private const val KEY_APP_LANGUAGE = "app_language"
        private const val KEY_OWNER_NAME = "owner_name"
        private const val KEY_ALERT_80_TRIGGERED = "alert_80_triggered"
        private const val KEY_LAST_HIGH_TEMP_ALERT_MS = "last_high_temp_alert_ms"
        private const val KEY_LIQUID_GLASS = "liquid_glass"
        private const val KEY_GLASS_PERFORMANCE = "glass_performance"
        private const val KEY_PROGRESSIVE_BLUR = "progressive_blur"
        private const val KEY_REDUCE_DYNAMIC_BLUR = "reduce_dynamic_blur"
        private const val KEY_REDUCE_ANIMATION = "reduce_animation"
    }
}
