package dev.bingley.joinboard.client.config.groups

import dev.bingley.joinboard.client.config.ConfigOptions
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.config.data.ServerFoldersConfig
import dev.bingley.joinboard.client.config.dependsOn
import dev.isxander.yacl3.api.OptionGroup
import net.minecraft.network.chat.Component

object ServerFoldersGroup {
    private val options = ConfigOptions(
        JoinboardConfig::serverFolders,
        "server_folders"
    )

    fun create(): OptionGroup {
        val showServerCount = options.booleanOption(
            "show_server_count",
            ServerFoldersConfig::showServerCount
        )

        val feature = FeaturesGroup.serverFolders

        showServerCount.dependsOn(feature)

        return OptionGroup.createBuilder()
            .name(Component.translatable("joinboard.config.group.server_folders"))
            .option(showServerCount)
            .build()
    }
}