package com.example.utils

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Safely opens official broadcaster apps (if installed) or official HTTPS websites / Play Store listings.
 * Never requests extra permissions and never uses hardcoded unauthorized links.
 */
object OfficialLinks {

    fun openOfficialAppOrStore(context: Context, packageName: String, fallbackWebUrl: String? = null) {
        val launchIntent = runCatching {
            context.packageManager.getLaunchIntentForPackage(packageName)
        }.getOrNull()

        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(launchIntent) }
            return
        }

        val storeUri = Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
        val webIntent = Intent(Intent.ACTION_VIEW, storeUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val opened = runCatching {
            context.startActivity(webIntent)
            true
        }.getOrDefault(false)

        if (!opened && !fallbackWebUrl.isNullOrBlank()) {
            openOfficialWebsite(context, fallbackWebUrl)
        }
    }

    fun openOfficialWebsite(context: Context, url: String) {
        if (!url.startsWith("https://", ignoreCase = true)) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
