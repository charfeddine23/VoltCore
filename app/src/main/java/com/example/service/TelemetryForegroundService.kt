package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.data.BatteryMonitorRepository
import com.example.data.GlassThemeConfig
import com.example.data.local.SettingsPreferencesManager
import com.example.data.telemetry.CurrentCalibrationEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Persistent Foreground Service ensuring live background telemetry monitoring
 * and battery protection alerts strictly when enabled by the user.
 */
class TelemetryForegroundService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var prefsManager: SettingsPreferencesManager
    private lateinit var calibrationEngine: CurrentCalibrationEngine

    private var lastNotifiedPct: Int = -1
    private var lastNotifiedState: String = ""
    private var lastNotificationUpdateMs: Long = 0L
    @Volatile
    private var cachedConfig: GlassThemeConfig = GlassThemeConfig()
    private var lastConfigReloadMs: Long = 0L

    override fun onCreate() {
        super.onCreate()
        isServiceRunning = true
        prefsManager = SettingsPreferencesManager(applicationContext)
        val initialConfig = prefsManager.loadThemeConfig()
        cachedConfig = initialConfig
        lastConfigReloadMs = System.currentTimeMillis()
        calibrationEngine = CurrentCalibrationEngine(
            context = applicationContext,
            initialMultiplier = initialConfig.currentMultiplier,
            initialOffsetMa = initialConfig.currentZeroOffsetMa
        )

        val isAr = initialConfig.appLanguage.isArabic
        createNotificationChannel(isAr)
        promoteToForeground(
            title = if (isAr) "فولت كور نشط" else "Volt Core Active",
            text = if (isAr) "المراقبة الصامتة للعتاد نشطة" else "Silent Hardware Telemetry Active"
        )

        if (!initialConfig.backgroundServiceEnabled) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
            return
        }

        startTelemetrySamplingLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val config = prefsManager.loadThemeConfig()
        cachedConfig = config
        lastConfigReloadMs = System.currentTimeMillis()
        if (!config.backgroundServiceEnabled) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf(startId)
            return START_NOT_STICKY
        }

        val isAr = config.appLanguage.isArabic
        createNotificationChannel(isAr)
        calibrationEngine.updateCalibration(
            newMultiplier = config.currentMultiplier,
            newOffsetMa = config.currentZeroOffsetMa
        )
        promoteToForeground(
            title = if (isAr) "فولت كور نشط" else "Volt Core Active",
            text = if (isAr) "المراقبة الصامتة للعتاد نشطة" else "Silent Hardware Telemetry Active"
        )
        return START_NOT_STICKY
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf(startId)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        isServiceRunning = false
        serviceScope.cancel()
    }

    private fun promoteToForeground(title: String, text: String) {
        try {
            val notification = createNotification(title, text)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, 0)
            }
        } catch (_: Exception) {
            stopSelf()
        }
    }

    private fun startTelemetrySamplingLoop() {
        serviceScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                if (now - lastConfigReloadMs >= 60_000L) {
                    cachedConfig = prefsManager.loadThemeConfig()
                    lastConfigReloadMs = now
                }
                val config = cachedConfig
                if (!config.backgroundServiceEnabled) {
                    ServiceCompat.stopForeground(this@TelemetryForegroundService, ServiceCompat.STOP_FOREGROUND_REMOVE)
                    stopSelf()
                    break
                }
                calibrationEngine.updateCalibration(
                    newMultiplier = config.currentMultiplier,
                    newOffsetMa = config.currentZeroOffsetMa
                )
                sampleAndNotifyTelemetry(config)
                delay(20_000L)
            }
        }
    }

    private fun sampleAndNotifyTelemetry(config: GlassThemeConfig) {
        try {
            val ifilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val bStatus = registerReceiver(null, ifilter) ?: return

            val rawLevel = bStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = bStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (rawLevel < 0 || scale <= 0) return
            val pct = ((rawLevel / scale.toFloat()) * 100).toInt().coerceIn(0, 100)

            val rawVoltage = bStatus.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
            val voltageMv = BatteryMonitorRepository.normalizeVoltageMv(rawVoltage.toLong())
            if (voltageMv <= 0) return

            val rawTemp = bStatus.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
            if (rawTemp == Int.MIN_VALUE) return
            val tempC = (rawTemp / 10.0f).coerceIn(-30.0f, 90.0f)

            val bm = getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
            val statusInt = bStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val isFull = statusInt == BatteryManager.BATTERY_STATUS_FULL
            val isCharging = statusInt == BatteryManager.BATTERY_STATUS_CHARGING || isFull

            val currentMa = calibrationEngine.sampleCurrentMa(
                batteryManager = bm,
                isCharging = isCharging,
                voltageMv = voltageMv,
                isFull = isFull
            )

            val stateString = when {
                tempC >= config.highTempThresholdC -> "HEATING"
                isCharging -> "STORING"
                tempC < 15.0f -> "COOLING"
                else -> "SLEEP"
            }

            val now = System.currentTimeMillis()
            BatteryMonitorRepository.evaluateAndNotifyAlerts(
                context = applicationContext,
                percent = pct,
                isCharging = isCharging,
                temperatureC = tempC,
                now = now,
                alertOn80PercentEnabled = config.alertOn80Percent,
                alertOnHighTempEnabled = config.alertOnHighTemp,
                highTempThresholdC = config.highTempThresholdC,
                temperatureUnit = config.temperatureUnit,
                isArabic = config.appLanguage.isArabic,
                isAppInForeground = false
            )

            // Throttle notification updates to prevent Android notification rate-limit warnings
            val shouldUpdateNotification = pct != lastNotifiedPct ||
                stateString != lastNotifiedState ||
                (now - lastNotificationUpdateMs >= 60_000L)

            if (shouldUpdateNotification) {
                lastNotifiedPct = pct
                lastNotifiedState = stateString
                lastNotificationUpdateMs = now
                val isAr = config.appLanguage.isArabic
                val currentText = if (currentMa >= 0) "+$currentMa" else "$currentMa"
                val tempLabel = config.temperatureUnit.format(tempC, decimals = 1)
                val notificationText = "${pct}% • ${voltageMv}mV • ${currentText}mA • $tempLabel"
                val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                notificationManager?.notify(
                    NOTIFICATION_ID,
                    createNotification(
                        if (isAr) "قياسات Volt Core" else "Volt Core Telemetry",
                        notificationText
                    )
                )
            }
        } catch (_: Exception) {
            // Guard against background receiver quirks
        }
    }

    private fun createNotificationChannel(isArabic: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                if (isArabic) "خدمة قياسات Volt Core" else "Volt Core Telemetry Service",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = if (isArabic) {
                    "مؤشر صامت عند تفعيل مراقبة البطارية في الخلفية."
                } else {
                    "Silent foreground indicator when background battery monitoring is enabled."
                }
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun createNotification(title: String, text: String): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_lock_idle_charging)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "ampere_pulse_telemetry_channel_v2"
        const val NOTIFICATION_ID = 1001
        @Volatile
        var isServiceRunning: Boolean = false
            private set

        fun startService(context: Context) {
            try {
                val appContext = context.applicationContext
                val enabled = SettingsPreferencesManager(appContext).loadThemeConfig().backgroundServiceEnabled
                if (!enabled) return

                val intent = Intent(appContext, TelemetryForegroundService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appContext.startForegroundService(intent)
                } else {
                    appContext.startService(intent)
                }
            } catch (_: Exception) {
                // Safeguard against ForegroundServiceStartNotAllowedException on Android 12+
            }
        }

        fun stopService(context: Context) {
            try {
                val appContext = context.applicationContext
                val intent = Intent(appContext, TelemetryForegroundService::class.java)
                appContext.stopService(intent)
            } catch (_: Exception) {}
        }
    }
}
