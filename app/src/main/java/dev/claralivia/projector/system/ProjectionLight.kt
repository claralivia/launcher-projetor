package dev.claralivia.projector.system

import android.content.Context
import androidx.annotation.StringRes
import androidx.core.content.edit
import dev.claralivia.projector.R

/**
 * Presets of the LED that lights the projection. Android's brightness setting doesn't reach it, so it
 * is written to a root-only file. The LED is the main heat source: dimmer means cooler and quieter.
 */
enum class LightMode(@StringRes val label: Int, @StringRes val hint: Int, val level: Int) {
    ECONOMY(R.string.light_economy, R.string.light_economy_hint, 110),
    BALANCED(R.string.light_balanced, R.string.light_balanced_hint, 180),
    MAXIMUM(R.string.light_maximum, R.string.light_maximum_hint, 254);

    fun next(): LightMode = entries[(ordinal + 1) % entries.size]
}

/** Remembers the chosen mode and applies it to the LED. */
class ProjectionLight(private val context: Context) {

    private val preferences = context.getSharedPreferences("light", Context.MODE_PRIVATE)

    val mode: LightMode
        get() = LightMode.entries.firstOrNull { it.name == preferences.getString(KEY, null) } ?: LightMode.MAXIMUM

    fun select(mode: LightMode, onDone: (Boolean) -> Unit = {}) {
        preferences.edit { putString(KEY, mode.name) }
        RootShell.run(context, "echo ${mode.level} > $LED_FILE", onDone)
    }

    /** The LED goes back to full power on every boot. */
    fun restore() = select(mode)

    private companion object {
        const val KEY = "mode"
        const val LED_FILE = "/sys/class/backlight/aml-bl/brightness"
    }
}
