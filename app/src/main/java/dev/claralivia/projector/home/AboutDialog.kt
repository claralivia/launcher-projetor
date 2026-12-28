package dev.claralivia.projector.home

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.media.MediaDrm
import android.os.Build
import android.widget.Toast
import dev.claralivia.projector.R
import dev.claralivia.projector.system.AdbFirewall
import java.util.UUID

/** Hardware facts that explain what streaming apps can do on this projector. */
object AboutDialog {

    private const val DEBUG_MINUTES = 15
    private val WIDEVINE = UUID.fromString("edef8ba9-79d6-4ace-a3c8-27dcd51d21ed")

    fun show(activity: Activity) {
        val memory = ActivityManager.MemoryInfo()
        activity.getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
        val level = widevineLevel()
        val meaning = when (level) {
            "L1" -> R.string.about_drm_l1
            "L3" -> R.string.about_drm_l3
            else -> R.string.about_drm_unknown
        }
        val message = activity.getString(
            R.string.about_message,
            Build.MODEL,
            Build.VERSION.RELEASE,
            Build.VERSION.SDK_INT,
            memory.availMem / MEGABYTE,
            memory.totalMem / MEGABYTE,
            level ?: activity.getString(R.string.about_unknown),
            activity.getString(meaning),
        )

        AlertDialog.Builder(activity, R.style.Dialog_Projector)
            .setTitle(R.string.shortcut_about)
            .setMessage(message)
            .setPositiveButton(android.R.string.ok, null)
            .setNeutralButton(activity.getString(R.string.about_open_debugging, DEBUG_MINUTES)) { _, _ ->
                openDebugging(activity)
            }
            .show()
    }

    private fun openDebugging(activity: Activity) {
        AdbFirewall.openTemporarily(activity, DEBUG_MINUTES) { succeeded ->
            val message = if (succeeded) {
                activity.getString(R.string.debugging_opened, DEBUG_MINUTES)
            } else {
                activity.getString(R.string.debugging_failed)
            }
            Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun widevineLevel(): String? = runCatching {
        val drm = MediaDrm(WIDEVINE)
        try {
            drm.getPropertyString("securityLevel")
        } finally {
            drm.close()
        }
    }.getOrNull()

    private const val MEGABYTE = 1024L * 1024L
}
