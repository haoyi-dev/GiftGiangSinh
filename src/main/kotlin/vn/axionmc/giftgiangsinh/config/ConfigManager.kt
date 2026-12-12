package vn.axionmc.giftgiangsinh.config

import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.plugin.java.JavaPlugin
import vn.axionmc.giftgiangsinh.model.BroadcastConfig
import vn.axionmc.giftgiangsinh.model.EconomyConfig
import vn.axionmc.giftgiangsinh.model.GiftBoxDefinition
import vn.axionmc.giftgiangsinh.model.RewardItem
import vn.axionmc.giftgiangsinh.model.RewardSet
import vn.axionmc.giftgiangsinh.model.SoundConfig
import vn.axionmc.giftgiangsinh.model.TitleConfig
import vn.axionmc.giftgiangsinh.model.WeightedRewardItem
import java.io.File

class ConfigManager(private val plugin: JavaPlugin) {

    lateinit var config: YamlConfiguration
        private set
    lateinit var rewardsConfig: YamlConfiguration
        private set
    lateinit var messagesConfig: YamlConfiguration
        private set
    lateinit var boxesConfig: YamlConfiguration
        private set

    var reward: RewardSet = emptyRewardSet()
        private set

    var boxes: Map<String, GiftBoxDefinition> = emptyMap()
        private set

    private val configFile = File(plugin.dataFolder, "config.yml")
    private val rewardsFile = File(plugin.dataFolder, "rewards.yml")
    private val messagesFile = File(plugin.dataFolder, "messages.yml")
    private val boxesFile = File(plugin.dataFolder, "boxes.yml")

    fun load() {
        plugin.dataFolder.mkdirs()
        ensureFile("config.yml", configFile)
        ensureFile("rewards.yml", rewardsFile)
        ensureFile("messages.yml", messagesFile)
        ensureFile("boxes.yml", boxesFile)

        config = YamlConfiguration.loadConfiguration(configFile)
        rewardsConfig = YamlConfiguration.loadConfiguration(rewardsFile)
        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile)
        boxesConfig = YamlConfiguration.loadConfiguration(boxesFile)

        reward = parseReward(rewardsConfig)
        boxes = parseBoxes(boxesConfig)
    }

    fun reloadSettings() {
        config = YamlConfiguration.loadConfiguration(configFile)
    }

    fun reloadRewards() {
        rewardsConfig = YamlConfiguration.loadConfiguration(rewardsFile)
        reward = parseReward(rewardsConfig)
    }

    fun reloadMessages() {
        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile)
    }

    fun reloadBoxes() {
        boxesConfig = YamlConfiguration.loadConfiguration(boxesFile)
        boxes = parseBoxes(boxesConfig)
    }

    fun reloadAll() {
        reloadSettings()
        reloadRewards()
        reloadMessages()
        reloadBoxes()
    }

    fun message(key: String): String {
        return messagesConfig.getString(key) ?: key
    }

    fun prefix(): String = config.getString("settings.prefix") ?: ""

    fun isEnabled(): Boolean = config.getBoolean("settings.enabled", true)

    fun isDebug(): Boolean = config.getBoolean("settings.debug", false)

    fun setDebug(value: Boolean) {
        config.set("settings.debug", value)
        config.save(configFile)
    }

    fun oneTimeOnly(): Boolean = config.getBoolean("claim.one-time-only", true)

    fun cooldownSeconds(): Long = config.getLong("claim.cooldown", 0L)

    fun checkInventory(): Boolean = config.getBoolean("claim.check-inventory", true)

    fun dropOverflow(): Boolean = config.getBoolean("claim.drop-overflow", false)

    fun databaseFileName(): String = config.getString("database.file") ?: "data.db"

    fun backupFolderName(): String = config.getString("database.backup-folder") ?: "backups"

    private fun ensureFile(resourceName: String, target: File) {
        if (!target.exists()) {
            plugin.saveResource(resourceName, false)
        }
    }

    private fun parseReward(section: YamlConfiguration): RewardSet {
        val root = section.getConfigurationSection("gift") ?: return emptyRewardSet()
        val title = parseTitle(root.getConfigurationSection("title"))
        val sound = parseSound(root.getConfigurationSection("sound"))
        val broadcast = parseBroadcast(root.getConfigurationSection("broadcast"))
        val economy = parseEconomy(root.getConfigurationSection("economy"))
        val commands = root.getStringList("commands")
        val items = parseItems(root.getConfigurationSection("items"))
        return RewardSet(items, title, sound, broadcast, economy, commands)
    }


