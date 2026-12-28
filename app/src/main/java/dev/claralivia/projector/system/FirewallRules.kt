package dev.claralivia.projector.system

/** Builds the iptables commands that decide who can reach the root ADB port. */
class FirewallRules(allowedMac: String) {

    /** Anything that is not a MAC address is ignored: it would end up inside a root shell. */
    private val mac = allowedMac.takeIf { MAC.matches(it) }

    /** Closes the port to the network, except for the projector itself and the allowed computer. */
    fun close(): String = TOOLS.joinToString(" ; ") { tool ->
        val hook = "INPUT -p tcp --dport $PORT -j $CHAIN"
        "$tool -N $CHAIN 2>/dev/null ; ${fill(tool)} && { $tool -C $hook 2>/dev/null || $tool -I $hook ; }"
    }

    /** Opens the port to the whole network, then closes it again after [minutes]. */
    fun openFor(minutes: Int): String {
        val open = TOOLS.joinToString(" ; ") { "$it -F $CHAIN" }
        val restore = TOOLS.joinToString(" ; ") { fill(it) }
        return "$open ; nohup sh -c 'sleep ${minutes * 60} ; $restore' >/dev/null 2>&1 &"
    }

    private fun fill(tool: String): String = buildList {
        add("$tool -F $CHAIN")
        add("$tool -A $CHAIN -i lo -j RETURN")
        if (mac != null) add("$tool -A $CHAIN -m mac --mac-source $mac -j RETURN")
        add("$tool -A $CHAIN -j DROP")
    }.joinToString(" && ")

    private companion object {
        const val CHAIN = "projector_adb"
        const val PORT = 5555
        val TOOLS = listOf("iptables", "ip6tables")
        val MAC = Regex("([0-9a-fA-F]{2}:){5}[0-9a-fA-F]{2}")
    }
}
