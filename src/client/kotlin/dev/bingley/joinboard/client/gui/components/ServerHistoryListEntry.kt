package dev.bingley.joinboard.client.gui.components

import dev.bingley.joinboard.client.data.ServerHistoryEntry
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.ObjectSelectionList
import net.minecraft.network.chat.Component

class ServerHistoryListEntry(
    val entry: ServerHistoryEntry
) : ObjectSelectionList.Entry<ServerHistoryListEntry>() {

    override fun extractContent(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, hovered: Boolean, a: Float) {
        val font = Minecraft.getInstance().font
    }

    override fun getNarration(): Component {
        return Component.literal("Server history entry")
    }
}