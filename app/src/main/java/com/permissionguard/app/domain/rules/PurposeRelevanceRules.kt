package com.permissionguard.app.domain.rules

import com.permissionguard.app.domain.model.AppRecord
import com.permissionguard.app.domain.model.ApparentAppPurpose
import com.permissionguard.app.domain.model.AssessmentFinding
import com.permissionguard.app.domain.model.EvidenceConfidence
import com.permissionguard.app.domain.model.PermissionCategory

/**
 * Evaluates whether requested or granted sensitive permissions appear relevant
 * to an app's apparent purpose (FR-06).
 *
 * Flags are strictly review items—never proof of maliciousness (SRS §1.2, §4).
 */
object PurposeRelevanceRules {

    fun inferPurpose(appName: String, packageName: String): ApparentAppPurpose {
        val normalized = "$appName $packageName".lowercase()
        return when {
            "calc" in normalized -> ApparentAppPurpose.CALCULATOR
            "flashlight" in normalized || "torch" in normalized -> ApparentAppPurpose.FLASHLIGHT
            "camera" in normalized || "photo" in normalized -> ApparentAppPurpose.CAMERA_PHOTO
            "sms" in normalized || "message" in normalized || "chat" in normalized -> ApparentAppPurpose.MESSAGING
            "map" in normalized || "nav" in normalized -> ApparentAppPurpose.NAVIGATION_MAPS
            "bank" in normalized || "pay" in normalized || "wallet" in normalized -> ApparentAppPurpose.FINANCE
            else -> ApparentAppPurpose.GENERAL
        }
    }

    fun evaluate(app: AppRecord, nowMs: Long): List<AssessmentFinding> {
        val findings = mutableListOf<AssessmentFinding>()

        val unexpectedForSimpleUtility = setOf(
            PermissionCategory.CONTACTS,
            PermissionCategory.CALL_LOGS,
            PermissionCategory.SMS,
            PermissionCategory.LOCATION,
            PermissionCategory.MICROPHONE
        )

        if (app.apparentPurpose == ApparentAppPurpose.CALCULATOR ||
            app.apparentPurpose == ApparentAppPurpose.FLASHLIGHT
        ) {
            app.declaredPermissions.forEach { perm ->
                val descriptor = perm.descriptor ?: return@forEach
                if (descriptor.category in unexpectedForSimpleUtility) {
                    val grantStateText = when (perm.isGranted) {
                        true -> "is granted"
                        false -> "is requested (not currently granted)"
                        null -> "is declared"
                    }
                    findings.add(
                        AssessmentFinding(
                            title = "Unusual ${descriptor.shortTitle} access for ${app.apparentPurpose.label}",
                            reason = "This app $grantStateText ${descriptor.shortTitle}, which appears unrelated to basic ${app.apparentPurpose.label.lowercase()} functionality.",
                            evidenceSource = "Local permission & purpose rule (app name/package heuristic)",
                            confidence = EvidenceConfidence.MODERATE,
                            recommendedAction = "Review the permission in Android Settings. Revoke it if the app does not need it.",
                            checkedAtMs = nowMs,
                            relatedPermission = perm.androidName
                        )
                    )
                }
            }
        }

        // Check powerful special-access permissions if granted
        app.specialAccessStates.filter { it.isGranted == true }.forEach { special ->
            findings.add(
                AssessmentFinding(
                    title = "Special access enabled: ${special.type.displayName}",
                    reason = special.type.explanation,
                    evidenceSource = "Android special-access state",
                    confidence = EvidenceConfidence.HIGH,
                    recommendedAction = "Verify you intentionally enabled ${special.type.displayName} for this app in Android Settings.",
                    checkedAtMs = nowMs
                )
            )
        }

        return findings
    }
}
