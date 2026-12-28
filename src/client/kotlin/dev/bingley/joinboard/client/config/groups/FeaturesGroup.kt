package dev.bingley.joinboard.client.config.groups

import dev.bingley.joinboard.client.config.ConfigOptions
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.config.data.FeaturesConfig
import dev.isxander.yacl3.api.OptionGroup
import net.minecraft.network.chat.Component

object FeaturesGroup {
    private val options = ConfigOptions(
        JoinboardConfig::features,
        "features"
    )

    fun create(): OptionGroup {
        val serverHistory = options.booleanOption(
            "server_history",
            FeaturesConfig::serverHistory
        )

        val addressMasking = options.booleanOption(
            "address_masking",
            FeaturesConfig::addressMasking
        )

        val serverFolders = options.booleanOption(
            "server_folders",
            FeaturesConfig::serverFolders
        )

        val contextMenus = options.booleanOption(
            "context_menus",
            FeaturesConfig::contextMenus
        )

        return OptionGroup.createBuilder()
            .name(Component.translatable("joinboard.config.group.features"))
            .option(serverHistory)
            .option(addressMasking)
            .option(serverFolders)
            .option(contextMenus)
            .build()
    }
}