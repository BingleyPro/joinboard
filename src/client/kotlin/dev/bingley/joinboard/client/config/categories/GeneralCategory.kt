package dev.bingley.joinboard.client.config.categories

import dev.bingley.joinboard.client.config.ConfigOptions
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.config.JoinboardConfig.MaskStyle
import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.OptionGroup
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

object GeneralCategory {
    fun create(): ConfigCategory {
        val recordHistoryOption = ConfigOptions.booleanOption(
            "record_history", JoinboardConfig::recordHistory
        )

        val recordFailedAttemptsOption = ConfigOptions.booleanOption(
            "record_failed_attempts", JoinboardConfig::recordFailedAttempts
        )

        val recordAbortedAttemptsOption = ConfigOptions.booleanOption(
            "record_aborted_attempts", JoinboardConfig::recordAbortedAttempts
        )

        val maxHistoryEntriesOption = ConfigOptions.integerSliderOption(
            "max_history_entries",
            JoinboardConfig::maxHistoryEntries,
            -1, 500
        )

        val maxTooltipAttemptLengthOption = ConfigOptions.integerSliderOption(
            "max_tooltip_attempt_length",
            JoinboardConfig::maxTooltipAttemptLength,
            1, 25
        )

        val alwaysCombineTooltipAttempts = ConfigOptions.booleanOption(
            "always_combine_tooltip_attempts",
            JoinboardConfig::alwaysCombineTooltipAttempts
        )

        return ConfigCategory.createBuilder()
            .name(Component.translatable("joinboard.config.category.general"))
            .group(
                OptionGroup.createBuilder()
                    .name(Component.translatable("joinboard.config.option.server_history"))
                    .description(OptionDescription.of(Component.translatable("joinboard.config.option.server_history.description")))
                    .option(recordHistoryOption)
                    .option(recordFailedAttemptsOption)
                    .option(recordAbortedAttemptsOption)
                    .option(maxHistoryEntriesOption)
                    .option(maxTooltipAttemptLengthOption)
                    .option(alwaysCombineTooltipAttempts)
                    .build()
            )
            .build()
    }
}