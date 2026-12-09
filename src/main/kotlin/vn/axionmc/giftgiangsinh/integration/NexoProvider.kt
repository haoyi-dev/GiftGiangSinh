package vn.axionmc.giftgiangsinh.integration

import org.bukkit.Bukkit
import org.bukkit.inventory.ItemStack

class NexoProvider : ItemProvider {

    override val key: String = "nexo"

    override fun isAvailable(): Boolean = Bukkit.getPluginManager().getPlugin("Nexo") != null

    override fun build(id: String, amount: Int): ItemStack? {
        if (!isAvailable()) {
            return null
        }
        return try {
            val builder = com.nexomc.nexo.api.NexoItems.itemFromId(id) ?: return null
            val item = builder.build()
            item.amount = amount.coerceAtLeast(1)
            item
        } catch (ex: Throwable) {
            null
        }
    }
}
