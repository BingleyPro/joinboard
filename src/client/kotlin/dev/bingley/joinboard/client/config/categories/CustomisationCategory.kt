package dev.bingley.joinboard.client.config.categories

import dev.bingley.joinboard.client.config.ConfigOptions
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.config.data.ServerHistoryConfig
import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.OptionGroup
import net.minecraft.network.chat.Component

object CustomisationCategory {
    private val history = ConfigOptions(JoinboardConfig::serverHistory)
    private val masking = ConfigOptions(JoinboardConfig::addressMasking)
    private val folders = ConfigOptions(JoinboardConfig::serverFolders)

    fun create(): ConfigCategory {
        val recordHistory = history.booleanOption(
            "record_history",
            ServerHistoryConfig::record
        )

        return ConfigCategory.createBuilder()
            .name(Component.translatable("joinboard.config.category.customisation"))
            .group(
                OptionGroup.createBuilder()
                    .name(Component.translatable("joinboard.config.group.history"))
                    .option(recordHistory)
                    .build()
            )
            .build()
    }
}