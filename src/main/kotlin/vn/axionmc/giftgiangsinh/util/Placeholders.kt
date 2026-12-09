package vn.axionmc.giftgiangsinh.util

import org.bukkit.OfflinePlayer

object Placeholders {
    fun apply(input: String, player: OfflinePlayer): String {
        val displayName = (player as? org.bukkit.entity.Player)?.name ?: player.name ?: "Unknown"
        return input
            .replace("%player%", player.name ?: "Unknown")
            .replace("%uuid%", player.uniqueId.toString())
            .replace("%displayname%", displayName)
    }

    fun apply(input: String, vararg pairs: Pair<String, String>): String {
        var result = input
        for ((key, value) in pairs) {
            result = result.replace(key, value)
        }
        return result
    }
}
