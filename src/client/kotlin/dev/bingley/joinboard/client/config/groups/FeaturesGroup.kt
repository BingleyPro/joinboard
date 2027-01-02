package dev.bingley.joinboard.client.config.groups

import dev.bingley.joinboard.client.config.ConfigOptions
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.config.data.FeaturesConfig
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionGroup
import net.minecraft.network.chat.Component

object FeaturesGroup {
    private val options = ConfigOptions(
        JoinboardConfig::features,
        "features"
    )

    lateinit var serverHistory: Option<Boolean>
        private set

    lateinit var addressMasking: Option<Boolean>
        private set

    lateinit var serverFolders: Option<Boolean>
        private set

    lateinit var contextMenus: Option<Boolean>
        private set

    fun create(): OptionGroup {
        serverHistory = options.booleanOption(
            "server_history",
            FeaturesConfig::serverHistory
        )

        addressMasking = options.booleanOption(
            "address_masking",
            FeaturesConfig::addressMasking
        )

        serverFolders = options.booleanOption(
            "server_folders",
            FeaturesConfig::serverFolders
        )

        contextMenus = options.booleanOption(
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