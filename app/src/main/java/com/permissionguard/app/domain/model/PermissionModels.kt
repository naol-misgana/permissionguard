package com.permissionguard.app.domain.model

/**
 * Understandable permission categories defined in SRS §5 (FR-04).
 */
enum class PermissionCategory(val displayName: String) {
    CAMERA("Camera"),
    MICROPHONE("Microphone"),
    LOCATION("Location"),
    CONTACTS("Contacts"),
    CALL_LOGS("Call Logs"),
    SMS("SMS & Messages"),
    CALENDAR("Calendar"),
    PHOTOS_MEDIA("Photos & Media"),
    FILES("Files & Storage"),
    NEARBY_DEVICES("Nearby Devices"),
    SPECIAL_ACCESS("Special Access"),
    OTHER("Other")
}

enum class PermissionSensitivity {
    HIGH,
    MODERATE,
    STANDARD
}

data class PermissionDescriptor(
    val androidName: String,
    val shortTitle: String,
    val category: PermissionCategory,
    val sensitivity: PermissionSensitivity,
    val plainExplanation: String,
    val typicalUseCases: String
)

data class DeclaredPermission(
    val androidName: String,
    val isGranted: Boolean?, // null if Android does not expose grant state for this permission
    val descriptor: PermissionDescriptor?
)

enum class SpecialAccessType(val displayName: String, val explanation: String) {
    ACCESSIBILITY(
        displayName = "Accessibility Service",
        explanation = "Can observe screen content and interact with apps on your behalf. Only grant to trusted assistive or automation tools."
    ),
    NOTIFICATION_LISTENER(
        displayName = "Notification Access",
        explanation = "Can read incoming notifications, including message previews and verification codes."
    ),
    USAGE_ACCESS(
        displayName = "Usage Access",
        explanation = "Can see which apps you use and how often."
    ),
    OVERLAY(
        displayName = "Display Over Other Apps",
        explanation = "Can draw windows on top of other apps."
    ),
    INSTALL_UNKNOWN_APPS(
        displayName = "Install Unknown Apps",
        explanation = "Can prompt to install APK packages outside of an app store."
    )
}

data class SpecialAccessState(
    val type: SpecialAccessType,
    val isGranted: Boolean? // null if unavailable without user/system visibility
)
