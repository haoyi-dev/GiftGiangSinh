package vn.axionmc.giftgiangsinh.integration

import org.bukkit.inventory.ItemStack

interface ItemProvider {
    val key: String
    fun isAvailable(): Boolean
    fun build(id: String, amount: Int): ItemStack?
}
