package com.permissionguard.app.data.device

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.permissionguard.app.domain.model.AppRecord
import com.permissionguard.app.domain.model.DeclaredPermission
import com.permissionguard.app.domain.rules.PermissionCatalog
import com.permissionguard.app.domain.rules.PurposeRelevanceRules
import java.io.File
import java.security.MessageDigest

data class DeviceScanOutput(
    val apps: List<AppRecord>,
    val visibilityNote: String
)

/**
 * Device data layer (SRS §8).
 * Uses supported Android PackageManager APIs to query visible packages,
 * declared permissions, and accessible grant states.
 */
class DevicePackageDataSource(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    fun loadInstalledApps(includeSystemApps: Boolean): DeviceScanOutput {
        val packages = getInstalledPackagesCompat()
        val records = packages.mapNotNull { pkgInfo ->
            val appInfo = pkgInfo.applicationInfo ?: return@mapNotNull null
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (!includeSystemApps && isSystem) return@mapNotNull null

            val appName = packageManager.getApplicationLabel(appInfo).toString()
            val installerPkg = getInstallerPackageCompat(pkgInfo.packageName)
            val declaredPerms = extractDeclaredPermissions(pkgInfo)
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode.toLong()
            }

            AppRecord(
                packageName = pkgInfo.packageName,
                appName = appName,
                versionName = pkgInfo.versionName ?: "Unknown",
                versionCode = versionCode,
                installerPackageName = installerPkg,
                installerDisplayName = formatInstallerName(installerPkg),
                isSystemApp = isSystem,
                lastUpdateTimeMs = pkgInfo.lastUpdateTime,
                declaredPermissions = declaredPerms,
                apparentPurpose = PurposeRelevanceRules.inferPurpose(appName, pkgInfo.packageName)
            )
        }.sortedBy { it.appName.lowercase() }

        val visibilityNote = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            "Showing apps Android permits PermissionGuard to discover. Package visibility depends on Android 11+ rules and device manufacturer behavior."
        } else {
            "Showing installed packages reported by Android PackageManager."
        }

        return DeviceScanOutput(apps = records, visibilityNote = visibilityNote)
    }

    /**
     * Computes SHA-256 of the APK locally on-device for minimized threat-intelligence
     * hash lookups (SRS §7.3, NFR-01). Never uploads the APK file itself.
     */
    fun computeLocalApkSha256(packageName: String): String? {
        return try {
            val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getApplicationInfo(packageName, 0)
            }
            val apkFile = File(appInfo.sourceDir)
            if (!apkFile.canRead()) return null
            val digest = MessageDigest.getInstance("SHA-256")
            apkFile.inputStream().use { input ->
                val buffer = ByteArray(8192)
                var bytesRead = input.read(buffer)
                while (bytesRead != -1) {
                    digest.update(buffer, 0, bytesRead)
                    bytesRead = input.read(buffer)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            null
        }
    }

    private fun getInstalledPackagesCompat(): List<PackageInfo> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getInstalledPackages(
                PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        }
    }

    private fun getInstallerPackageCompat(packageName: String): String? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                packageManager.getInstallSourceInfo(packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                packageManager.getInstallerPackageName(packageName)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun extractDeclaredPermissions(pkgInfo: PackageInfo): List<DeclaredPermission> {
        val requested = pkgInfo.requestedPermissions ?: return emptyList()
        val flags = pkgInfo.requestedPermissionsFlags

        return requested.mapIndexed { index, permName ->
            val isGranted = if (flags != null && index < flags.size) {
                (flags[index] and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
            } else {
                null
            }
            DeclaredPermission(
                androidName = permName,
                isGranted = isGranted,
                descriptor = PermissionCatalog.describe(permName)
            )
        }
    }

    private fun formatInstallerName(installerPkg: String?): String = when (installerPkg) {
        null -> "Unknown / Sideloaded or System"
        "com.android.vending" -> "Google Play Store"
        "com.amazon.venezia" -> "Amazon Appstore"
        "com.sec.android.app.samsungapps" -> "Galaxy Store"
        "com.google.android.packageinstaller" -> "Package Installer (Manual APK)"
        else -> installerPkg
    }
}
