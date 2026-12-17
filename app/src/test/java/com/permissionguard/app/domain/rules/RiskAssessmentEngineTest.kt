package com.permissionguard.app.domain.rules

import android.Manifest
import com.permissionguard.app.domain.model.AppRecord
import com.permissionguard.app.domain.model.ApparentAppPurpose
import com.permissionguard.app.domain.model.DeclaredPermission
import com.permissionguard.app.domain.model.EvidenceConfidence
import com.permissionguard.app.domain.model.RiskClassification
import com.permissionguard.app.domain.model.ThreatLookupStatus
import com.permissionguard.app.domain.model.ThreatMatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RiskAssessmentEngineTest {

    private val engine = RiskAssessmentEngine()

    @Test
    fun `appendix A example calculator requesting contacts is flagged Needs review`() {
        val calcApp = AppRecord(
            packageName = "com.example.calculator",
            appName = "Example Calculator",
            versionName = "1.0",
            versionCode = 1,
            installerPackageName = "com.android.vending",
            installerDisplayName = "Google Play Store",
            isSystemApp = false,
            lastUpdateTimeMs = 1_700_000_000_000L,
            declaredPermissions = listOf(
                DeclaredPermission(
                    androidName = Manifest.permission.READ_CONTACTS,
                    isGranted = true,
                    descriptor = PermissionCatalog.describe(Manifest.permission.READ_CONTACTS)
                )
            ),
            apparentPurpose = ApparentAppPurpose.CALCULATOR
        )

        val result = engine.assess(
            app = calcApp,
            threatMatch = null,
            threatLookupStatus = ThreatLookupStatus.DISABLED_BY_USER,
            nowMs = 1_700_000_100_000L
        )

        assertEquals(RiskClassification.NEEDS_REVIEW, result.classification)
        assertTrue(result.findings.isNotEmpty())
    }

    @Test
    fun `unavailable threat lookup returns Unknown instead of clean`() {
        val cleanApp = AppRecord(
            packageName = "com.example.notes",
            appName = "Simple Notes",
            versionName = "1.0",
            versionCode = 1,
            installerPackageName = "com.android.vending",
            installerDisplayName = "Google Play Store",
            isSystemApp = false,
            lastUpdateTimeMs = 1_700_000_000_000L,
            declaredPermissions = emptyList(),
            apparentPurpose = ApparentAppPurpose.GENERAL
        )

        val result = engine.assess(
            app = cleanApp,
            threatMatch = null,
            threatLookupStatus = ThreatLookupStatus.UNAVAILABLE_OR_FAILED,
            nowMs = 1_700_000_100_000L
        )

        assertEquals(RiskClassification.UNKNOWN_INSUFFICIENT_DATA, result.classification)
    }

    @Test
    fun `confirmed high-confidence threat match returns Known threat`() {
        val app = AppRecord(
            packageName = "com.example.bad",
            appName = "Suspicious Utility",
            versionName = "1.0",
            versionCode = 1,
            installerPackageName = null,
            installerDisplayName = "Unknown",
            isSystemApp = false,
            lastUpdateTimeMs = 1_700_000_000_000L,
            declaredPermissions = emptyList()
        )
        val match = ThreatMatch(
            isThreat = true,
            sourceName = "TrustedThreatFeed",
            matchType = "SHA-256 hash",
            confidence = EvidenceConfidence.HIGH,
            details = "Exact APK hash matched a known malware record.",
            checkedAtMs = 1_700_000_100_000L
        )

        val result = engine.assess(
            app = app,
            threatMatch = match,
            threatLookupStatus = ThreatLookupStatus.COMPLETED,
            nowMs = 1_700_000_100_000L
        )

        assertEquals(RiskClassification.KNOWN_THREAT, result.classification)
    }

    @Test
    fun `app with no findings and disabled lookup returns No known threats detected`() {
        val app = AppRecord(
            packageName = "com.example.notes",
            appName = "Simple Notes",
            versionName = "1.0",
            versionCode = 1,
            installerPackageName = "com.android.vending",
            installerDisplayName = "Google Play Store",
            isSystemApp = false,
            lastUpdateTimeMs = 1_700_000_000_000L,
            declaredPermissions = emptyList()
        )

        val result = engine.assess(
            app = app,
            threatMatch = null,
            threatLookupStatus = ThreatLookupStatus.DISABLED_BY_USER,
            nowMs = 1_700_000_100_000L
        )

        assertEquals(RiskClassification.NO_KNOWN_THREATS_DETECTED, result.classification)
    }
}
