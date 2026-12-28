package dev.claralivia.projector.apps

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo

/** Reads the installed apps and turns them into cards. */
class AppRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    fun installedApps(): List<Tile> {
        val byPackage = LinkedHashMap<String, Pair<ResolveInfo, String>>()
        // TV entries first: the leanback activity is the one built for the remote control
        for (category in listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)) {
            val query = Intent(Intent.ACTION_MAIN).addCategory(category)
            for (info in packageManager.queryIntentActivities(query, 0)) {
                byPackage.putIfAbsent(info.activityInfo.packageName, info to category)
            }
        }
        return byPackage
            .filterKeys { it != context.packageName && it !in HIDDEN }
            .values
            .map { (info, category) -> toTile(info, category) }
            .sortedBy { it.label.lowercase() }
    }

    private fun toTile(info: ResolveInfo, category: String): Tile {
        val activity = info.activityInfo
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(category)
            .setComponent(ComponentName(activity.packageName, activity.name))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return Tile(
            id = activity.packageName,
            label = info.loadLabel(packageManager).toString().trim(),
            banner = activity.loadBanner(packageManager) ?: activity.applicationInfo.loadBanner(packageManager),
            icon = info.loadIcon(packageManager),
            packageName = activity.packageName,
            launch = { it.startActivity(intent) },
        )
    }

    private companion object {
        /** Stock launcher and system screens that the shortcut row already covers. */
        val HIDDEN = setOf(
            "com.htc.htclauncherhighenglishd08",
            "com.droidlogic.appinstall",
            "com.htc.htcsettings",
            "com.android.tv.settings",
        )
    }
}
