package dev.bingley.joinboard.client.config.categories

import dev.bingley.joinboard.client.config.ConfigOptions
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.data.Colour
import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.OptionGroup
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents
import net.minecraft.network.chat.Component

object PrivacyCategory {
    fun create(): ConfigCategory {
        val hideAddressOption = ConfigOptions.booleanOption(
            "hide_addresses",JoinboardConfig::hideServerAddresses
        )

        val hideDirectConnectOption = ConfigOptions.booleanOption(
            "hide_dc_addresses",JoinboardConfig::hideDirectConnect
        )

        val hiddenEditingOption = ConfigOptions.booleanOption(
            "allow_hidden_editing",JoinboardConfig::allowHiddenEditing
        )

        ConfigOptions.enumOption(
            "allow_chicken",
            JoinboardConfig::accentColour,
            enumClass = Colour,
        )

        return ConfigCategory.createBuilder()
            .name(Component.translatable("joinboard.config.category.privacy"))
            .group(OptionGroup.createBuilder()
                .name(Component.translatable("joinboard.config.option.ip_hiding"))
                .description(OptionDescription.of(Component.translatable("joinboard.config.option.ip_hiding.description")))
                .option(hideAddressOption)
                .option(hideDirectConnectOption)
                .option(hiddenEditingOption)
                //.option(maskStyleOption)
                .build())
            .build()
    }
}