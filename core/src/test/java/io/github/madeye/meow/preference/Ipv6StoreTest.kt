package io.github.madeye.meow.preference

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class Ipv6StoreTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun storeFile(): File = File(tmp.root, "ipv6_enabled")

    @Test
    fun `nothing saved means ipv6 is off`() {
        assertFalse(Ipv6Store(storeFile()).load())
    }

    @Test
    fun `a save is visible to a separate instance`() {
        // Stands in for the UI process writing and `:vpn` reading.
        Ipv6Store(storeFile()).save(true)

        assertTrue(Ipv6Store(storeFile()).load())
    }

    @Test
    fun `turning it off replaces an earlier on`() {
        val store = Ipv6Store(storeFile())
        store.save(true)
        store.save(false)

        assertFalse(store.load())
        assertFalse(File(tmp.root, "ipv6_enabled.tmp").exists())
    }

    @Test
    fun `anything other than the enabled marker stays off`() {
        storeFile().writeText("yes")

        assertFalse(Ipv6Store(storeFile()).load())
    }
}
