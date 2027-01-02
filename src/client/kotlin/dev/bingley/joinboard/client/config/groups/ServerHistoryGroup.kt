package dev.bingley.joinboard.client.config.groups

import dev.bingley.joinboard.client.config.ConfigOptions
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.config.data.ServerHistoryConfig
import dev.bingley.joinboard.client.config.dependsOn
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionGroup
import net.minecraft.network.chat.Component

object ServerHistoryGroup {
    private val options = ConfigOptions(
        JoinboardConfig::serverHistory,
        "server_history"
    )

    lateinit var maxHistoryEntries: Option<Int>
        private set

    fun create(): OptionGroup {
        val recordHistory = options.booleanOption(
            "record_history",
            ServerHistoryConfig::record
        )

        val recordFailedAttempts = options.booleanOption(
            "record_failed_attempts",
            ServerHistoryConfig::recordFailedAttempts
        )

        val recordAbortedAttempts = options.booleanOption(
            "record_aborted_attempts",
            ServerHistoryConfig::recordAbortedAttempts
        )

        maxHistoryEntries = options.integerSliderOption(
            "max_history_entries",
            ServerHistoryConfig::maxHistoryEntries,
            -1, 1000, 1
        )

        val maxTooltipEntries = options.integerSliderOption(
            "max_tooltip_entries",
            ServerHistoryConfig::maxTooltipEntries,
            1, 15, 1
        )

        val alwaysCombineAttempts = options.booleanOption(
            "always_combine_attempts",
            ServerHistoryConfig::alwaysCombineAttempts
        )

        val showAttemptCount = options.booleanOption(
            "show_attempt_count",
            ServerHistoryConfig::showAttemptCount
        )

        val persistentEntryIndicator = options.booleanOption(
            "persistent_entry_indicator",
            ServerHistoryConfig::persistentEntryIndicator
        )

        val feature = FeaturesGroup.serverHistory

        recordHistory.dependsOn(feature)
        recordFailedAttempts.dependsOn(feature, recordHistory)
        recordAbortedAttempts.dependsOn(feature, recordHistory)
        maxHistoryEntries.dependsOn(feature)
        maxTooltipEntries.dependsOn(feature)
        alwaysCombineAttempts.dependsOn(feature)
        showAttemptCount.dependsOn(feature)
        persistentEntryIndicator.dependsOn(feature)

        return OptionGroup.createBuilder()
            .name(Component.translatable("joinboard.config.group.server_history"))
            .option(recordHistory)
            .option(recordFailedAttempts)
            .option(recordAbortedAttempts)
            .option(maxHistoryEntries)
            .option(maxTooltipEntries)
            .option(alwaysCombineAttempts)
            .option(showAttemptCount)
            .option(persistentEntryIndicator)
            .build()
    }
}