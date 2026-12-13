/*
 * Copyright (c) 2026 Nguyen Quyet
 *
 * Licensed under the MIT License.
 * See LICENSE file in the project root for details.
 */

package vn.axionmc.giftgiangsinh

import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin
import vn.axionmc.giftgiangsinh.command.GiftCommand
import vn.axionmc.giftgiangsinh.config.ConfigManager
import vn.axionmc.giftgiangsinh.database.ClaimRepository
import vn.axionmc.giftgiangsinh.database.Database
import vn.axionmc.giftgiangsinh.economy.EconomyService
import vn.axionmc.giftgiangsinh.gift.GiftService
import vn.axionmc.giftgiangsinh.giftbox.GiftBoxManager
import vn.axionmc.giftgiangsinh.integration.ItemProviderRegistry
import vn.axionmc.giftgiangsinh.listener.GiftBoxListener
import vn.axionmc.giftgiangsinh.placeholder.GiftPlaceholderExpansion
import vn.axionmc.giftgiangsinh.util.ItemBuilder

class GiftGiangSinh : JavaPlugin() {

    lateinit var configManager: ConfigManager
        private set
    lateinit var database: Database
        private set
    lateinit var claimRepository: ClaimRepository
        private set
    lateinit var economyService: EconomyService
        private set
    lateinit var giftService: GiftService
        private set
    lateinit var providerRegistry: ItemProviderRegistry
        private set
    lateinit var itemBuilder: ItemBuilder
        private set
    lateinit var giftBoxManager: GiftBoxManager
        private set

    override fun onEnable() {
        configManager = ConfigManager(this)
        configManager.load()

        database = Database(this, configManager.databaseFileName(), configManager.backupFolderName())
        database.open()

        claimRepository = ClaimRepository(database)
        claimRepository.preload()

        economyService = EconomyService(this)
        economyService.setup()

        providerRegistry = ItemProviderRegistry()
        itemBuilder = ItemBuilder(providerRegistry)

        giftService = GiftService(this, configManager, claimRepository, economyService, itemBuilder)
        giftBoxManager = GiftBoxManager(this, configManager, itemBuilder, economyService)

        val executor = GiftCommand(this)
        getCommand("giftgiangsinh")?.setExecutor(executor)
        getCommand("giftgiangsinh")?.tabCompleter = executor

        server.pluginManager.registerEvents(GiftBoxListener(giftBoxManager), this)

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            GiftPlaceholderExpansion(this).register()
        }

        val available = providerRegistry.availableProviders().joinToString { it.key }
        logger.info("GiftGiangSinh đã khởi động. Vault: ${economyService.isAvailable()}. Item providers: $available")
    }

    override fun onDisable() {
        if (this::database.isInitialized) {
            database.close()
        }
    }
}
