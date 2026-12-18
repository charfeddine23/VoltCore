package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppLanguage
import com.example.data.firebase.CloudUiState
import com.example.data.firebase.VoltCoreAuthManager
import com.example.data.firebase.VoltCoreFirestoreRepository
import com.example.service.TelemetryForegroundService
import com.example.ui.AmperePulseApp
import com.example.ui.AmperePulseViewModel
import com.example.ui.auth.AuthFlowScreen
import com.example.ui.auth.CloudSyncViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    private val viewModel: AmperePulseViewModel by viewModels()

    private val inAppUpdateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        viewModel.onUpdateFlowResult(result.resultCode)
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permission result handled gracefully; alerts and foreground notifications respect OS state */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.attachUpdateLauncher(inAppUpdateLauncher)
        requestNotificationPermissionIfNeeded()

        setContent {
            val themeConfig by viewModel.themeConfig.collectAsStateWithLifecycle()
            val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
            LaunchedEffect(themeConfig.target120FpsMode) {
                applyDisplayRefreshRatePreference(enableHighRefresh = themeConfig.target120FpsMode)
            }

            val scope = rememberCoroutineScope()
            val credentialManager = remember(this) { CredentialManager.create(this) }
            var currentUser by remember { mutableStateOf(runCatching { Firebase.auth.currentUser }.getOrNull()) }
            var guestSession by remember { mutableStateOf(VoltCoreAuthManager.loadGuestSession(this)) }

            DisposableEffect(Unit) {
                val listener = FirebaseAuth.AuthStateListener { auth ->
                    val signedIn = auth.currentUser
                    if (signedIn != null) {
                        VoltCoreAuthManager.clearGuestSession(this@MainActivity)
                        guestSession = VoltCoreAuthManager.GuestSession()
                    }
                    currentUser = signedIn
                }
                runCatching { Firebase.auth.addAuthStateListener(listener) }
                onDispose {
                    runCatching { Firebase.auth.removeAuthStateListener(listener) }
                }
            }

            LaunchedEffect(Unit) {
                if (currentUser == null && !guestSession.active) {
                    VoltCoreAuthManager.attemptAutoSignIn(
                        context = this@MainActivity,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = { user ->
                            guestSession = VoltCoreAuthManager.GuestSession()
                            currentUser = user
                        },
                        onUnauthenticated = { /* Stay on Welcome/AuthFlowScreen */ }
                    )
                }
            }

            val authAccent = when {
                themeConfig.isSimpleMode -> {
                    if (themeConfig.isDarkMode) androidx.compose.ui.graphics.Color(0xFF7B8FA6)
                    else androidx.compose.ui.graphics.Color(0xFF475569)
                }
                telemetry.temperatureC >= 42f -> androidx.compose.ui.graphics.Color(0xFFFF3D00)
                telemetry.temperatureC >= 39.5f -> androidx.compose.ui.graphics.Color(0xFFFF9100)
                telemetry.temperatureC <= 34f -> androidx.compose.ui.graphics.Color(0xFF00B0FF)
                else -> telemetry.livingState.neonPrimary
            }

            when {
                currentUser != null -> {
                    val user = currentUser!!
                    val uid = user.uid
                    key(uid) {
                        val cloudRepository = remember(uid) {
                            runCatching { VoltCoreFirestoreRepository(applicationContext) }.getOrNull()
                        }
                        val cloudVm: CloudSyncViewModel? = if (cloudRepository != null) {
                            viewModel(
                                key = uid,
                                factory = viewModelFactory {
                                    initializer {
                                        CloudSyncViewModel(cloudRepository)
                                    }
                                }
                            )
                        } else {
                            null
                        }

                        if (cloudVm != null) {
                            val profileState by cloudVm.profileState.collectAsStateWithLifecycle()

                            LaunchedEffect(uid) {
                                cloudVm.upsertProfile(
                                    user = user,
                                    preferredLanguage = themeConfig.appLanguage.code,
                                    darkMode = themeConfig.isDarkMode
                                )
                            }

                            LaunchedEffect(profileState) {
                                val loaded = (profileState as? CloudUiState.Success)?.data
                                if (loaded != null && loaded.displayName.isNotBlank()) {
                                    viewModel.updateOwnerName(loaded.displayName)
                                }
                            }
                        }

                        AmperePulseApp(
                            viewModel = viewModel,
                            cloudUserEmail = user.email,
                            isGuestMode = false,
                            onUpdateCloudOwnerName = { newName ->
                                cloudVm?.updateDisplayName(newName)
                            },
                            onSignOutRequested = {
                                VoltCoreAuthManager.signOut(
                                    context = this@MainActivity,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = {
                                        guestSession = VoltCoreAuthManager.GuestSession()
                                        currentUser = null
                                    }
                                )
                            }
                        )
                    }
                }

                guestSession.active -> {
                    LaunchedEffect(guestSession.username) {
                        viewModel.updateOwnerName(guestSession.username)
                    }
                    AmperePulseApp(
                        viewModel = viewModel,
                        cloudUserEmail = null,
                        isGuestMode = true,
                        onUpdateCloudOwnerName = { newName ->
                            guestSession = VoltCoreAuthManager.saveGuestSession(this@MainActivity, newName)
                        },
                        onSignOutRequested = {
                            VoltCoreAuthManager.clearGuestSession(this@MainActivity)
                            guestSession = VoltCoreAuthManager.GuestSession()
                        }
                    )
                }

                else -> {
                    com.example.ui.theme.MyApplicationTheme(
                        isDarkMode = themeConfig.isDarkMode,
                        accentColor = authAccent,
                        graphicsMode = themeConfig.graphicsMode,
                        appLanguage = themeConfig.appLanguage,
                        themeConfig = themeConfig
                    ) {
                        AuthFlowScreen(
                            isDarkMode = themeConfig.isDarkMode,
                            isArabic = themeConfig.appLanguage.isArabic,
                            telemetry = telemetry,
                            themeConfig = themeConfig,
                            activeAccent = authAccent,
                            onToggleDarkMode = {
                                viewModel.updateThemeConfig(themeConfig.copy(isDarkMode = !themeConfig.isDarkMode))
                            },
                            onToggleLanguage = {
                                val nextLang = if (themeConfig.appLanguage.isArabic) {
                                    AppLanguage.ENGLISH
                                } else {
                                    AppLanguage.ARABIC
                                }
                                viewModel.updateThemeConfig(themeConfig.copy(appLanguage = nextLang))
                            },
                            onGoogleAuthSuccess = { user ->
                                guestSession = VoltCoreAuthManager.GuestSession()
                                currentUser = user
                            },
                            onEnterGuestMode = { username ->
                                guestSession = VoltCoreAuthManager.saveGuestSession(this@MainActivity, username)
                                viewModel.updateOwnerName(username)
                            }
                        )
                    }
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val config = viewModel.themeConfig.value
            val needsNotifications = config.backgroundServiceEnabled ||
                config.alertOn80Percent ||
                config.alertOnHighTemp
            if (needsNotifications &&
                androidx.core.content.ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun applyDisplayRefreshRatePreference(enableHighRefresh: Boolean) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            runCatching {
                val supportedModes = display?.supportedModes ?: emptyArray()
                val chosenMode = if (enableHighRefresh) {
                    supportedModes.maxByOrNull { it.refreshRate }?.takeIf { it.refreshRate >= 90f }
                } else {
                    supportedModes.firstOrNull { it.refreshRate in 58f..62f }
                        ?: supportedModes.minByOrNull { it.refreshRate }
                }
                if (chosenMode != null && window.attributes.preferredDisplayModeId != chosenMode.modeId) {
                    window.attributes = window.attributes.apply {
                        preferredDisplayModeId = chosenMode.modeId
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.setAppInForeground(true)
        val bgEnabled = viewModel.themeConfig.value.backgroundServiceEnabled
        if (bgEnabled) {
            TelemetryForegroundService.startService(applicationContext)
        } else {
            TelemetryForegroundService.stopService(applicationContext)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeUpdateCheck()
        viewModel.refreshAppBatteryUsage(force = false)
    }

    override fun onStop() {
        super.onStop()
        viewModel.setAppInForeground(false)
    }
}
