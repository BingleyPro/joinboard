package dev.bingley.joinboard.client.config.categories

import dev.bingley.joinboard.client.config.ConfigOptions
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.config.JoinboardConfig.MaskStyle
import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.OptionGroup
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

object PrivacyCategory {
    fun create(): ConfigCategory {
        val hideAddressOption = ConfigOptions.booleanOption(
            "hide_addresses", JoinboardConfig::hideServerAddresses
        )

        val hideDirectConnectOption = ConfigOptions.booleanOption(
            "hide_dc_addresses", JoinboardConfig::hideDirectConnect
        )

        val hiddenEditingOption = ConfigOptions.booleanOption(
            "allow_hidden_editing", JoinboardConfig::allowHiddenEditing
        )

        val maskStyleOption = ConfigOptions.enumOption(
            "mask_character_style",
            JoinboardConfig::maskCharacter,
            JoinboardConfig.MaskStyle::class.java
        ) { value ->
            val image = "${value.name.lowercase()}.png"

            val builder = OptionDescription.createBuilder()
                .text(Component.translatable("joinboard.config.mask_character_style.description"))

            val identifier = Identifier.fromNamespaceAndPath(
                "joinboard",
                "config/mask_$image"
            )

            builder.image(identifier, 1976, 452)

            builder.build()
        }

        return ConfigCategory.createBuilder()
            .name(Component.translatable("joinboard.config.category.privacy"))
            .group(
                OptionGroup.createBuilder()
                    .name(Component.translatable("joinboard.config.option.ip_hiding"))
                    .description(OptionDescription.of(Component.translatable("joinboard.config.option.ip_hiding.description")))
                    .option(hideAddressOption)
                    .option(hideDirectConnectOption)
                    .option(hiddenEditingOption)
                    .option(maskStyleOption)
                    .build()
            )
            .build()
    }
}