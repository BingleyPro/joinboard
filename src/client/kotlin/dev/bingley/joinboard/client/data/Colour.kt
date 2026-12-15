package dev.bingley.joinboard.client.data

import net.minecraft.network.chat.Component

enum class Colour(val hex: String) {
    Red("#FF5555"),
    Blue("#5555FF"),
    Yellow("#FFFF55"),
    Green("#55FF55"),
    Turquoise("#55FFF0");

    val rgb: Int
        get() = hex.removePrefix("#").toInt(16)

    val opaque: Int
        get() = 0xFF000000.toInt() or rgb

    val displayName: Component
        get() = Component.translatable("joinboard.colour.${name.lowercase()}")
}