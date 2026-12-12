package vn.axionmc.giftgiangsinh.command

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player
import vn.axionmc.giftgiangsinh.GiftGiangSinh
import vn.axionmc.giftgiangsinh.gift.ClaimResult
import vn.axionmc.giftgiangsinh.util.ColorUtil
import vn.axionmc.giftgiangsinh.util.Placeholders
import java.util.Locale

class GiftCommand(private val plugin: GiftGiangSinh) : CommandExecutor, TabCompleter {

    private val subcommands = listOf(
        "help", "reload", "info", "version", "status", "give", "giveall",
        "reset", "resetall", "check", "preview", "test", "debug",
        "database", "stats", "top", "givebox", "listboxes", "providers",
    )

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (args.isEmpty()) {
            return handleClaim(sender)
        }

        when (args[0].lowercase(Locale.ROOT)) {
            "help" -> handleHelp(sender)
            "reload" -> handleReload(sender, args)
            "info" -> handleInfo(sender)
            "version" -> handleVersion(sender)
            "status" -> handleStatus(sender, args)
            "give" -> handleGive(sender, args)
            "giveall" -> handleGiveAll(sender)
            "reset" -> handleReset(sender, args)
            "resetall" -> handleResetAll(sender)
            "check" -> handleCheck(sender, args)
            "preview" -> handlePreview(sender, args)
            "test" -> handleTest(sender)
            "debug" -> handleDebug(sender)
            "database" -> handleDatabase(sender, args)
            "stats" -> handleStats(sender)
            "top" -> handleTop(sender)
            "givebox" -> handleGiveBox(sender, args)
            "listboxes" -> handleListBoxes(sender)
            "providers" -> handleProviders(sender)
            else -> send(sender, "invalid-usage", "%usage%" to "/ggs help")
        }
        return true
    }

    private fun handleClaim(sender: CommandSender): Boolean {
        if (sender !is Player) {
            send(sender, "console-only-player")
            return true
        }
        if (!sender.hasPermission("giftgiangsinh.claim")) {
            send(sender, "no-permission")
            return true
        }
        plugin.giftService.claim(sender).whenComplete { result, _ ->
            when (result) {
                ClaimResult.SUCCESS -> {}
                ClaimResult.ALREADY_CLAIMED -> send(sender, "already-claimed")
                ClaimResult.DISABLED -> send(sender, "disabled")
                ClaimResult.COOLDOWN -> send(sender, "cooldown", "%time%" to "0")
                ClaimResult.INVENTORY_FULL -> send(sender, "inventory-full")
                ClaimResult.PLAYER_OFFLINE, ClaimResult.FAILED -> send(sender, "disabled")
                ClaimResult.NO_PERMISSION -> send(sender, "no-permission")
                null -> send(sender, "disabled")
            }
        }
        return true
    }

    private fun handleHelp(sender: CommandSender) {
        send(sender, "help-header")
        sender.sendMessage(ColorUtil.colorize("&7/ggs &f- Nhận quà"))
        sender.sendMessage(ColorUtil.colorize("&7/ggs help &f- Xem hướng dẫn"))
        if (sender.hasPermission("giftgiangsinh.admin")) {
            sender.sendMessage(ColorUtil.colorize("&7/ggs reload [messages|rewards|settings]"))
            sender.sendMessage(ColorUtil.colorize("&7/ggs give <player>"))
            sender.sendMessage(ColorUtil.colorize("&7/ggs giveall"))
            sender.sendMessage(ColorUtil.colorize("&7/ggs reset <player>"))
            sender.sendMessage(ColorUtil.colorize("&7/ggs resetall"))
            sender.sendMessage(ColorUtil.colorize("&7/ggs check <player>"))
            sender.sendMessage(ColorUtil.colorize("&7/ggs preview [player]"))
            sender.sendMessage(ColorUtil.colorize("&7/ggs stats"))
            sender.sendMessage(ColorUtil.colorize("&7/ggs top"))
            sender.sendMessage(ColorUtil.colorize("&7/ggs debug"))
            sender.sendMessage(ColorUtil.colorize("&7/ggs database [backup|info]"))
            sender.sendMessage(ColorUtil.colorize("&7/ggs givebox <player> <boxId>"))
            sender.sendMessage(ColorUtil.colorize("&7/ggs listboxes"))
            sender.sendMessage(ColorUtil.colorize("&7/ggs providers"))
        }
    }

