package vn.axionmc.giftgiangsinh.economy

import net.milkbowl.vault.economy.Economy
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.plugin.java.JavaPlugin

class EconomyService(private val plugin: JavaPlugin) {

    private var economy: Economy? = null

    fun setup(): Boolean {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            economy = null
            return false
        }
        val provider = Bukkit.getServicesManager().getRegistration(Economy::class.java) ?: run {
            economy = null
            return false
        }
        economy = provider.provider
        return true
    }

    fun isAvailable(): Boolean = economy != null

    fun deposit(player: OfflinePlayer, amount: Double): Boolean {
        val service = economy ?: return false
        if (amount <= 0.0) {
            return true
        }
        return try {
            val response = service.depositPlayer(player, amount)
            response.transactionSuccess()
        } catch (ex: Exception) {
            false
        }
    }
}
