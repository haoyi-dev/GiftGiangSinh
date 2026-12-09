package vn.axionmc.giftgiangsinh.integration

import org.bukkit.Bukkit
import org.bukkit.inventory.ItemStack

class ItemsAdderProvider : ItemProvider {

    override val key: String = "itemsadder"

    override fun isAvailable(): Boolean = Bukkit.getPluginManager().getPlugin("ItemsAdder") != null

    override fun build(id: String, amount: Int): ItemStack? {
        if (!isAvailable()) {
            return null
        }
        return try {
            val custom = dev.lone.itemsadder.api.CustomStack.getInstance(id) ?: return null
            val item = custom.itemStack
            item.amount = amount.coerceAtLeast(1)
            item
        } catch (ex: Throwable) {
            null
        }
    }
}
