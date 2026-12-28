package dev.bingley.joinboard.client.config.groups

import dev.bingley.joinboard.client.config.ConfigOptions
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.config.data.AppearanceConfig
import dev.bingley.joinboard.client.data.Colour
import dev.isxander.yacl3.api.OptionGroup
import net.minecraft.network.chat.Component

object AppearanceGroup {
    private val options = ConfigOptions(
        JoinboardConfig::appearance,
        "appearance"
    )

    fun create(): OptionGroup {
        val accentColour = options.enumOption(
            "accent_colour",
            AppearanceConfig::accentColour,
            Colour::class.java
        )

        return OptionGroup.createBuilder()
            .name(Component.translatable("joinboard.config.group.appearance"))
            .option(accentColour)
            .build()
    }
}