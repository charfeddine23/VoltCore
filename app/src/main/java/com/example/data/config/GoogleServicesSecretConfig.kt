package com.example.data.config

import com.example.BuildConfig

/**
 * DO NOT DELETE: Protected Google Services configuration reader.
 *
 * Strictly reads Firebase/Google Services configuration from AI Studio Secrets
 * (injected at build time into [BuildConfig.GOOGLE_SERVICES_JSON] from the
 * `GOOGLE_SERVICES_JSON` secret or gitignored `.env` file).
 *
 * No API keys or secrets are hardcoded in source code.
 */
object GoogleServicesSecretConfig {

    const val PLACEHOLDER = "GOOGLE_SERVICES_JSON_PLACEHOLDER"

    data class ParsedConfig(
        val projectNumber: String,
        val projectId: String,
        val storageBucket: String,
        val mobileSdkAppId: String,
        val packageName: String,
        val apiKey: String,
        val androidOauthClientId: String,
        val webOauthClientId: String,
        val certificateHash: String
    )

    sealed class State {
        data class Ready(val config: ParsedConfig) : State()
        data object MissingSecret : State()
        data class InvalidJson(val reason: String) : State()
        data class PackageMismatch(val expected: String, val actual: String) : State()
    }

    /** Loads and validates the current build's `GOOGLE_SERVICES_JSON` secret. */
    fun loadCurrent(expectedPackageName: String = BuildConfig.APPLICATION_ID): State =
        parse(rawSecret = BuildConfig.GOOGLE_SERVICES_JSON, expectedPackageName = expectedPackageName)

    /** Returns `true` only when a valid secret matching this app's package ID is configured. */
    fun isConfigured(expectedPackageName: String = BuildConfig.APPLICATION_ID): Boolean =
        loadCurrent(expectedPackageName) is State.Ready

    /**
     * Parses either raw JSON or Base64-encoded JSON from [rawSecret] and enforces
     * package-name matching against [expectedPackageName].
     */
    fun parse(rawSecret: String, expectedPackageName: String): State {
        val trimmed = rawSecret.trim()
        if (trimmed.isEmpty() || trimmed == PLACEHOLDER) {
            return State.MissingSecret
        }

        val jsonText = if (trimmed.startsWith("{")) {
            trimmed
        } else {
            decodeBase64Utf8(trimmed)
                ?.trim()
                ?.takeIf { it.startsWith("{") }
                ?: return State.InvalidJson("Secret is neither valid JSON nor Base64-encoded JSON.")
        }

        val projectNumber = extractString(jsonText, "project_number")
        val projectId = extractString(jsonText, "project_id")
        val storageBucket = extractString(jsonText, "storage_bucket")
        val mobileSdkAppId = extractString(jsonText, "mobilesdk_app_id")
        val packageName = extractString(jsonText, "package_name")
        val apiKey = extractString(jsonText, "current_key")
        val certHash = extractString(jsonText, "certificate_hash")
        val oauthClients = extractOAuthClientsByType(jsonText)

        if (projectId.isBlank() || mobileSdkAppId.isBlank() || packageName.isBlank() || apiKey.isBlank()) {
            return State.InvalidJson("Missing required Firebase fields (project_id, mobilesdk_app_id, package_name, current_key).")
        }

        if (packageName != expectedPackageName) {
            return State.PackageMismatch(expected = expectedPackageName, actual = packageName)
        }

        return State.Ready(
            ParsedConfig(
                projectNumber = projectNumber,
                projectId = projectId,
                storageBucket = storageBucket,
                mobileSdkAppId = mobileSdkAppId,
                packageName = packageName,
                apiKey = apiKey,
                androidOauthClientId = oauthClients[1].orEmpty(),
                webOauthClientId = oauthClients[3].orEmpty(),
                certificateHash = certHash
            )
        )
    }

    private fun extractString(json: String, key: String): String {
        val regex = Regex(""""${Regex.escape(key)}"\s*:\s*"([^"]*)"""")
        return regex.find(json)?.groupValues?.get(1).orEmpty()
    }

    private fun extractOAuthClientsByType(json: String): Map<Int, String> {
        val map = mutableMapOf<Int, String>()
        val blockRegex = Regex(""""client_id"\s*:\s*"([^"]+)"\s*,\s*"client_type"\s*:\s*(\d+)""")
        blockRegex.findAll(json).forEach { match ->
            val clientId = match.groupValues[1]
            val type = match.groupValues[2].toIntOrNull()
            if (type != null && !map.containsKey(type)) {
                map[type] = clientId
            }
        }
        return map
    }

    /** Pure-Kotlin RFC 4648 Base64 decoder (works identically on minSdk 24 and JVM unit tests). */
    private fun decodeBase64Utf8(input: String): String? = runCatching {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        val cleaned = input.replace(Regex("""\s"""), "").trimEnd('=')
        if (cleaned.isEmpty()) return null
        val out = ArrayList<Byte>((cleaned.length * 3) / 4)
        var buffer = 0
        var bitsCollected = 0
        for (ch in cleaned) {
            val idx = alphabet.indexOf(ch)
            if (idx < 0) return null
            buffer = (buffer shl 6) or idx
            bitsCollected += 6
            if (bitsCollected >= 8) {
                bitsCollected -= 8
                out.add(((buffer shr bitsCollected) and 0xFF).toByte())
            }
        }
        out.toByteArray().toString(Charsets.UTF_8)
    }.getOrNull()
}
