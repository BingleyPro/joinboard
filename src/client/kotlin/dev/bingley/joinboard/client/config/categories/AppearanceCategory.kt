package dev.bingley.joinboard.client.config.categories

import dev.bingley.joinboard.client.config.ConfigOptions
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.data.Colour
import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.OptionGroup
import net.minecraft.network.chat.Component

object AppearanceCategory {
    fun create(): ConfigCategory {
        val showStarsOption = ConfigOptions.booleanOption(
            "show_favourite_stars", JoinboardConfig::showFavouriteStars
        )

        val showStripsOption = ConfigOptions.booleanOption(
            "show_colour_strips", JoinboardConfig::showColourStrips
        )

        val colourStripWidthOption = ConfigOptions.integerSliderOption(
            "colour_strip_width", JoinboardConfig::colourStripWidth, 1, 8
        )

        val accentColourOption = ConfigOptions.enumOption(
            "accent_colour",
            JoinboardConfig::accentColour,
            Colour::class.java
        )

        return ConfigCategory.createBuilder()
            .name(Component.translatable("joinboard.config.category.appearance"))
            .group(
                OptionGroup.createBuilder()
                    .name(Component.translatable("joinboard.config.option.general"))
                    .description(OptionDescription.of(Component.translatable("joinboard.config.option.general.description")))
                    .option(accentColourOption)
                    .build()
            )
            .group(
                OptionGroup.createBuilder()
                    .name(Component.translatable("joinboard.config.option.favourite_stars"))
                    .option(showStarsOption)
                    .option(showStripsOption)
                    .option(colourStripWidthOption)
                    .build()
            )
            .build()
    }
}