//    private fun parseReward(section: YamlConfiguration): RewardSet {
//        val root = section.getConfigurationSection("gift") ?: return emptyRewardSet()
//        val title = parseTitle(root.getConfigurationSection("title"))
//        val sound = parseSound(root.getConfigurationSection("sound"))
//        val broadcast = parseBroadcast(root.getConfigurationSection("broadcast"))
//        val economy = parseEconomy(root.getConfigurationSection("economy"))
//        val commands = root.getStringList("commands")
//        val items = parseItems(root.getConfigurationSection("items"))
//        return RewardSet(items, title, sound, broadcast, economy, commands)
//    }


    private fun parseBoxes(section: YamlConfiguration): Map<String, GiftBoxDefinition> {
        val root = section.getConfigurationSection("boxes") ?: return emptyMap()
        val result = mutableMapOf<String, GiftBoxDefinition>()
        for (id in root.getKeys(false)) {
            val boxSection = root.getConfigurationSection(id) ?: continue
            val guaranteed = parseItems(boxSection.getConfigurationSection("guaranteed-items"))
            val pool = mutableListOf<WeightedRewardItem>()
            val poolSection = boxSection.getConfigurationSection("pool")
            if (poolSection != null) {
                for (poolId in poolSection.getKeys(false)) {
                    val entrySection = poolSection.getConfigurationSection(poolId) ?: continue
                    val weight = entrySection.getDouble("weight", 1.0)
                    val item = parseSingleItem(poolId, entrySection) ?: continue
                    pool.add(WeightedRewardItem(item, weight))
                }
            }
            result[id] = GiftBoxDefinition(
                id = id,
                displayName = boxSection.getString("display-name") ?: id,
                lore = boxSection.getStringList("lore"),
                guaranteedItems = guaranteed,
                pool = pool,
                picks = boxSection.getInt("picks", 1),
                economy = parseEconomy(boxSection.getConfigurationSection("economy")),
                commands = boxSection.getStringList("commands"),
                title = parseTitle(boxSection.getConfigurationSection("title")),
                sound = parseSound(boxSection.getConfigurationSection("sound")),
                broadcast = parseBroadcast(boxSection.getConfigurationSection("broadcast")),
            )
        }
        return result
    }

    private fun parseTitle(titleSection: ConfigurationSection?): TitleConfig = TitleConfig(
        enabled = titleSection?.getBoolean("enabled", false) ?: false,
        title = titleSection?.getString("title") ?: "",
        subtitle = titleSection?.getString("subtitle") ?: "",
        fadeIn = titleSection?.getInt("fade-in", 10) ?: 10,
        stay = titleSection?.getInt("stay", 60) ?: 60,
        fadeOut = titleSection?.getInt("fade-out", 20) ?: 20,
    )

    private fun parseSound(soundSection: ConfigurationSection?): SoundConfig = SoundConfig(
        enabled = soundSection?.getBoolean("enabled", false) ?: false,
        name = soundSection?.getString("name") ?: "",
        volume = (soundSection?.getDouble("volume", 1.0) ?: 1.0).toFloat(),
        pitch = (soundSection?.getDouble("pitch", 1.0) ?: 1.0).toFloat(),
    )

    private fun parseBroadcast(broadcastSection: ConfigurationSection?): BroadcastConfig = BroadcastConfig(
        enabled = broadcastSection?.getBoolean("enabled", false) ?: false,
        message = broadcastSection?.getString("message") ?: "",
    )

    private fun parseEconomy(economySection: ConfigurationSection?): EconomyConfig = EconomyConfig(
        enabled = economySection?.getBoolean("enabled", false) ?: false,
        amount = economySection?.getDouble("amount", 0.0) ?: 0.0,
    )

    private fun parseItems(itemsSection: ConfigurationSection?): List<RewardItem> {
        if (itemsSection == null) {
            return emptyList()
        }
        val items = mutableListOf<RewardItem>()
        for (id in itemsSection.getKeys(false)) {
            val itemSection = itemsSection.getConfigurationSection(id) ?: continue
            val item = parseSingleItem(id, itemSection) ?: continue
            items.add(item)
        }
        return items
    }

    private fun parseSingleItem(id: String, itemSection: ConfigurationSection): RewardItem? {
        val provider = itemSection.getString("provider") ?: "vanilla"
        val material = itemSection.getString("material") ?: ""
        val providerId = itemSection.getString("provider-id") ?: ""
        if (provider == "vanilla" && material.isBlank()) {
            return null
        }
        if (provider != "vanilla" && providerId.isBlank()) {
            return null
        }
        val enchantMap = mutableMapOf<String, Int>()
        val enchantSection = itemSection.getConfigurationSection("enchantments")
        if (enchantSection != null) {
            for (key in enchantSection.getKeys(false)) {
                enchantMap[key] = enchantSection.getInt(key, 1)
            }
        }
        return RewardItem(
            id = id,
            provider = provider,
            providerId = providerId,
            material = material,
            amount = itemSection.getInt("amount", 1),
            displayName = itemSection.getString("display-name") ?: "",
            lore = itemSection.getStringList("lore"),
            enchantments = enchantMap,
            unbreakable = itemSection.getBoolean("unbreakable", false),
            customModelData = if (itemSection.contains("custom-model-data")) {
                itemSection.getInt("custom-model-data")
            } else {
                null
            },
            glow = itemSection.getBoolean("glow", false),
            hideAttributes = itemSection.getBoolean("hide-attributes", false),
        )
    }


