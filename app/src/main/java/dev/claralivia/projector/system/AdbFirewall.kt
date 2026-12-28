package dev.claralivia.projector.system

import android.content.Context
import dev.claralivia.projector.BuildConfig

/**
 * Keeps the root ADB port closed to the Wi-Fi network.
 *
 * adbd runs as root and accepts anyone, so any device on the network could take over the projector.
 * Only the projector itself and, optionally, one computer (matched by MAC, which survives DHCP
 * changing its IP) may connect. The rules vanish on reboot, so the launcher reapplies them on start.
 */
object AdbFirewall {

    private val rules = FirewallRules(BuildConfig.ADB_ALLOWED_MAC)

    fun apply(context: Context) = RootShell.run(context, rules.close())

    /** Escape hatch to manage the projector from another computer. */
    fun openTemporarily(context: Context, minutes: Int, onDone: (Boolean) -> Unit) =
        RootShell.run(context, rules.openFor(minutes), onDone)
}
