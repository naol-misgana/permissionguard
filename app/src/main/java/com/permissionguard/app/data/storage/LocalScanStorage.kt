package com.permissionguard.app.data.storage

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserPrivacySettings(
    val threatLookupEnabled: Boolean = false, // Opt-in by default (NFR-01)
    val saveScanHistory: Boolean = true,
    val includeSystemApps: Boolean = false,
    val alertsEnabled: Boolean = false
)

data class ScanHistoryEntry(
    val timestampMs: Long,
    val totalApps: Int,
    val needsReviewCount: Int,
    val knownThreatCount: Int,
    val unknownCount: Int
)

/**
 * Local-first storage for user settings and optional scan history (SRS §8, FR-15, FR-17).
 */
class LocalScanStorage(context: Context) {

    private val prefs = context.getSharedPreferences("permissionguard_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<UserPrivacySettings> = _settings.asStateFlow()

    private val _history = MutableStateFlow(readHistory())
    val history: StateFlow<List<ScanHistoryEntry>> = _history.asStateFlow()

    fun updateSettings(transform: (UserPrivacySettings) -> UserPrivacySettings) {
        val updated = transform(_settings.value)
        prefs.edit()
            .putBoolean(KEY_THREAT_LOOKUP, updated.threatLookupEnabled)
            .putBoolean(KEY_SAVE_HISTORY, updated.saveScanHistory)
            .putBoolean(KEY_INCLUDE_SYSTEM, updated.includeSystemApps)
            .putBoolean(KEY_ALERTS, updated.alertsEnabled)
            .apply()
        _settings.value = updated
    }

    fun recordScan(entry: ScanHistoryEntry) {
        if (!_settings.value.saveScanHistory) return
        val updated = (listOf(entry) + _history.value).take(20)
        val serialized = updated.joinToString(";") {
            "${it.timestampMs},${it.totalApps},${it.needsReviewCount},${it.knownThreatCount},${it.unknownCount}"
        }
        prefs.edit().putString(KEY_SCAN_HISTORY, serialized).apply()
        _history.value = updated
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_SCAN_HISTORY).apply()
        _history.value = emptyList()
    }

    private fun readSettings(): UserPrivacySettings = UserPrivacySettings(
        threatLookupEnabled = prefs.getBoolean(KEY_THREAT_LOOKUP, false),
        saveScanHistory = prefs.getBoolean(KEY_SAVE_HISTORY, true),
        includeSystemApps = prefs.getBoolean(KEY_INCLUDE_SYSTEM, false),
        alertsEnabled = prefs.getBoolean(KEY_ALERTS, false)
    )

    private fun readHistory(): List<ScanHistoryEntry> {
        val raw = prefs.getString(KEY_SCAN_HISTORY, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(";").mapNotNull { item ->
            val parts = item.split(",")
            if (parts.size != 5) return@mapNotNull null
            try {
                ScanHistoryEntry(
                    timestampMs = parts[0].toLong(),
                    totalApps = parts[1].toInt(),
                    needsReviewCount = parts[2].toInt(),
                    knownThreatCount = parts[3].toInt(),
                    unknownCount = parts[4].toInt()
                )
            } catch (_: NumberFormatException) {
                null
            }
        }
    }

    companion object {
        private const val KEY_THREAT_LOOKUP = "threat_lookup_enabled"
        private const val KEY_SAVE_HISTORY = "save_scan_history"
        private const val KEY_INCLUDE_SYSTEM = "include_system_apps"
        private const val KEY_ALERTS = "alerts_enabled"
        private const val KEY_SCAN_HISTORY = "scan_history_v1"
    }
}
