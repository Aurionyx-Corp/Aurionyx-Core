package com.aurionyx.core.contract

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager

/** Read-only package/action discovery. This does not authenticate the target app. */
object AurionyxCapabilities {
    fun canHandle(
        context: Context,
        packageName: String,
        action: String,
        mimeType: String? = null
    ): Boolean {
        if (packageName.isBlank() || action.isBlank()) return false

        val intent = Intent(action).setPackage(packageName).apply {
            if (mimeType != null) setType(mimeType)
        }

        return try {
            context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY) != null
        } catch (_: RuntimeException) {
            false
        }
    }

    fun isLaPlayerInstalled(context: Context): Boolean =
        try {
            context.packageManager.getPackageInfo(AurionyxApps.LA_PLAYER_PACKAGE, 0)
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        } catch (_: RuntimeException) {
            false
        }
}
