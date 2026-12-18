package dev.bingley.joinboard.client.config

import dev.bingley.joinboard.client.config.categories.PrivacyCategory
import dev.bingley.joinboard.client.data.Colour
import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.OptionGroup
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler
import dev.isxander.yacl3.config.v2.api.SerialEntry
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder
import dev.isxander.yacl3.api.YetAnotherConfigLib
import dev.isxander.yacl3.api.controller.EnumControllerBuilder
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

class JoinboardConfig {
    @SerialEntry
    var hideServerAddresses = true

    @SerialEntry
    var hideDirectConnect = true

    @SerialEntry
    var allowHiddenEditing = false

    enum class MaskStyle {
       Asterisks, Bullets, Equals, Blank, Obfuscated
    }

    @SerialEntry
    var maskCharacter = MaskStyle.Asterisks

    @SerialEntry
    var showFavouriteStars = true

    @SerialEntry
    var showColourStrips = true

    @SerialEntry
    var colourStripWidth = 3

    @SerialEntry
    var accentColour = Colour.Turquoise

    @SerialEntry
    var combineJoinAttemptTooltips = true

    companion object {
        val HANDLER = ConfigClassHandler.createBuilder(
            JoinboardConfig::class.java
        )
            .id(Identifier.fromNamespaceAndPath("joinboard", "config"))
            .serializer { config ->
                GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().configDir.resolve("joinboard.json"))
                    .build()
            }
            .build()

        fun createScreen(parent: Screen): Screen {
            val maskStyleOption = Option.createBuilder<MaskStyle>()
                .name(Component.translatable("joinboard.config.mask_character_style"))
                .description { value ->
                    val image = when (value) {
                        MaskStyle.Asterisks -> "asterisks.png"
                        MaskStyle.Bullets -> "bullets.png"
                        MaskStyle.Equals -> "equals.png"
                        MaskStyle.Blank -> "blank.png"
                        MaskStyle.Obfuscated -> "obfuscated.png"
                    }

                    val builder = OptionDescription.createBuilder()
                        .text(Component.translatable("joinboard.config.mask_character_style.description"))

                    val identifier = Identifier.fromNamespaceAndPath(
                        "joinboard",
                        "config/mask_$image"
                    )

                    builder.image(identifier, 1976, 452)

                    builder.build()
                }
                .binding(
                    HANDLER.defaults().maskCharacter,
                    {HANDLER.instance().maskCharacter},
                    {newValue -> HANDLER.instance().maskCharacter = newValue})
                .controller {opt -> EnumControllerBuilder.create(opt)
                    .enumClass(MaskStyle::class.java)}
                .build()

            val showStarsOption = ConfigOptions.booleanOption(
                "show_favourite_stars",JoinboardConfig::showFavouriteStars
            )

            val showStripsOption = ConfigOptions.booleanOption(
                "show_colour_strips",JoinboardConfig::showColourStrips
            )

            val colourStripWidthOption = ConfigOptions.integerSliderOption(
                "colour_strip_width",JoinboardConfig::colourStripWidth, 1, 8, 1
            )

            val accentColourOption = Option.createBuilder<Colour>()
                .name(Component.translatable("joinboard.config.accent_colour"))
                .description(OptionDescription.of(Component.translatable("joinboard.config.accent_colour.description")))
                .binding(
                    HANDLER.defaults().accentColour,
                    {HANDLER.instance().accentColour},
                    {newValue -> HANDLER.instance().accentColour = newValue})
                .controller {opt -> EnumControllerBuilder.create(opt)
                    .enumClass(Colour::class.java)}
                .build()

           return YetAnotherConfigLib.createBuilder()
               .title(Component.translatable("joinboard.config.title"))
               .category(PrivacyCategory.create())
               .category(ConfigCategory.createBuilder()
                   .name(Component.translatable("joinboard.config.category.appearance"))
                   .group(OptionGroup.createBuilder()
                       .name(Component.translatable("joinboard.config.option.general"))
                       .description(OptionDescription.of(Component.translatable("joinboard.config.option.general.description")))
                       .option(accentColourOption)
                       .build())
                   .group(OptionGroup.createBuilder()
                       .name(Component.translatable("joinboard.config.option.favourite_stars"))
                       .option(showStarsOption)
                       .option(showStripsOption)
                       .option(colourStripWidthOption)
                       .build())
                   .build())
               .save {HANDLER.save()}
               .build()
               .generateScreen(parent)
        }
    }
}