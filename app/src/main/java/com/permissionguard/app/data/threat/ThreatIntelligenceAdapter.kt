package com.permissionguard.app.data.threat

import com.permissionguard.app.domain.model.ThreatMatch

sealed class ThreatLookupResult {
    data class Success(val match: ThreatMatch) : ThreatLookupResult()
    data class Unavailable(val reason: String) : ThreatLookupResult()
}

/**
 * Threat intelligence adapter (SRS §8, FR-09, FR-10, NFR-01, NFR-02).
 * Only sends minimized identifiers (package name or SHA-256 hash), never APK files or personal data.
 */
interface ThreatIntelligenceAdapter {
    val providerName: String
    suspend fun lookup(packageName: String, apkSha256: String?): ThreatLookupResult
}

/**
 * Local offline-safe stub adapter for the Phase 1-3 local-only MVP.
 * When threat lookups are enabled without a configured provider, it explicitly returns
 * Unavailable so the app never falsely claims a clean threat check (FR-18, NFR-05).
 */
class StubThreatIntelligenceAdapter : ThreatIntelligenceAdapter {
    override val providerName: String = "No external provider configured"

    override suspend fun lookup(packageName: String, apkSha256: String?): ThreatLookupResult {
        return ThreatLookupResult.Unavailable(
            reason = "No threat-intelligence provider is configured in this local-only MVP build."
        )
    }
}
