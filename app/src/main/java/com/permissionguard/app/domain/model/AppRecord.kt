package com.permissionguard.app.domain.model

enum class ApparentAppPurpose(val label: String) {
    CALCULATOR("Calculator"),
    FLASHLIGHT("Flashlight / Utility"),
    CAMERA_PHOTO("Camera / Photo"),
    MESSAGING("Messaging / Social"),
    NAVIGATION_MAPS("Maps / Navigation"),
    FINANCE("Finance / Banking"),
    SYSTEM_OR_STORE("System / Store"),
    GENERAL("General / Unclassified")
}

data class AppRecord(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val versionCode: Long,
    val installerPackageName: String?,
    val installerDisplayName: String,
    val isSystemApp: Boolean,
    val lastUpdateTimeMs: Long,
    val declaredPermissions: List<DeclaredPermission>,
    val specialAccessStates: List<SpecialAccessState> = emptyList(),
    val apkSha256: String? = null,
    val apparentPurpose: ApparentAppPurpose = ApparentAppPurpose.GENERAL
) {
    val grantedPermissionsCount: Int
        get() = declaredPermissions.count { it.isGranted == true }

    val sensitivePermissionsCount: Int
        get() = declaredPermissions.count {
            it.descriptor?.sensitivity == PermissionSensitivity.HIGH
        }
}
