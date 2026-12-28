package dev.claralivia.projector.home

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import dev.claralivia.projector.R
import dev.claralivia.projector.apps.Tile
import dev.claralivia.projector.system.ProjectionLight

/** The cards that are not apps: HDMI input, projection light, Bluetooth, Wi-Fi and settings. */
class Shortcuts(
    private val context: Context,
    private val light: ProjectionLight,
    private val onLightChanged: () -> Unit,
) {
    fun tiles(): List<Tile> = listOfNotNull(
        hdmi(),
        lightSwitch(),
        settingsScreen("bluetooth", R.string.shortcut_bluetooth, R.drawable.ic_bluetooth, Settings.ACTION_BLUETOOTH_SETTINGS),
        settingsScreen("wifi", R.string.shortcut_wifi, R.drawable.ic_wifi, Settings.ACTION_WIFI_SETTINGS),
        projectionSettings(),
        settingsScreen("settings", R.string.shortcut_settings, R.drawable.ic_settings, Settings.ACTION_SETTINGS),
        tile("about", context.getString(R.string.shortcut_about), R.drawable.ic_info) { AboutDialog.show(it) },
    )

    /** The firmware may declare more inputs than the projector has ports; the first one is the real port. */
    private fun hdmi(): Tile? {
        val inputs = context.getSystemService(TvInputManager::class.java)?.tvInputList.orEmpty()
        val input = inputs.filter { it.type == TvInputInfo.TYPE_HDMI }.minByOrNull { it.id } ?: return null
        val uri = TvContract.buildChannelUriForPassthroughInput(input.id)
        return tile("hdmi", context.getString(R.string.shortcut_hdmi), R.drawable.ic_hdmi) {
            it.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    private fun lightSwitch(): Tile {
        val label = context.getString(R.string.shortcut_light, context.getString(light.mode.label))
        return tile("light", label, R.drawable.ic_tune) { activity ->
            val next = light.mode.next()
            light.select(next) { succeeded ->
                val message = if (succeeded) {
                    activity.getString(R.string.light_changed, activity.getString(next.label), activity.getString(next.hint))
                } else {
                    activity.getString(R.string.light_failed)
                }
                Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
            }
            onLightChanged()
        }
    }

    /** Keystone, focus and projection mode live in a screen of the manufacturer, when there is one. */
    private fun projectionSettings(): Tile? {
        val intent = Intent().setComponent(VENDOR_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (context.packageManager.resolveActivity(intent, 0) == null) return null
        return tile("projection", context.getString(R.string.shortcut_projection), R.drawable.ic_tune) {
            it.startActivity(intent)
        }
    }

    private fun settingsScreen(name: String, label: Int, @DrawableRes icon: Int, action: String) =
        tile(name, context.getString(label), icon) {
            it.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }

    private fun tile(name: String, label: String, @DrawableRes icon: Int, launch: (Activity) -> Unit) = Tile(
        id = "shortcut:$name",
        label = label,
        banner = null,
        icon = ContextCompat.getDrawable(context, icon),
        launch = launch,
    )

    private companion object {
        val VENDOR_SETTINGS = ComponentName("com.htc.htcsettings", "com.htc.activity.HomeActivity")
    }
}
