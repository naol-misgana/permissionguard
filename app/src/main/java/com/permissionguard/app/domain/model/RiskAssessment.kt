package com.permissionguard.app.domain.model

/**
 * Transparent assessment finding following SRS §5 (FR-08) and Appendix A.
 */
data class AssessmentFinding(
    val title: String,
    val reason: String,
    val evidenceSource: String,
    val confidence: EvidenceConfidence,
    val recommendedAction: String,
    val checkedAtMs: Long,
    val relatedPermission: String? = null
)

data class ThreatMatch(
    val isThreat: Boolean,
    val sourceName: String,
    val matchType: String, // e.g., "SHA-256 hash", "Package name"
    val confidence: EvidenceConfidence,
    val details: String,
    val checkedAtMs: Long
)

enum class ThreatLookupStatus {
    DISABLED_BY_USER,
    COMPLETED,
    UNAVAILABLE_OR_FAILED
}

data class RiskAssessment(
    val packageName: String,
    val classification: RiskClassification,
    val findings: List<AssessmentFinding>,
    val checksCompleted: List<String>,
    val threatLookupStatus: ThreatLookupStatus,
    val evaluatedAtMs: Long,
    val importantNote: String = "No known threat match does not prove that the application is safe."
)
