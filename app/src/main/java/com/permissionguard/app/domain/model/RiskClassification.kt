package com.permissionguard.app.domain.model

/**
 * Four-state Risk Classification Model defined in SRS §4.
 * The UI must never use the word "safe" as a definitive verdict.
 */
enum class RiskClassification(
    val displayLabel: String,
    val summaryDescription: String
) {
    NO_KNOWN_THREATS_DETECTED(
        displayLabel = "No known threats detected",
        summaryDescription = "No matching threat evidence was found in the checked sources, and no major concern was identified by local rules. This is not a safety guarantee."
    ),
    NEEDS_REVIEW(
        displayLabel = "Needs review",
        summaryDescription = "One or more permissions, access settings, or app details appear unusual or deserve your attention. This is a relevance warning, not proof of malware."
    ),
    KNOWN_THREAT(
        displayLabel = "Known threat",
        summaryDescription = "A trusted threat-intelligence source reported a strong match for this app or its cryptographic fingerprint."
    ),
    UNKNOWN_INSUFFICIENT_DATA(
        displayLabel = "Unknown / insufficient data",
        summaryDescription = "The app could not be assessed reliably, or a required data source or check was unavailable. This does not imply safety."
    )
}

enum class EvidenceConfidence(val label: String) {
    HIGH("High"),
    MODERATE("Moderate"),
    LOW("Low / Contextual"),
    UNAVAILABLE("Unavailable")
}
