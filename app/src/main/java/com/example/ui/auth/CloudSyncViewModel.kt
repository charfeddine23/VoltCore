package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CableDiagnosticResult
import com.example.data.SessionLog
import com.example.data.firebase.BatteryLogDoc
import com.example.data.firebase.CableTestDoc
import com.example.data.firebase.CloudUiState
import com.example.data.firebase.UserProfileDoc
import com.example.data.firebase.VoltCoreFirestoreRepository
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Keyed per authenticated Firebase UID via `viewModel(key = uid, factory = ...)`.
 * Never instantiated while unauthenticated or in local Guest Mode.
 */
class CloudSyncViewModel(
    private val repository: VoltCoreFirestoreRepository
) : ViewModel() {

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    val profileState: StateFlow<CloudUiState<UserProfileDoc?>> = repository.observeUserProfile()
        .map<UserProfileDoc?, CloudUiState<UserProfileDoc?>> { CloudUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(CloudUiState.Error(rootError.message ?: "Failed to load cloud profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudUiState.Loading
        )

    val batteryLogsState: StateFlow<CloudUiState<List<BatteryLogDoc>>> = repository.observeBatteryLogs()
        .map<List<BatteryLogDoc>, CloudUiState<List<BatteryLogDoc>>> { CloudUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(CloudUiState.Error(rootError.message ?: "Failed to observe battery logs"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudUiState.Loading
        )

    val cableTestsState: StateFlow<CloudUiState<List<CableTestDoc>>> = repository.observeCableTests()
        .map<List<CableTestDoc>, CloudUiState<List<CableTestDoc>>> { CloudUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(CloudUiState.Error(rootError.message ?: "Failed to observe cable tests"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudUiState.Loading
        )

    fun upsertProfile(user: FirebaseUser, preferredLanguage: String, darkMode: Boolean) {
        viewModelScope.launch {
            repository.upsertProfileOnSignIn(
                user = user,
                preferredLanguage = preferredLanguage,
                darkMode = darkMode
            ).onFailure { err ->
                _syncMessage.value = err.localizedMessage
            }
        }
    }

    fun updateDisplayName(newName: String) {
        viewModelScope.launch {
            repository.updateDisplayName(newName).onFailure { err ->
                _syncMessage.value = err.localizedMessage
            }
        }
    }

    fun syncPreferences(preferredLanguage: String, darkMode: Boolean) {
        viewModelScope.launch {
            repository.updatePreferences(preferredLanguage, darkMode)
        }
    }

    fun saveBatterySnapshot(
        log: SessionLog,
        percentage: Int,
        voltageMv: Int,
        currentMa: Int,
        temperatureC: Float
    ) {
        viewModelScope.launch {
            repository.saveBatteryLog(
                log = log,
                percentage = percentage,
                voltageMv = voltageMv,
                currentMa = currentMa,
                temperatureC = temperatureC
            ).onSuccess {
                _syncMessage.value = null
            }.onFailure { err ->
                _syncMessage.value = err.localizedMessage
            }
        }
    }

    fun saveCableTest(result: CableDiagnosticResult) {
        viewModelScope.launch {
            repository.saveCableTest(result).onFailure { err ->
                _syncMessage.value = err.localizedMessage
            }
        }
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }
}
