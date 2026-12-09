package vn.axionmc.giftgiangsinh.integration

import org.bukkit.Bukkit
import org.bukkit.inventory.ItemStack

class MMOItemsProvider : ItemProvider {

    override val key: String = "mmoitems"

    override fun isAvailable(): Boolean = Bukkit.getPluginManager().getPlugin("MMOItems") != null

    override fun build(id: String, amount: Int): ItemStack? {
        if (!isAvailable()) {
            return null
        }
        val parts = id.split(":", limit = 2)
        if (parts.size != 2) {
            return null
        }
        val typeName = parts[0].uppercase()
        val itemId = parts[1]
        return try {
            val type = net.Indyuce.mmoitems.MMOItems.plugin.getTypes().get(typeName) ?: return null
            val template = net.Indyuce.mmoitems.MMOItems.plugin.getTemplates().getTemplate(type, itemId) ?: return null
            val item = template.newBuilder().build()
            item.setAmount(amount.coerceAtLeast(1))
            item
        } catch (ex: Throwable) {
            null
        }
    }
}
