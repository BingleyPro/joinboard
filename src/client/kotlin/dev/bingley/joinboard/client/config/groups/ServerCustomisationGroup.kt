package dev.bingley.joinboard.client.config.groups

import dev.bingley.joinboard.client.config.ConfigOptions
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.config.data.AppearanceConfig
import dev.bingley.joinboard.client.config.data.ServerCustomisationConfig
import dev.bingley.joinboard.client.data.Colour
import dev.isxander.yacl3.api.OptionGroup
import net.minecraft.network.chat.Component

object ServerCustomisationGroup {
    private val options = ConfigOptions(
        JoinboardConfig::serverCustomisation,
        "server_customisation"
    )

    fun create(): OptionGroup {
        val showFavouriteStars = options.booleanOption(
            "show_favourite_stars",
            ServerCustomisationConfig::showFavouriteStars
        )

        val showColourStrips = options.booleanOption(
            "show_colour_strips",
            ServerCustomisationConfig::showColourStrips
        )

        val colourStripWidth = options.integerSliderOption(
            "colour_strip_width",
            ServerCustomisationConfig::colourStripWidth,
            1, 8, 1
        )

        return OptionGroup.createBuilder()
            .name(Component.translatable("joinboard.config.group.server_customisation"))
            .option(showFavouriteStars)
            .option(showColourStrips)
            .option(colourStripWidth)
            .build()
    }
}