package vn.axionmc.giftgiangsinh.util

import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import vn.axionmc.giftgiangsinh.integration.ItemProviderRegistry
import vn.axionmc.giftgiangsinh.model.RewardItem

class ItemBuilder(private val registry: ItemProviderRegistry) {

    fun build(definition: RewardItem): ItemStack? {
        if (definition.provider != "vanilla") {
            val provider = registry.get(definition.provider) ?: return null
            return provider.build(definition.providerId, definition.amount)
        }

        val provider = registry.get("vanilla") ?: return null
        val stack = provider.build(definition.material, definition.amount) ?: return null
        val meta = stack.itemMeta ?: return stack

        if (definition.displayName.isNotBlank()) {
            meta.displayName(ColorUtil.colorize(definition.displayName))
        }
        if (definition.lore.isNotEmpty()) {
            meta.lore(ColorUtil.colorizeList(definition.lore))
        }
        for ((enchantName, level) in definition.enchantments) {
            val enchant = Enchantment.getByKey(NamespacedKey.minecraft(enchantName.lowercase())) ?: continue
            meta.addEnchant(enchant, level, true)
        }
        if (definition.unbreakable) {
            meta.isUnbreakable = true
        }
        if (definition.customModelData != null) {
            meta.setCustomModelData(definition.customModelData)
        }
        if (definition.glow && definition.enchantments.isEmpty()) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true)
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS)
        }
        if (definition.hideAttributes) {
            meta.addItemFlags(*ItemFlag.entries.toTypedArray())
        }
        stack.itemMeta = meta
        return stack
    }
}
