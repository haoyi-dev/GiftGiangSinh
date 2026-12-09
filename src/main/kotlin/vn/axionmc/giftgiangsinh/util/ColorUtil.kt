package vn.axionmc.giftgiangsinh.util

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer

object ColorUtil {
    private val serializer = LegacyComponentSerializer.legacyAmpersand()

    fun colorize(input: String): Component = serializer.deserialize(input)

    fun colorizeList(input: List<String>): List<Component> = input.map { colorize(it) }
}
