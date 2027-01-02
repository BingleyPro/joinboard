package dev.bingley.joinboard.client.gui.components

import com.mojang.blaze3d.platform.InputConstants
import dev.bingley.joinboard.client.config.ConfigManager
import dev.bingley.joinboard.client.data.ServerFolder
import dev.bingley.joinboard.client.manager.ServerFolderManager
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component

class FolderListEntry(
    val folder: ServerFolder,
    val serverCount: Int,
    private val refresh: () -> Unit
) : ServerSelectionList.Entry() {
    private val font = Minecraft.getInstance().font

    override fun matches(other: ServerSelectionList.Entry): Boolean {
        val entry = other as? FolderListEntry ?: return false
        return (entry.folder.id == folder.id)
    }

    override fun join() {
        toggleFolder()
    }

    override fun getNarration(): Component {
        return Component.literal(folder.name)
    }

    override fun extractContent(
        graphics: GuiGraphicsExtractor,
        mouseX: Int,
        mouseY: Int,
        hovered: Boolean,
        a: Float
    ) {
        val textY = contentY + (contentHeight - font.lineHeight) / 2 + 1

        val showCount = ConfigManager.config.serverFolders.showServerCount

        val countText = "($serverCount)"
        val countWidth = if (showCount) font.width(countText) else 0
        val countX = contentRight - countWidth - 2

        val nameX = contentX + 35

        val triangleY = if (folder.collapsed) textY else textY + 1

        // Coloured background (25% opacity)
        folder.colour?.let { colour ->
            val background = (colour.opaque and 0x00FFFFFF) or 0x40000000

            graphics.fill(
                contentX - 1,
                contentY - 1,
                contentRight + 1,
                contentBottom + 1,
                background
            )
        }

        // Expand/collapse triangle
        val triangle = if (folder.collapsed) "▶" else "▼"

        graphics.text(font, triangle, contentX + 5, triangleY, 0xFFFFFFFF.toInt())

        // Server count
        if (showCount) {
            graphics.text(font, countText, countX, textY, 0xFFAAAAAA.toInt())
        }

        // Folder name
        val folderName = font.plainSubstrByWidth(folder.name, (countX - nameX - 4).coerceAtLeast(0))

        graphics.text(font, folderName, nameX, textY, 0xFFFFFFFF.toInt())

    }

    override fun setHeight(height: Int) {
        super.setHeight(18)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            val relativeX = event.x - contentX
            val clickedTriangle = relativeX in 0.0..<16.0

            if (clickedTriangle) {
                if (!doubleClick) toggleFolder()
                return true
            }

            if (doubleClick) {
                toggleFolder()
                return true
            }
        }

        return super.mouseClicked(event, doubleClick)
    }

    private fun toggleFolder() {
        ServerFolderManager.toggleCollapsed(folder.id)
        refresh()
    }
}