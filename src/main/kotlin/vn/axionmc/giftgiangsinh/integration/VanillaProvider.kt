package vn.axionmc.giftgiangsinh.integration

import org.bukkit.Material
import org.bukkit.inventory.ItemStack

class VanillaProvider : ItemProvider {

    override val key: String = "vanilla"

    override fun isAvailable(): Boolean = true

    override fun build(id: String, amount: Int): ItemStack? {
        val material = Material.matchMaterial(id) ?: return null
        return ItemStack(material, amount.coerceAtLeast(1))
    }
}
