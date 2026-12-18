package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.CableDiagnosticResult
import com.example.data.SessionLog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Authenticated Firestore repository strictly bound to the named database ID in
 * `R.string.firestore_database_id` and scoped under `/users/{uid}`.
 */
class VoltCoreFirestoreRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    /** Creates or updates the signed-in user's profile doc without overwriting immutable createdAt. */
    suspend fun upsertProfileOnSignIn(
        user: FirebaseUser,
        preferredLanguage: String,
        darkMode: Boolean
    ): Result<Unit> {
        val uid = user.uid
        if (uid.isBlank()) return Result.failure(IllegalArgumentException("Blank user UID"))
        val docRef = db.collection("users").document(uid)
        val safeName = (user.displayName ?: user.email?.substringBefore("@") ?: "Volt User")
            .trim()
            .take(60)
            .ifBlank { "Volt User" }
        val safeInitials = buildAvatarInitials(safeName)
        val safeLang = if (preferredLanguage.equals("en", ignoreCase = true)) "en" else "ar"
        val safeEmail = user.email?.trim()?.take(160)?.takeIf { it.isNotBlank() }
        val safePhoto = user.photoUrl?.toString()?.take(500)?.takeIf { it.isNotBlank() }

        return try {
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val createMap = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "avatarInitials" to safeInitials,
                    "photoUrl" to safePhoto,
                    "accountTier" to "Pulse Pioneer",
                    "authProvider" to "google",
                    "preferredLanguage" to safeLang,
                    "darkMode" to darkMode,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            } else {
                val updateMap = mapOf(
                    "email" to safeEmail,
                    "photoUrl" to safePhoto,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updateMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    /** Real-time observation of the authenticated user's profile document. */
    fun observeUserProfile(): Flow<UserProfileDoc?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfileDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    /** Updates display name and avatar initials on the owner's profile document. */
    suspend fun updateDisplayName(newName: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val sanitized = newName.trim().take(60)
            require(sanitized.isNotEmpty()) { "Display name must not be empty." }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "displayName" to sanitized,
                    "avatarInitials" to buildAvatarInitials(sanitized),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    /** Syncs Light/Dark and language preferences to the user's cloud profile. */
    suspend fun updatePreferences(preferredLanguage: String, darkMode: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val safeLang = if (preferredLanguage.equals("en", ignoreCase = true)) "en" else "ar"
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "preferredLanguage" to safeLang,
                    "darkMode" to darkMode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    /** Real-time observation of battery session logs scoped under /users/{uid}/battery_logs. */
    fun observeBatteryLogs(limitCount: Long = 30L): Flow<List<BatteryLogDoc>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/battery_logs"
        emitAll(
            db.collection("users").document(uid).collection("battery_logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limitCount)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BatteryLogDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /** Saves a validated battery telemetry log snapshot to Firestore. */
    suspend fun saveBatteryLog(
        log: SessionLog,
        percentage: Int,
        voltageMv: Int,
        currentMa: Int,
        temperatureC: Float
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/battery_logs"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("battery_logs").document()
            docPath = docRef.path
            val eventType = BatteryLogEventType.fromRaw(log.type).name
            val payload = mapOf(
                "userId" to uid,
                "title" to log.title.trim().take(120).ifBlank { "Telemetry Snapshot" },
                "description" to log.description.trim().take(400),
                "statTag" to log.statTag.trim().take(60),
                "eventType" to eventType,
                "percentage" to percentage.coerceIn(0, 100),
                "voltageMv" to voltageMv.coerceIn(0, 25000),
                "currentMa" to currentMa.coerceIn(-25000, 25000),
                "temperatureC" to temperatureC.toDouble().coerceIn(-40.0, 120.0),
                "timestampFormatted" to log.timestampFormatted.trim().take(60).ifBlank { "Now" },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBatteryLog(logId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/battery_logs/$logId"
        return try {
            val uid = requireUserId()
            require(logId.isNotBlank()) { "Log ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("battery_logs").document(logId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    /** Real-time observation of saved Cable DNA diagnostic results. */
    fun observeCableTests(limitCount: Long = 20L): Flow<List<CableTestDoc>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/cable_tests"
        emitAll(
            db.collection("users").document(uid).collection("cable_tests")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limitCount)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CableTestDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /** Saves a validated Cable DNA diagnostic test record. */
    suspend fun saveCableTest(result: CableDiagnosticResult): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cable_tests"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("cable_tests").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "cableGrade" to result.tier.grade.trim().take(40).ifBlank { "TIER A" },
                "resistanceMilliOhms" to result.resistanceMilliOhms.coerceIn(0, 10000),
                "measuredCurrentMa" to result.measuredCurrentMa.coerceIn(0, 25000),
                "protocolLabel" to result.chargingPhase.trim().take(80).ifBlank { "Standard USB" },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
