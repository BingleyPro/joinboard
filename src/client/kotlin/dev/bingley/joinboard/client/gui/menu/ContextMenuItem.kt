package dev.bingley.joinboard.client.gui.menu

import dev.bingley.joinboard.client.data.Colour
import net.minecraft.client.input.InputWithModifiers
import net.minecraft.network.chat.Component

data class ContextMenuItem (
    val label: Component,
    var enabled: Boolean = true,
    val checked: Boolean = false,
    val items: List<ContextMenuItem>? = null,
    val colourSquare: Colour? = null,
    val action: (InputWithModifiers) -> Unit = {}
)