package vn.axionmc.giftgiangsinh.listener

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import vn.axionmc.giftgiangsinh.giftbox.GiftBoxManager

class GiftBoxListener(private val manager: GiftBoxManager) : Listener {

    @EventHandler
    fun onInteract(event: PlayerInteractEvent) {
        if (event.hand != EquipmentSlot.HAND) {
            return
        }
        if (event.action != Action.RIGHT_CLICK_AIR && event.action != Action.RIGHT_CLICK_BLOCK) {
            return
        }
        val item = event.item ?: return
        val boxId = manager.boxIdOf(item) ?: return
        event.isCancelled = true
        val player = event.player
        if (item.amount <= 1) {
            player.inventory.setItemInMainHand(null)

//
//            val player = event.player
//            if (item.amount <= 1) {
//                player.inventory.setItemInMainHand(null)
//
//
        } else {
            item.amount -= 1
        }
        manager.open(player, boxId)
    }
}
