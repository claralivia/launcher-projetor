package dev.claralivia.projector.apps

import android.app.Activity
import android.graphics.drawable.Drawable

/** One card on the home screen: an installed app or a shortcut (HDMI, Bluetooth, ...). */
data class Tile(
    /** Package name for apps, "shortcut:<name>" for shortcuts. Stable across reloads. */
    val id: String,
    val label: String,
    /** Wide artwork (320x180) that TV apps provide; null for phone-style apps. */
    val banner: Drawable?,
    val icon: Drawable?,
    /** Set for installed apps only: those can be favorited and opened in app info. */
    val packageName: String? = null,
    val launch: (Activity) -> Unit,
) {
    val isApp: Boolean get() = packageName != null
}
