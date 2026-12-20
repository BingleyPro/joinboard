package dev.bingley.joinboard.client.gui.components

import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.data.ServerHistoryEntry
import dev.bingley.joinboard.client.data.ServerJoinResult
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.ObjectSelectionList
import net.minecraft.network.chat.Component
import kotlin.time.Duration.Companion.milliseconds

class ServerHistoryListEntry(
    val entry: ServerHistoryEntry
) : ObjectSelectionList.Entry<ServerHistoryListEntry>() {

    private data class AttemptGroup(
        val timestamp: Long,
        val result: ServerJoinResult,
        var count: Int = 1
    )

    private fun getAttemptGroups(combine: Boolean): List<AttemptGroup> {
        val groups = mutableListOf<AttemptGroup>()

        entry.joinAttempts.entries.sortedByDescending { it.key }.forEach { [timestamp, result] ->
            val lastGroup = groups.lastOrNull()

            if (combine && lastGroup != null && lastGroup.result == result && lastGroup.timestamp - timestamp <= 60_000L) {
                lastGroup.count++
            } else {
                groups.add(AttemptGroup(timestamp, result))
            }
        }

        return groups
    }

    private fun getTooltipLines(): List<Component> {
        val config = JoinboardConfig.HANDLER.instance()

        val attemptGroups =
            getAttemptGroups(config.combineJoinAttemptTooltips && (entry.attemptCount > config.maxTooltipAttemptLength || config.alwaysCombineTooltipAttempts))

        val lines = attemptGroups
            .take(config.maxTooltipAttemptLength)
            .map { [timestamp, result, count] ->
                val elapsed = (System.currentTimeMillis() - timestamp).milliseconds

                val multiplier = if (count > 1) " (x$count)" else ""

                val text = when {
                    (elapsed.inWholeDays > 1) -> "${elapsed.inWholeDays} days ago"
                    (elapsed.inWholeDays == 1L) -> "1 day ago"
                    (elapsed.inWholeHours > 1) -> "${elapsed.inWholeHours} hours ago"
                    (elapsed.inWholeHours == 1L) -> "1 hour ago"
                    (elapsed.inWholeMinutes > 1) -> "${elapsed.inWholeMinutes} minutes ago"
                    (elapsed.inWholeMinutes == 1L) -> "1 minute ago"
                    (elapsed.inWholeSeconds > 10) -> "${elapsed.inWholeSeconds} seconds ago"
                    else -> "Just now"
                }

                when (result) {
                    ServerJoinResult.SUCCESS -> Component.translatable("joinboard.history.successful")
                        .withStyle(ChatFormatting.GREEN)

                    ServerJoinResult.FAIL -> Component.translatable("joinboard.history.failed")
                        .withStyle(ChatFormatting.RED)

                    ServerJoinResult.ABORTED -> Component.translatable("joinboard.history.cancelled")
                        .withStyle(ChatFormatting.YELLOW)
                }
                    .append(
                        Component.literal(multiplier)
                            .withStyle(ChatFormatting.WHITE)
                    )
                    .append(
                        Component.literal(" - $text")
                            .withStyle(ChatFormatting.WHITE)
                    )
            }
            .toMutableList()

        val extraCount = attemptGroups.drop(config.maxTooltipAttemptLength).sumOf { it.count }

        if (extraCount > 1) {
            lines.add(
                Component.translatable("joinboard.history.hidden_attempts", extraCount)
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
            )
        } else if (extraCount == 1) {
            lines.add(
                Component.translatable("joinboard.history.hidden_attempts", extraCount)
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
            )
        }

        return lines
    }

    override fun extractContent(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, hovered: Boolean, a: Float) {
        val font = Minecraft.getInstance().font

        val attemptText = if (entry.attemptCount == 1) {
            Component.translatable("joinboard.history.attempt", entry.attemptCount)
        } else {
            Component.translatable("joinboard.history.attempts", entry.attemptCount)
        }

        val availableWidth = width - font.width(attemptText) - 16
        val addressText = font.plainSubstrByWidth(entry.address, availableWidth)

        val attemptX = contentX + width - font.width(attemptText) - 6
        val attemptY = contentY + 3

        graphics.text(font, addressText, contentX + 4, attemptY, 0xFFFFFFFF.toInt())

        graphics.text(font, attemptText, attemptX, attemptY, 0xFFFFFFFF.toInt())

        // Tooltip
        if (hovered && mouseX in attemptX..<attemptX + font.width(attemptText) && mouseY in attemptY..<attemptY + font.lineHeight){
            val lines = getTooltipLines()

            graphics.setComponentTooltipForNextFrame(
                font, lines, mouseX, mouseY
            )
        }
    }

    override fun getNarration(): Component {
        return Component.translatable("joinboard.history.narration")
    }
}