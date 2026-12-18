package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Volt User",
    val email: String? = null,
    val avatarInitials: String = "VU",
    val photoUrl: String? = null,
    val accountTier: String = "Pulse Pioneer",
    val authProvider: String = "google",
    val preferredLanguage: String = "ar",
    val darkMode: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BatteryLogDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val statTag: String = "",
    val eventType: String = "SYSTEM",
    val percentage: Long = 0L,
    val voltageMv: Long = 0L,
    val currentMa: Long = 0L,
    val temperatureC: Double = 25.0,
    val timestampFormatted: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CableTestDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val cableGrade: String = "TIER A",
    val resistanceMilliOhms: Long = 0L,
    val measuredCurrentMa: Long = 0L,
    val protocolLabel: String = "Standard USB",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class BatteryLogEventType {
    CHARGE,
    HEALTH,
    THERMAL,
    CABLE,
    CALIBRATION,
    SYSTEM;

    companion object {
        fun fromRaw(raw: String?): BatteryLogEventType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

fun buildAvatarInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    val raw = when {
        parts.isEmpty() -> "VC"
        parts.size == 1 -> parts[0].take(2)
        else -> "${parts[0].first()}${parts[1].first()}"
    }
    return raw.uppercase().take(4).ifBlank { "VC" }
}
