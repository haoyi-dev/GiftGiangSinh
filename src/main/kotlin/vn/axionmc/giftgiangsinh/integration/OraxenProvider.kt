package vn.axionmc.giftgiangsinh.integration

import org.bukkit.Bukkit
import org.bukkit.inventory.ItemStack

class OraxenProvider : ItemProvider {

    override val key: String = "oraxen"

    override fun isAvailable(): Boolean = Bukkit.getPluginManager().getPlugin("Oraxen") != null

    override fun build(id: String, amount: Int): ItemStack? {
        if (!isAvailable()) {
            return null
        }
        return try {
            val builder = io.th0rgal.oraxen.api.OraxenItems.getItemById(id) ?: return null
            val item = builder.build()
            item.amount = amount.coerceAtLeast(1)
            item
        } catch (ex: Throwable) {
            null
        }
    }
}
