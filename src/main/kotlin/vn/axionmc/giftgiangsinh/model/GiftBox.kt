package vn.axionmc.giftgiangsinh.model

data class WeightedRewardItem(
    val item: RewardItem,
    val weight: Double,
)

data class GiftBoxDefinition(
    val id: String,
    val displayName: String,
    val lore: List<String>,
    val guaranteedItems: List<RewardItem>,
    val pool: List<WeightedRewardItem>,
    val picks: Int,
    val economy: EconomyConfig,
    val commands: List<String>,
    val title: TitleConfig,
    val sound: SoundConfig,
    val broadcast: BroadcastConfig,
)
