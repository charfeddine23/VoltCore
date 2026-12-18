package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BatteryMonitorRepository
import com.example.data.BatteryTelemetry
import com.example.data.GlassThemeConfig
import com.example.data.GraphicsMode
import com.example.data.SessionLog
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import android.content.Context
import com.example.data.TelemetryPoint
import com.example.data.telemetry.AppBatteryUsageTracker
import com.example.data.telemetry.AppUsageSnapshot
import com.example.data.update.InAppUpdateEngine
import com.example.data.update.InAppUpdateUiState
import com.example.ui.components.NavigationTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AmperePulseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BatteryMonitorRepository(
        context = application.applicationContext,
        scope = viewModelScope
    )

    val telemetry: StateFlow<BatteryTelemetry> = repository.telemetry
    val voltageHistory: StateFlow<List<TelemetryPoint>> = repository.voltageHistory
    val currentHistory: StateFlow<List<TelemetryPoint>> = repository.currentHistory
    val wattageHistory: StateFlow<List<TelemetryPoint>> = repository.wattageHistory
    val temperatureHistory: StateFlow<List<TelemetryPoint>> = repository.temperatureHistory
    val sessionLogs: StateFlow<List<SessionLog>> = repository.sessionLogs

    val userAccount: StateFlow<com.example.data.UserAccount> = repository.userAccount
    val cableResult: StateFlow<com.example.data.CableDiagnosticResult> = repository.cableResult
    val sohPrediction: StateFlow<com.example.data.BatterySohPrediction> = repository.sohPrediction
    val deviceProfile: StateFlow<com.example.data.DeviceHardwareProfile> = repository.deviceProfile

    private val _selectedTab = MutableStateFlow(NavigationTab.BATTERY)
    val selectedTab: StateFlow<NavigationTab> = _selectedTab.asStateFlow()

    private val prefsManager = com.example.data.local.SettingsPreferencesManager(application.applicationContext)

    private val _themeConfig = MutableStateFlow(prefsManager.loadThemeConfig())
    val themeConfig: StateFlow<GlassThemeConfig> = _themeConfig.asStateFlow()

    private val _isSettingsMenuOpen = MutableStateFlow(false)
    val isSettingsMenuOpen: StateFlow<Boolean> = _isSettingsMenuOpen.asStateFlow()

    private val _isLiquidGlassLabOpen = MutableStateFlow(false)
    val isLiquidGlassLabOpen: StateFlow<Boolean> = _isLiquidGlassLabOpen.asStateFlow()

    private val _appUsageSnapshot = MutableStateFlow(AppUsageSnapshot(isLoading = true))
    val appUsageSnapshot: StateFlow<AppUsageSnapshot> = _appUsageSnapshot.asStateFlow()

    private val updateEngine = InAppUpdateEngine(application.applicationContext)
    val updateUiState: StateFlow<InAppUpdateUiState> = updateEngine.uiState

    data class UnsupportedModeAlert(
        val attemptedMode: GraphicsMode,
        val timestampMs: Long = System.currentTimeMillis()
    )

    private val _unsupportedModeAlert = MutableStateFlow<UnsupportedModeAlert?>(null)
    val unsupportedModeAlert: StateFlow<UnsupportedModeAlert?> = _unsupportedModeAlert.asStateFlow()

    private var lastAutoUpdateCheckMs: Long = 0L
    private var lastUsageRefreshMs: Long = 0L

    fun selectTab(tab: NavigationTab) {
        _selectedTab.value = tab
    }

    init {
        viewModelScope.launch {
            deviceProfile.collect { profile ->
                if (profile.isLowEndDevice && _themeConfig.value.graphicsMode != GraphicsMode.SIMPLE) {
                    val forcedSimple = _themeConfig.value.copy(
                        graphicsMode = GraphicsMode.SIMPLE,
                        samplingIntervalMs = 1000L
                    )
                    _themeConfig.value = forcedSimple
                    prefsManager.saveThemeConfig(forcedSimple)
                }
            }
        }
        // Apply persisted sound & haptic preferences on startup
        com.example.audio.CyberSoundscapeEngine.isEnabled = _themeConfig.value.soundEffectsEnabled
        com.example.audio.CyberHapticsEngine.isEnabled = _themeConfig.value.hapticFeedbackEnabled
        repository.setLanguage(_themeConfig.value.appLanguage)
        updateEngine.setLanguage(_themeConfig.value.appLanguage)
        repository.updateAlertConfig(_themeConfig.value)
        repository.updateCurrentCalibration(
            multiplier = _themeConfig.value.currentMultiplier,
            zeroOffsetMa = _themeConfig.value.currentZeroOffsetMa
        )
        refreshAppBatteryUsage(force = true)
        if (_themeConfig.value.autoUpdateEnabled) {
            lastAutoUpdateCheckMs = System.currentTimeMillis()
            updateEngine.checkForUpdates(
                autoShowOnAvailable = true,
                autoDownloadIfFound = true
            )
        }
    }

    fun refreshAppBatteryUsage(force: Boolean = false) {
        val now = System.currentTimeMillis()
        if (!force && lastUsageRefreshMs > 0L && (now - lastUsageRefreshMs) < APP_USAGE_REFRESH_COOLDOWN_MS) {
            return
        }
        lastUsageRefreshMs = now
        viewModelScope.launch {
            val capacityMah = telemetry.value.capacityMah
            val snapshot = withContext(Dispatchers.IO) {
                AppBatteryUsageTracker.collectUsageSnapshot(
                    context = getApplication(),
                    batteryCapacityMah = capacityMah
                )
            }
            _appUsageSnapshot.value = snapshot
        }
    }

    fun attachUpdateLauncher(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        updateEngine.attachLauncher(launcher)
    }

    fun checkForAppUpdates(
        openDialogImmediatelyOnManual: Boolean = false,
        autoDownloadIfFound: Boolean = true
    ) {
        updateEngine.checkForUpdates(
            autoShowOnAvailable = true,
            openDialogImmediatelyOnManual = openDialogImmediatelyOnManual,
            autoDownloadIfFound = autoDownloadIfFound
        )
    }

    fun cancelAppUpdateDownload() {
        updateEngine.cancelInAppDownload()
    }

    fun openUpdatePreviewDialog() {
        updateEngine.openUpdateDialogPreview()
    }

    fun dismissUpdateDialog() {
        updateEngine.dismissDialog()
    }

    fun triggerAppUpdate(hostContext: Context) {
        updateEngine.startOrCompleteUpdate(hostContext)
    }

    fun onUpdateFlowResult(resultCode: Int) {
        updateEngine.onUpdateFlowResult(resultCode)
    }

    fun onResumeUpdateCheck() {
        val now = System.currentTimeMillis()
        if (_themeConfig.value.autoUpdateEnabled &&
            (now - lastAutoUpdateCheckMs) >= AUTO_UPDATE_COOLDOWN_MS
        ) {
            lastAutoUpdateCheckMs = now
            updateEngine.checkForUpdates(
                autoShowOnAvailable = true,
                autoDownloadIfFound = true
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        updateEngine.release()
        repository.releaseResources()
    }

    fun setAppInForeground(inForeground: Boolean) {
        repository.setAppInForeground(inForeground)
        com.example.audio.CyberSoundscapeEngine.isAppInForeground = inForeground
        com.example.audio.CyberHapticsEngine.isAppInForeground = inForeground
    }

    fun setSohPageActive(active: Boolean) {
        repository.setSohPageActive(active)
    }

    fun setMySpacePageActive(active: Boolean) {
        repository.setMySpacePageActive(active)
    }

    fun dismissUnsupportedModeAlert() {
        _unsupportedModeAlert.value = null
    }

    fun updateThemeConfig(config: GlassThemeConfig) {
        val prev = _themeConfig.value
        val lowEndBlocked = deviceProfile.value.isLowEndDevice && config.graphicsMode != GraphicsMode.SIMPLE
        val modeGuardedConfig = if (lowEndBlocked) {
            _unsupportedModeAlert.value = UnsupportedModeAlert(attemptedMode = config.graphicsMode)
            com.example.audio.CyberHapticsEngine.triggerThermalWarning(getApplication())
            config.copy(
                graphicsMode = GraphicsMode.SIMPLE,
                samplingIntervalMs = 1000L
            )
        } else {
            config
        }
        val sanitized = modeGuardedConfig.copy(
            samplingIntervalMs = 1000L
        )
        _themeConfig.value = sanitized
        prefsManager.saveThemeConfig(sanitized)
        repository.updateAlertConfig(sanitized)
        if (prev.appLanguage != sanitized.appLanguage) {
            repository.setLanguage(sanitized.appLanguage)
            updateEngine.setLanguage(sanitized.appLanguage)
            viewModelScope.launch {
                com.example.widget.WidgetTelemetryUpdater.forceRefresh(
                    context = getApplication(),
                    isArabic = sanitized.appLanguage.isArabic
                )
            }
        }
        com.example.audio.CyberSoundscapeEngine.isEnabled = sanitized.soundEffectsEnabled
        com.example.audio.CyberHapticsEngine.isEnabled = sanitized.hapticFeedbackEnabled
        repository.updateCurrentCalibration(
            multiplier = sanitized.currentMultiplier,
            zeroOffsetMa = sanitized.currentZeroOffsetMa
        )
        val bgChanged = sanitized.backgroundServiceEnabled != prev.backgroundServiceEnabled
        val bgMetaChanged = sanitized.appLanguage != prev.appLanguage ||
            sanitized.temperatureUnit != prev.temperatureUnit
        if (bgChanged) {
            if (sanitized.backgroundServiceEnabled) {
                com.example.service.TelemetryForegroundService.startService(getApplication())
            } else {
                com.example.service.TelemetryForegroundService.stopService(getApplication())
            }
        } else if (sanitized.backgroundServiceEnabled && bgMetaChanged) {
            com.example.service.TelemetryForegroundService.startService(getApplication())
        }
    }

    fun toggleSettingsMenu(open: Boolean) {
        _isSettingsMenuOpen.value = open
    }

    fun toggleLiquidGlassLab(open: Boolean) {
        _isLiquidGlassLabOpen.value = open
    }

    fun resetLiquidGlassDefaults() {
        updateThemeConfig(
            _themeConfig.value.copy(
                liquidGlass = true,
                glassPerformance = false,
                progressiveBlur = true,
                reduceDynamicBlur = false,
                reduceAnimation = false
            )
        )
    }

    fun updateOwnerName(name: String) {
        repository.updateOwnerName(name)
    }

    fun runCableDiagnosticSweep() {
        repository.runCableDiagnosticSweep()
    }

    fun recalibrateSohPrediction(addLog: Boolean = true) {
        repository.recalibrateSohPrediction(addLog = addLog)
    }

    companion object {
        const val AUTO_UPDATE_COOLDOWN_MS = 6L * 60L * 60L * 1000L
        const val APP_USAGE_REFRESH_COOLDOWN_MS = 45_000L
    }
}
