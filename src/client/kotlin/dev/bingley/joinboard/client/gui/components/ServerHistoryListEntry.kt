package dev.bingley.joinboard.client.gui.components

import dev.bingley.joinboard.client.data.ServerHistoryEntry
import dev.bingley.joinboard.client.data.ServerJoinResult
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.ObjectSelectionList
import net.minecraft.network.chat.Component

class ServerHistoryListEntry(
    val entry: ServerHistoryEntry
) : ObjectSelectionList.Entry<ServerHistoryListEntry>() {

    override fun extractContent(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, hovered: Boolean, a: Float) {
        val font = Minecraft.getInstance().font

        val attemptText = if (entry.attemptCount == 1) {
            Component.translatable("joinboard.history.attempt", entry.attemptCount)
        } else {
            Component.translatable("joinboard.history.attempts", entry.attemptCount)
        }

        val availableWidth = width - font.width(attemptText) - 8
        val addressText = font.plainSubstrByWidth(entry.address, availableWidth)

        val attemptX = contentX + width - font.width(attemptText) - 4
        val attemptY = contentY + 4

        graphics.text(font, addressText, contentX + 4, contentY + 4, 0xFFFFFFFF.toInt())

        graphics.text(font, attemptText, attemptX, attemptY, 0xFFFFFFFF.toInt())

        if (hovered && mouseX in attemptX..<attemptX + font.width(attemptText) && mouseY in attemptY..<attemptY + font.lineHeight){
            val lines = entry.joinAttempts.entries
                .sortedByDescending { it.key }
                .take(10)
                .map { (timestamp, result) ->
                    val elapsed = System.currentTimeMillis() - timestamp
                    val minutes = elapsed / 60_000L

                    val text = if (minutes == 1L) {
                        "$minutes minute ago"
                    } else {
                        "$minutes minutes ago"
                    }

                    when (result) {
                        ServerJoinResult.SUCCESS -> Component.literal("Successful - $text")
                        ServerJoinResult.FAIL -> Component.literal("Failed - $text")
                        ServerJoinResult.ABORTED -> Component.literal("Cancelled - $text")
                    }

                }

            graphics.setComponentTooltipForNextFrame(
                font, lines, mouseX, mouseY
            )
        }
    }

    override fun getNarration(): Component {
        return Component.literal("Server history entry")
    }
}