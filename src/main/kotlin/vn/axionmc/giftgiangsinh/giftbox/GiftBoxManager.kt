package vn.axionmc.giftgiangsinh.giftbox

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.bukkit.plugin.java.JavaPlugin
import vn.axionmc.giftgiangsinh.config.ConfigManager
import vn.axionmc.giftgiangsinh.economy.EconomyService
import vn.axionmc.giftgiangsinh.model.GiftBoxDefinition
import vn.axionmc.giftgiangsinh.scheduler.SchedulerUtil
import vn.axionmc.giftgiangsinh.util.ColorUtil
import vn.axionmc.giftgiangsinh.util.ItemBuilder
import vn.axionmc.giftgiangsinh.util.Placeholders
import kotlin.random.Random

class GiftBoxManager(
    private val plugin: JavaPlugin,
    private val config: ConfigManager,
    private val itemBuilder: ItemBuilder,
    private val economyService: EconomyService,
) {

    private val boxKey = NamespacedKey(plugin, "giftgiangsinh_box")

    fun createBoxItem(boxId: String): ItemStack? {
        val definition = config.boxes[boxId] ?: return null
        val stack = ItemStack(Material.CHEST, 1)
        val meta = stack.itemMeta ?: return null
        meta.displayName(ColorUtil.colorize(definition.displayName))
        if (definition.lore.isNotEmpty()) {
            meta.lore(ColorUtil.colorizeList(definition.lore))
        }
        meta.persistentDataContainer.set(boxKey, PersistentDataType.STRING, boxId)
        stack.itemMeta = meta
        return stack
    }

    fun boxIdOf(stack: ItemStack?): String? {
        val meta = stack?.itemMeta ?: return null
        return meta.persistentDataContainer.get(boxKey, PersistentDataType.STRING)
    }

    fun open(player: Player, boxId: String) {
        val definition = config.boxes[boxId] ?: return

        val rewards = mutableListOf<ItemStack>()
        definition.guaranteedItems.forEach { itemDefinition ->
            itemBuilder.build(itemDefinition)?.let { rewards.add(it) }
        }

        val totalWeight = definition.pool.sumOf { it.weight }
        if (totalWeight > 0.0 && definition.pool.isNotEmpty()) {
            repeat(definition.picks.coerceAtLeast(0)) {
                val roll = Random.nextDouble() * totalWeight
                var cumulative = 0.0
                for (entry in definition.pool) {
                    cumulative += entry.weight
                    if (roll <= cumulative) {
                        itemBuilder.build(entry.item)?.let { rewards.add(it) }
                        break
                    }
                }
            }
        }

        rewards.forEach { item ->
            val leftover = player.inventory.addItem(item)
            leftover.values.forEach { extra -> player.world.dropItemNaturally(player.location, extra) }
        }

        if (definition.economy.enabled) {
            economyService.deposit(player, definition.economy.amount)
        }

        SchedulerUtil.runGlobal(plugin) {
            definition.commands.forEach { template ->
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), Placeholders.apply(template, player))
            }
        }

        if (definition.title.enabled) {
            player.showTitle(
                net.kyori.adventure.title.Title.title(
                    ColorUtil.colorize(definition.title.title),
                    ColorUtil.colorize(definition.title.subtitle),
                    net.kyori.adventure.title.Title.Times.times(
                        java.time.Duration.ofMillis(definition.title.fadeIn * 50L),
                        java.time.Duration.ofMillis(definition.title.stay * 50L),
                        java.time.Duration.ofMillis(definition.title.fadeOut * 50L),
                    )
                )
            )
        }

        if (definition.sound.enabled) {
            val sound = runCatching { org.bukkit.Sound.valueOf(definition.sound.name) }.getOrNull()
            if (sound != null) {
                player.playSound(player.location, sound, definition.sound.volume, definition.sound.pitch)
            }
        }

        if (definition.broadcast.enabled) {
            val message = Placeholders.apply(definition.broadcast.message, player)
            Bukkit.getOnlinePlayers().forEach { it.sendMessage(ColorUtil.colorize(message)) }
        }
    }
}