//    private fun handleHelp(sender: CommandSender) {
//        send(sender, "help-header")
//        sender.sendMessage(ColorUtil.colorize("&7/ggs &f- Nhận quà"))
//        sender.sendMessage(ColorUtil.colorize("&7/ggs help &f- Xem hướng dẫn"))
//        if (sender.hasPermission("giftgiangsinh.admin")) {
//            sender.sendMessage(ColorUtil.colorize("&7/ggs reload [messages|rewards|settings]"))
//            sender.sendMessage(ColorUtil.colorize("&7/ggs give <player>"))
//            sender.sendMessage(ColorUtil.colorize("&7/ggs giveall"))
//            sender.sendMessage(ColorUtil.colorize("&7/ggs reset <player>"))
//            sender.sendMessage(ColorUtil.colorize("&7/ggs resetall"))
//            sender.sendMessage(ColorUtil.colorize("&7/ggs check <player>"))
//            sender.sendMessage(ColorUtil.colorize("&7/ggs preview [player]"))
//            sender.sendMessage(ColorUtil.colorize("&7/ggs stats"))
//            sender.sendMessage(ColorUtil.colorize("&7/ggs top"))
//            sender.sendMessage(ColorUtil.colorize("&7/ggs debug"))
//            sender.sendMessage(ColorUtil.colorize("&7/ggs database [backup|info]"))
//            sender.sendMessage(ColorUtil.colorize("&7/ggs givebox <player> <boxId>"))
//            sender.sendMessage(ColorUtil.colorize("&7/ggs listboxes"))
//            sender.sendMessage(ColorUtil.colorize("&7/ggs providers"))
//        }
//    }

    private fun handleReload(sender: CommandSender, args: Array<out String>) {
        if (!requirePermission(sender, "giftgiangsinh.admin.reload")) return
        when (args.getOrNull(1)?.lowercase(Locale.ROOT)) {
            "messages" -> plugin.configManager.reloadMessages()
            "rewards" -> plugin.configManager.reloadRewards()
            "settings" -> plugin.configManager.reloadSettings()
            "boxes" -> plugin.configManager.reloadBoxes()
            else -> plugin.configManager.reloadAll()
        }
        send(sender, "reload-success")
    }

    private fun handleInfo(sender: CommandSender) {
        sender.sendMessage(ColorUtil.colorize("&c&lGiftGiangSinh &7v${plugin.description.version}"))
        sender.sendMessage(ColorUtil.colorize("&7Tác giả: ${plugin.description.authors.joinToString()}"))
        sender.sendMessage(ColorUtil.colorize("&7Vault: ${if (plugin.economyService.isAvailable()) "&aOK" else "&cKhông có"}"))
    }

    private fun handleVersion(sender: CommandSender) {
        sender.sendMessage(ColorUtil.colorize("&7GiftGiangSinh v${plugin.description.version}"))
    }

    private fun handleStatus(sender: CommandSender, args: Array<out String>) {
        if (args.size >= 2) {
            if (!requirePermission(sender, "giftgiangsinh.admin")) return
            val target = Bukkit.getOfflinePlayer(args[1])
            printClaimStatus(sender, target)
            return
        }
        sender.sendMessage(ColorUtil.colorize("&7Enabled: ${plugin.configManager.isEnabled()}"))
        sender.sendMessage(ColorUtil.colorize("&7Debug: ${plugin.configManager.isDebug()}"))
        sender.sendMessage(ColorUtil.colorize("&7Vault: ${plugin.economyService.isAvailable()}"))
    }

    private fun printClaimStatus(sender: CommandSender, target: OfflinePlayer) {
        val record = plugin.claimRepository.getCached(target.uniqueId)
        if (record == null) {
            sender.sendMessage(ColorUtil.colorize("&7${target.name}: &fChưa nhận"))
        } else {
            sender.sendMessage(ColorUtil.colorize("&7${target.name}: &f${record.status}"))
        }
    }

    private fun handleGive(sender: CommandSender, args: Array<out String>) {
        if (!requirePermission(sender, "giftgiangsinh.admin.give")) return
        val name = args.getOrNull(1)
        if (name == null) {
            send(sender, "invalid-usage", "%usage%" to "/ggs give <player>")
            return
        }
        val target = Bukkit.getPlayerExact(name)
        if (target == null) {
            send(sender, "player-not-found")
            return
        }
        plugin.claimRepository.reset(target.uniqueId).thenRun {
            plugin.giftService.claim(target).whenComplete { result, _ ->
                if (result == ClaimResult.SUCCESS) {
                    send(sender, "gift-given", "%player%" to target.name)
                } else {
                    send(sender, "disabled")
                }
            }
        }
    }

    private fun handleGiveAll(sender: CommandSender) {
        if (!requirePermission(sender, "giftgiangsinh.admin.give")) return
        val onlinePlayers = Bukkit.getOnlinePlayers().toList()
        var remaining = onlinePlayers.size
        if (remaining == 0) {
            send(sender, "gift-given-all", "%count%" to "0")
            return
        }
        onlinePlayers.forEach { target ->
            plugin.giftService.claim(target).whenComplete { _, _ ->
                remaining--
                if (remaining == 0) {
                    send(sender, "gift-given-all", "%count%" to onlinePlayers.size.toString())
                }
            }
        }
    }


