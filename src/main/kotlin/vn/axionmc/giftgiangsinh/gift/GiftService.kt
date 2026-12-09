package vn.axionmc.giftgiangsinh.gift

import org.bukkit.Bukkit
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.java.JavaPlugin
import vn.axionmc.giftgiangsinh.config.ConfigManager
import vn.axionmc.giftgiangsinh.database.ClaimRepository
import vn.axionmc.giftgiangsinh.economy.EconomyService
import vn.axionmc.giftgiangsinh.model.RewardSet
import vn.axionmc.giftgiangsinh.scheduler.SchedulerUtil
import vn.axionmc.giftgiangsinh.util.ColorUtil
import vn.axionmc.giftgiangsinh.util.ItemBuilder
import vn.axionmc.giftgiangsinh.util.Placeholders
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

class GiftService(
    private val plugin: JavaPlugin,
    private val config: ConfigManager,
    private val repository: ClaimRepository,
    private val economyService: EconomyService,
    private val itemBuilder: ItemBuilder,
) {

    fun buildRewardItems(reward: RewardSet): List<ItemStack> {
        return reward.items.mapNotNull { itemBuilder.build(it) }
    }

    fun claim(player: Player): CompletableFuture<ClaimResult> {
        if (!config.isEnabled()) {
            return CompletableFuture.completedFuture(ClaimResult.DISABLED)
        }

        val uuid = player.uniqueId
        val existing = repository.getCached(uuid)
        if (config.oneTimeOnly() && existing != null && existing.status.name == "CLAIMED") {
            return CompletableFuture.completedFuture(ClaimResult.ALREADY_CLAIMED)
        }
        if (!config.oneTimeOnly() && existing != null && existing.status.name == "CLAIMED") {
            val cooldownMillis = config.cooldownSeconds() * 1000L
            val elapsed = System.currentTimeMillis() - existing.claimedAt
            if (elapsed < cooldownMillis) {
                return CompletableFuture.completedFuture(ClaimResult.COOLDOWN)
            }
        }

        val future = CompletableFuture<ClaimResult>()

        repository.reserve(uuid, player.name).whenComplete { reserved, error ->
            if (error != null || !reserved) {
                future.complete(ClaimResult.ALREADY_CLAIMED)
                return@whenComplete
            }

            SchedulerUtil.runForPlayer(plugin, player, {
                val result = performGive(player)
                if (result == ClaimResult.SUCCESS) {
                    val nextClaimAt = System.currentTimeMillis() + config.cooldownSeconds() * 1000L
                    repository.finalizeClaim(uuid, player.name, nextClaimAt)
                } else {
                    repository.markFailed(uuid, player.name)
                }
                future.complete(result)
            }, {
                repository.markFailed(uuid, player.name)
                future.complete(ClaimResult.PLAYER_OFFLINE)
            })
        }

        return future.orTimeout(10, TimeUnit.SECONDS).exceptionally { ClaimResult.FAILED }
    }

    private fun performGive(player: Player): ClaimResult {
        val reward = config.reward
        val items = buildRewardItems(reward)

        if (config.checkInventory()) {
            val freeSlots = player.inventory.storageContents.count { it == null }
            if (freeSlots < items.size && !config.dropOverflow()) {
                return ClaimResult.INVENTORY_FULL
            }
        }

        for (item in items) {
            val leftover = player.inventory.addItem(item)
            if (leftover.isNotEmpty() && config.dropOverflow()) {
                for (extra in leftover.values) {
                    player.world.dropItemNaturally(player.location, extra)
                }
            }
        }

        if (reward.economy.enabled) {
            val ok = economyService.deposit(player, reward.economy.amount)
            if (!ok && economyService.isAvailable()) {
                plugin.logger.warning(
                    Placeholders.apply(config.message("economy-failed"), "%player%" to player.name)
                )
            }
        }

        SchedulerUtil.runGlobal(plugin) {
            for (commandTemplate in reward.commands) {
                val command = Placeholders.apply(commandTemplate, player)
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command)
            }
        }

        if (reward.title.enabled) {
            player.showTitle(
                net.kyori.adventure.title.Title.title(
                    ColorUtil.colorize(reward.title.title),
                    ColorUtil.colorize(reward.title.subtitle),
                    net.kyori.adventure.title.Title.Times.times(
                        java.time.Duration.ofMillis(reward.title.fadeIn * 50L),
                        java.time.Duration.ofMillis(reward.title.stay * 50L),
                        java.time.Duration.ofMillis(reward.title.fadeOut * 50L),
                    )
                )
            )
        }

        if (reward.sound.enabled) {
            val sound = runCatching { Sound.valueOf(reward.sound.name) }.getOrNull()
            if (sound != null) {
                player.playSound(player.location, sound, reward.sound.volume, reward.sound.pitch)
            }
        }

        player.sendMessage(ColorUtil.colorize("${config.prefix()} ${config.message("success")}"))

        if (reward.broadcast.enabled) {
            val message = Placeholders.apply(reward.broadcast.message, player)
            Bukkit.getOnlinePlayers().forEach { it.sendMessage(ColorUtil.colorize(message)) }
        }

        return ClaimResult.SUCCESS
    }
}
