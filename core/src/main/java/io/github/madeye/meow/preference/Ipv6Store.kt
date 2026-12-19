package io.github.madeye.meow.preference

import io.github.madeye.meow.Core
import java.io.File
import java.io.IOException

/**
 * Whether the VPN should carry IPv6. A missing or unreadable file means off,
 * which is the default.
 *
 * The UI process writes it and `:vpn` reads it on each start. SharedPreferences
 * loads its file once per process and never re-reads it, and `:vpn` stays
 * alive across reconnects, so a later start would keep seeing the first
 * value. A one-line file is read fresh every time, same as [RouteModeStore].
 */
class Ipv6Store(private val file: File) {

    fun load(): Boolean =
        try {
            file.readText().trim() == ENABLED
        } catch (_: IOException) {
            false
        }

    fun save(enabled: Boolean) {
        // Write-then-rename so a concurrent load never sees a torn value.
        val tmp = File(file.path + ".tmp")
        tmp.writeText(if (enabled) ENABLED else DISABLED)
        if (!tmp.renameTo(file)) throw IOException("cannot replace $file")
    }

    companion object {
        private const val ENABLED = "1"
        private const val DISABLED = "0"

        val default: Ipv6Store by lazy {
            Ipv6Store(File(Core.deviceStorage.noBackupFilesDir, "ipv6_enabled"))
        }
    }
}
