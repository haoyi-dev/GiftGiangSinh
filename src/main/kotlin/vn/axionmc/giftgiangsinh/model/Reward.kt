package vn.axionmc.giftgiangsinh.model

data class RewardItem(
    val id: String,
    val provider: String,
    val providerId: String,
    val material: String,
    val amount: Int,
    val displayName: String,
    val lore: List<String>,
    val enchantments: Map<String, Int>,
    val unbreakable: Boolean,
    val customModelData: Int?,
    val glow: Boolean,
    val hideAttributes: Boolean,
)

data class TitleConfig(
    val enabled: Boolean,
    val title: String,
    val subtitle: String,
    val fadeIn: Int,
    val stay: Int,
    val fadeOut: Int,
)

data class SoundConfig(
    val enabled: Boolean,
    val name: String,
    val volume: Float,
    val pitch: Float,
)

data class BroadcastConfig(
    val enabled: Boolean,
    val message: String,
)

data class EconomyConfig(
    val enabled: Boolean,
    val amount: Double,
)

data class RewardSet(
    val items: List<RewardItem>,
    val title: TitleConfig,
    val sound: SoundConfig,
    val broadcast: BroadcastConfig,
    val economy: EconomyConfig,
    val commands: List<String>,
)
