package dev.bingley.joinboard.client.gui.components

import dev.bingley.joinboard.client.gui.screens.ServerHistoryScreen
import dev.bingley.joinboard.client.manager.ServerHistoryManager
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.ObjectSelectionList

class ServerHistoryList(
    minecraft: Minecraft, width: Int, height: Int, y: Int, private val shouldShowTooltip: () -> Boolean
) : ObjectSelectionList<ServerHistoryListEntry>(minecraft, width, height, y, 18) {
    init {
        refresh()
    }

    fun refresh() {
        clearEntries()

        ServerHistoryManager.getEntries().forEach { entry ->
            addEntry(ServerHistoryListEntry(entry, shouldShowTooltip))
        }
    }
}