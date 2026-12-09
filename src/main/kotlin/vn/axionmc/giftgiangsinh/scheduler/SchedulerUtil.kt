package vn.axionmc.giftgiangsinh.scheduler

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin

object SchedulerUtil {

    fun runGlobal(plugin: JavaPlugin, task: Runnable) {
        Bukkit.getGlobalRegionScheduler().run(plugin) { task.run() }
    }

    fun runForPlayer(plugin: JavaPlugin, player: Player, onRun: Runnable, onRetired: Runnable) {
        player.scheduler.run(plugin, { onRun.run() }, onRetired)
    }

    fun runAsync(plugin: JavaPlugin, task: Runnable) {
        Bukkit.getAsyncScheduler().runNow(plugin) { task.run() }
    }

    fun runGlobalDelayed(plugin: JavaPlugin, delayTicks: Long, task: Runnable) {
        Bukkit.getGlobalRegionScheduler().runDelayed(plugin, { task.run() }, delayTicks.coerceAtLeast(1))
    }
}