//    private fun handleGiveAll(sender: CommandSender) {
//        if (!requirePermission(sender, "giftgiangsinh.admin.give")) return
//        val onlinePlayers = Bukkit.getOnlinePlayers().toList()
//        var remaining = onlinePlayers.size
//        if (remaining == 0) {
//            send(sender, "gift-given-all", "%count%" to "0")
//            return
//        }
//        onlinePlayers.forEach { target ->
//            plugin.giftService.claim(target).whenComplete { _, _ ->
//                remaining--
//                if (remaining == 0) {
//                    send(sender, "gift-given-all", "%count%" to onlinePlayers.size.toString())
//                }
//            }
//        }
//    }

    private fun handleReset(sender: CommandSender, args: Array<out String>) {
        if (!requirePermission(sender, "giftgiangsinh.admin.reset")) return
        val name = args.getOrNull(1)
        if (name == null) {
            send(sender, "invalid-usage", "%usage%" to "/ggs reset <player>")
            return
        }
        val target = Bukkit.getOfflinePlayer(name)
        plugin.claimRepository.reset(target.uniqueId).whenComplete { _, _ ->
            send(sender, "claim-reset", "%player%" to (target.name ?: name))
        }
    }

    private fun handleResetAll(sender: CommandSender) {
        if (!requirePermission(sender, "giftgiangsinh.admin.reset")) return
        plugin.claimRepository.resetAll().whenComplete { _, _ ->
            send(sender, "claim-reset-all")
        }
    }

    private fun handleCheck(sender: CommandSender, args: Array<out String>) {
        if (!requirePermission(sender, "giftgiangsinh.admin")) return
        val name = args.getOrNull(1)
        if (name == null) {
            send(sender, "invalid-usage", "%usage%" to "/ggs check <player>")
            return
        }
        val target = Bukkit.getOfflinePlayer(name)
        printClaimStatus(sender, target)
    }

    private fun handlePreview(sender: CommandSender, args: Array<out String>) {
        if (!requirePermission(sender, "giftgiangsinh.admin.preview")) return
        val reward = plugin.configManager.reward
        sender.sendMessage(ColorUtil.colorize("&7Preview: ${reward.items.size} items, economy=${reward.economy.amount}"))
        val target = args.getOrNull(1)?.let { Bukkit.getPlayerExact(it) }
        if (target != null) {
            plugin.giftService.buildRewardItems(reward).forEach { target.inventory.addItem(it) }
        }
    }