//    private fun parseSingleItem(id: String, itemSection: ConfigurationSection): RewardItem? {
//        val provider = itemSection.getString("provider") ?: "vanilla"
//        val material = itemSection.getString("material") ?: ""
//        val providerId = itemSection.getString("provider-id") ?: ""
//        if (provider == "vanilla" && material.isBlank()) {
//            return null
//        }
//        if (provider != "vanilla" && providerId.isBlank()) {
//            return null
//        }
//        val enchantMap = mutableMapOf<String, Int>()
//        val enchantSection = itemSection.getConfigurationSection("enchantments")
//        if (enchantSection != null) {
//            for (key in enchantSection.getKeys(false)) {
//                enchantMap[key] = enchantSection.getInt(key, 1)
//            }
//        }
//        return RewardItem(
//            id = id,
//            provider = provider,
//            providerId = providerId,
//            material = material,
//            amount = itemSection.getInt("amount", 1),
//            displayName = itemSection.getString("display-name") ?: "",
//            lore = itemSection.getStringList("lore"),
//            enchantments = enchantMap,
//            unbreakable = itemSection.getBoolean("unbreakable", false),
//            customModelData = if (itemSection.contains("custom-model-data")) {
//                itemSection.getInt("custom-model-data")
//            } else {
//                null
//            },
//            glow = itemSection.getBoolean("glow", false),
//            hideAttributes = itemSection.getBoolean("hide-attributes", false),
//        )
//    }

    private fun emptyRewardSet(): RewardSet = RewardSet(
        items = emptyList(),
        title = TitleConfig(false, "", "", 10, 60, 20),
        sound = SoundConfig(false, "", 1f, 1f),
        broadcast = BroadcastConfig(false, ""),
        economy = EconomyConfig(false, 0.0),
        commands = emptyList(),
    )
}
