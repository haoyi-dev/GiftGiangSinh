package vn.axionmc.giftgiangsinh.placeholder

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import org.bukkit.OfflinePlayer
import vn.axionmc.giftgiangsinh.GiftGiangSinh
import vn.axionmc.giftgiangsinh.model.ClaimStatus

class GiftPlaceholderExpansion(private val plugin: GiftGiangSinh) : PlaceholderExpansion() {

    override fun getIdentifier(): String = "giftgiangsinh"

    override fun getAuthor(): String = plugin.description.authors.joinToString()

    override fun getVersion(): String = plugin.description.version

    override fun persist(): Boolean = true

    override fun onPlaceholderRequest(player: org.bukkit.entity.Player?, params: String): String {
        val offlinePlayer: OfflinePlayer = player ?: return ""
        return when (params.lowercase()) {
            "status" -> plugin.claimRepository.getCached(offlinePlayer.uniqueId)?.status?.name ?: ClaimStatus.NONE.name
            "claimed" -> if (plugin.claimRepository.getCached(offlinePlayer.uniqueId)?.status == ClaimStatus.CLAIMED) "true" else "false"
            "enabled" -> plugin.configManager.isEnabled().toString()
            else -> ""
        }
    }
}