//    private fun handlePreview(sender: CommandSender, args: Array<out String>) {
//        if (!requirePermission(sender, "giftgiangsinh.admin.preview")) return
//        val reward = plugin.configManager.reward
//        sender.sendMessage(ColorUtil.colorize("&7Preview: ${reward.items.size} items, economy=${reward.economy.amount}"))
//        val target = args.getOrNull(1)?.let { Bukkit.getPlayerExact(it) }
//        if (target != null) {
//            plugin.giftService.buildRewardItems(reward).forEach { target.inventory.addItem(it) }
//        }
//    }

    private fun handleTest(sender: CommandSender) {
        if (!requirePermission(sender, "giftgiangsinh.admin")) return
        val reward = plugin.configManager.reward
        val built = plugin.giftService.buildRewardItems(reward)
        sender.sendMessage(ColorUtil.colorize("&7Built ${built.size}/${reward.items.size} items thành công"))
    }

    private fun handleDebug(sender: CommandSender) {
        if (!requirePermission(sender, "giftgiangsinh.admin.debug")) return
        val newState = !plugin.configManager.isDebug()
        plugin.configManager.setDebug(newState)
        send(sender, "debug-toggled", "%state%" to newState.toString())
    }

    private fun handleDatabase(sender: CommandSender, args: Array<out String>) {
        if (!requirePermission(sender, "giftgiangsinh.admin.database")) return
        when (args.getOrNull(1)?.lowercase(Locale.ROOT)) {
            "backup" -> {
                val file = plugin.database.backup()
                if (file != null) {
                    send(sender, "database-backup-success", "%file%" to file.name)
                } else {
                    send(sender, "database-backup-failed")
                }
            }
            "info" -> {
                sender.sendMessage(ColorUtil.colorize("&7Database size: ${plugin.database.fileSizeBytes()} bytes"))
            }
            else -> {
                sender.sendMessage(ColorUtil.colorize("&7Database status: &aOK"))
            }
        }
    }

    private fun handleStats(sender: CommandSender) {
        if (!requirePermission(sender, "giftgiangsinh.admin.stats")) return
        plugin.claimRepository.countClaimed().whenComplete { count, _ ->
            sender.sendMessage(ColorUtil.colorize("&7Tổng số đã nhận quà: &f$count"))
        }
    }

    private fun handleTop(sender: CommandSender) {
        if (!requirePermission(sender, "giftgiangsinh.admin.stats")) return
        plugin.claimRepository.topClaimed(10).whenComplete { list, _ ->
            sender.sendMessage(ColorUtil.colorize("&c&lTop nhận quà sớm nhất"))
            list.forEachIndexed { index, record ->
                sender.sendMessage(ColorUtil.colorize("&7${index + 1}. &f${record.playerName}"))
            }
        }
    }

    private fun handleGiveBox(sender: CommandSender, args: Array<out String>) {
        if (!requirePermission(sender, "giftgiangsinh.admin.give")) return
        val name = args.getOrNull(1)
        val boxId = args.getOrNull(2)
        if (name == null || boxId == null) {
            send(sender, "invalid-usage", "%usage%" to "/ggs givebox <player> <boxId>")
            return
        }
        val target = Bukkit.getPlayerExact(name)
        if (target == null) {
            send(sender, "player-not-found")
            return
        }
        val item = plugin.giftBoxManager.createBoxItem(boxId)
        if (item == null) {
            sender.sendMessage(ColorUtil.colorize("&cKhông tìm thấy hòm quà: $boxId"))
            return
        }
        val leftover = target.inventory.addItem(item)
        leftover.values.forEach { target.world.dropItemNaturally(target.location, it) }
        send(sender, "gift-given", "%player%" to target.name)
    }

    private fun handleListBoxes(sender: CommandSender) {
        if (!requirePermission(sender, "giftgiangsinh.admin")) return
        val boxes = plugin.configManager.boxes.keys
        sender.sendMessage(ColorUtil.colorize("&7Boxes: ${boxes.joinToString()}"))
    }

    private fun handleProviders(sender: CommandSender) {
        if (!requirePermission(sender, "giftgiangsinh.admin")) return
        val available = plugin.providerRegistry.availableProviders().joinToString { it.key }
        val all = plugin.providerRegistry.allProviders().joinToString { it.key }
        sender.sendMessage(ColorUtil.colorize("&7Available: &a$available"))
        sender.sendMessage(ColorUtil.colorize("&7All: &f$all"))
    }

    private fun requirePermission(sender: CommandSender, permission: String): Boolean {
        if (!sender.hasPermission(permission)) {
            send(sender, "no-permission")
            return false
        }
        return true
    }

    private fun send(sender: CommandSender, key: String, vararg replacements: Pair<String, String>) {
        val raw = plugin.configManager.message(key)
        val applied = if (replacements.isEmpty()) raw else Placeholders.apply(raw, *replacements)
        sender.sendMessage(ColorUtil.colorize("${plugin.configManager.prefix()} $applied"))
    }

    override fun onTabComplete(
        sender: CommandSender,
        command: Command,
        alias: String,
        args: Array<out String>,
    ): List<String> {
        if (args.size == 1) {
            return subcommands.filter { it.startsWith(args[0].lowercase(Locale.ROOT)) }
        }
        if (args.size == 2) {
            return when (args[0].lowercase(Locale.ROOT)) {
                "give", "reset", "check", "status", "preview", "givebox" -> Bukkit.getOnlinePlayers().map { it.name }
                    .filter { it.lowercase(Locale.ROOT).startsWith(args[1].lowercase(Locale.ROOT)) }
                "reload" -> listOf("messages", "rewards", "settings", "boxes")
                    .filter { it.startsWith(args[1].lowercase(Locale.ROOT)) }
                "database" -> listOf("backup", "info")
                    .filter { it.startsWith(args[1].lowercase(Locale.ROOT)) }
                else -> emptyList()
            }
        }
        if (args.size == 3 && args[0].equals("givebox", ignoreCase = true)) {
            return plugin.configManager.boxes.keys
                .filter { it.startsWith(args[2].lowercase(Locale.ROOT)) }
        }
        return emptyList()
    }
}
