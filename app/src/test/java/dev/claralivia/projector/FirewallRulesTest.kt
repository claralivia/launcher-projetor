package dev.claralivia.projector

import dev.claralivia.projector.system.FirewallRules
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FirewallRulesTest {

    @Test
    fun alwaysKeepsTheProjectorAndDropsTheRest() {
        val script = FirewallRules("").close()
        assertTrue("-A projector_adb -i lo -j RETURN" in script)
        assertTrue("-A projector_adb -j DROP" in script)
        assertFalse("--mac-source" in script)
    }

    @Test
    fun letsTheAllowedComputerIn() {
        assertTrue("--mac-source 00:11:22:aa:BB:cc -j RETURN" in FirewallRules("00:11:22:aa:BB:cc").close())
    }

    @Test
    fun ignoresAValueThatIsNotAMacAddress() {
        assertFalse("reboot" in FirewallRules("00:11:22:33:44:55; reboot").close())
    }

    @Test
    fun closesAgainAfterTheRequestedTime() {
        val script = FirewallRules("").openFor(minutes = 15)
        assertTrue("sleep 900" in script)
        assertTrue("-j DROP" in script)
    }
}
