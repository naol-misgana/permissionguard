package com.permissionguard.app.data.device

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/**
 * Provides user-controlled navigation to Android Settings (FR-13).
 * PermissionGuard never revokes permissions or uninstalls apps automatically (SRS §1.4).
 */
object AndroidSettingsNavigator {

    fun openAppDetailsSettings(context: Context, packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openPlayStoreAppListing(context: Context, packageName: String) {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            // Fallback silently if no browser/Play Store handles the URL
        }
    }
}
