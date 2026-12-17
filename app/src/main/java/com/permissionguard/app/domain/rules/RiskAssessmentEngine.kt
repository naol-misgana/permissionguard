package com.permissionguard.app.domain.rules

import com.permissionguard.app.domain.model.AppRecord
import com.permissionguard.app.domain.model.AssessmentFinding
import com.permissionguard.app.domain.model.EvidenceConfidence
import com.permissionguard.app.domain.model.RiskAssessment
import com.permissionguard.app.domain.model.RiskClassification
import com.permissionguard.app.domain.model.ThreatLookupStatus
import com.permissionguard.app.domain.model.ThreatMatch

/**
 * Assigns the 4-state RiskClassification defined in SRS §4.
 *
 * Rules:
 * - A confirmed high/moderate threat match -> KNOWN_THREAT
 * - Failed/unavailable threat lookup when enabled -> UNKNOWN_INSUFFICIENT_DATA (never clean!)
 * - Local purpose-relevance or special-access findings -> NEEDS_REVIEW
 * - Otherwise -> NO_KNOWN_THREATS_DETECTED (with explicit disclaimer)
 */
class RiskAssessmentEngine {

    fun assess(
        app: AppRecord,
        threatMatch: ThreatMatch?,
        threatLookupStatus: ThreatLookupStatus,
        nowMs: Long = System.currentTimeMillis()
    ): RiskAssessment {
        val findings = mutableListOf<AssessmentFinding>()
        val checksCompleted = mutableListOf("Local permission inventory", "Purpose relevance rules")

        // 1. Evaluate threat-intelligence signal if present (FR-09, FR-10)
        if (threatLookupStatus == ThreatLookupStatus.COMPLETED && threatMatch != null) {
            checksCompleted.add("Threat intelligence (${threatMatch.sourceName})")
            if (threatMatch.isThreat &&
                (threatMatch.confidence == EvidenceConfidence.HIGH || threatMatch.confidence == EvidenceConfidence.MODERATE)
            ) {
                findings.add(
                    AssessmentFinding(
                        title = "Threat intelligence match (${threatMatch.matchType})",
                        reason = threatMatch.details,
                        evidenceSource = threatMatch.sourceName,
                        confidence = threatMatch.confidence,
                        recommendedAction = "Review this app carefully and consider uninstalling it via Android Settings.",
                        checkedAtMs = threatMatch.checkedAtMs
                    )
                )
            }
        }

        // 2. Evaluate local purpose-relevance & special-access rules (FR-06)
        findings.addAll(PurposeRelevanceRules.evaluate(app, nowMs))

        // 3. Determine 4-state classification (SRS §4, FR-07, FR-18)
        val hasConfirmedThreat = threatLookupStatus == ThreatLookupStatus.COMPLETED &&
            threatMatch?.isThreat == true &&
            (threatMatch.confidence == EvidenceConfidence.HIGH || threatMatch.confidence == EvidenceConfidence.MODERATE)

        val classification = when {
            hasConfirmedThreat -> RiskClassification.KNOWN_THREAT
            threatLookupStatus == ThreatLookupStatus.UNAVAILABLE_OR_FAILED -> {
                findings.add(
                    AssessmentFinding(
                        title = "Threat lookup unavailable",
                        reason = "External threat intelligence could not be reached. Local permission checks ran, but threat status is unknown.",
                        evidenceSource = "Threat intelligence adapter",
                        confidence = EvidenceConfidence.UNAVAILABLE,
                        recommendedAction = "Retry the security check when connected, or review permissions locally.",
                        checkedAtMs = nowMs
                    )
                )
                RiskClassification.UNKNOWN_INSUFFICIENT_DATA
            }
            app.declaredPermissions.isEmpty() && !app.isSystemApp -> {
                // Edge case: if Android did not expose permissions at all
                RiskClassification.NO_KNOWN_THREATS_DETECTED
            }
            findings.isNotEmpty() -> RiskClassification.NEEDS_REVIEW
            else -> RiskClassification.NO_KNOWN_THREATS_DETECTED
        }

        return RiskAssessment(
            packageName = app.packageName,
            classification = classification,
            findings = findings,
            checksCompleted = checksCompleted,
            threatLookupStatus = threatLookupStatus,
            evaluatedAtMs = nowMs
        )
    }
}
