package dev.bingley.joinboard.client.gui.components

import dev.bingley.joinboard.client.config.ConfigManager
import dev.bingley.joinboard.client.data.ServerHistoryEntry
import dev.bingley.joinboard.client.data.ServerJoinResult
import dev.bingley.joinboard.client.features.AddressHider
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.ObjectSelectionList
import net.minecraft.locale.Language
import net.minecraft.network.chat.Component
import kotlin.time.Duration.Companion.milliseconds

class ServerHistoryListEntry(
    val entry: ServerHistoryEntry,
    private val shouldShowTooltip: () -> Boolean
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
        val config = ConfigManager.config.serverHistory

        val attemptGroups =
            getAttemptGroups(entry.attemptCount > config.maxTooltipEntries || config.alwaysCombineAttempts)

        val lines = attemptGroups
            .take(config.maxTooltipEntries)
            .map { [timestamp, result, count] ->
                val elapsed = (System.currentTimeMillis() - timestamp).milliseconds

                val multiplier = if (count > 1) " (x$count)" else ""

                val text = when {
                    (elapsed.inWholeDays > 1) -> Component.translatable(
                        "joinboard.history.days_ago",
                        elapsed.inWholeDays
                    )

                    (elapsed.inWholeDays == 1L) -> Component.translatable("joinboard.history.day_ago", 1)
                    (elapsed.inWholeHours > 1) -> Component.translatable(
                        "joinboard.history.hours_ago",
                        elapsed.inWholeHours
                    )

                    (elapsed.inWholeHours == 1L) -> Component.translatable("joinboard.history.hour_ago", 1)
                    (elapsed.inWholeMinutes > 1) -> Component.translatable(
                        "joinboard.history.minutes_ago",
                        elapsed.inWholeMinutes
                    )

                    (elapsed.inWholeMinutes == 1L) -> Component.translatable("joinboard.history.minute_ago", 1)
                    (elapsed.inWholeSeconds > 10) -> Component.translatable(
                        "joinboard.history.seconds_ago",
                        elapsed.inWholeSeconds
                    )

                    else -> Component.translatable("joinboard.history.just_now")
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
                        Component.literal(" - ")
                            .withStyle(ChatFormatting.WHITE)
                    )
                    .append(text.withStyle(ChatFormatting.WHITE))
            }
            .toMutableList()

        val extraCount = attemptGroups.drop(config.maxTooltipEntries).sumOf { it.count }

        if (extraCount > 1) {
            lines.add(
                Component.translatable("joinboard.history.hidden_attempts", extraCount)
                    .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
            )
        } else if (extraCount == 1) {
            lines.add(
                Component.translatable("joinboard.history.hidden_attempt")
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

        val showCount = ConfigManager.config.serverHistory.showAttemptCount
        val attemptWidth = if (showCount) font.width(attemptText) else 0
        val availableWidth = width - attemptWidth - if (showCount) 16 else 8

        val config = ConfigManager.config
        val address = if (config.features.addressMasking && config.addressMasking.hideHistoryAddresses) {
            AddressHider.maskAddress(entry.address)
        } else {
            Component.literal(entry.address)
        }

        val addressText = font.substrByWidth(address, availableWidth)
        val attemptY = contentY + 3

        graphics.text(
            font,
            Language.getInstance().getVisualOrder(addressText),
            contentX + 4,
            attemptY,
            0xFFFFFFFF.toInt()
        )

        if (showCount) {
            val attemptX = contentX + width - font.width(attemptText) - 6

            graphics.text(font, attemptText, attemptX, attemptY, 0xFFFFFFFF.toInt())

            // Tooltip
            if (hovered && mouseX in attemptX..<attemptX + font.width(attemptText) && mouseY in attemptY..<attemptY + font.lineHeight && shouldShowTooltip()) {
                val lines = getTooltipLines()

                graphics.setComponentTooltipForNextFrame(
                    font, lines, mouseX, mouseY
                )
            }
        }

        if (entry.persistent && ConfigManager.config.serverHistory.persistentEntryIndicator) {
            // Render star
            graphics.text(font, "★", contentX - 9, contentY + 12, 0xFF55FFFF.toInt())
        }
    }

    override fun getNarration(): Component {
        return Component.translatable("joinboard.history.narration")
    }
}