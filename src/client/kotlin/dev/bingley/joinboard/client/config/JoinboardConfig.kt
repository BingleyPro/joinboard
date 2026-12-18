package dev.bingley.joinboard.client.config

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
            val hideAddressOption = Option.createBuilder<Boolean>()
            .name(Component.translatable("joinboard.config.hide_addresses"))
                .description(OptionDescription.of(Component.translatable("joinboard.config.hide_addresses.description")))
                .binding(
                    HANDLER.defaults().hideServerAddresses,
                    {HANDLER.instance().hideServerAddresses},
                    {newValue -> HANDLER.instance().hideServerAddresses = newValue})
                .controller(TickBoxControllerBuilder::create)
                .build()

            val hideDirectConnectOption = Option.createBuilder<Boolean>()
                .name(Component.translatable("joinboard.config.hide_dc_addresses"))
                .description(OptionDescription.of(Component.translatable("joinboard.config.hide_dc_addresses.description")))
                .binding(
                    HANDLER.defaults().hideDirectConnect,
                    {HANDLER.instance().hideDirectConnect},
                    {newValue -> HANDLER.instance().hideDirectConnect = newValue})
                .controller(TickBoxControllerBuilder::create)
                .build()

            val hiddenEditingOption = Option.createBuilder<Boolean>()
                .name(Component.translatable("joinboard.config.allow_hidden_editing"))
                .description(OptionDescription.of(Component.translatable("joinboard.config.allow_hidden_editing.description")))
                .binding(
                    HANDLER.defaults().allowHiddenEditing,
                    {HANDLER.instance().allowHiddenEditing},
                    {newValue -> HANDLER.instance().allowHiddenEditing = newValue})
                .controller(TickBoxControllerBuilder::create)
                .build()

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

            val showStarsOption = Option.createBuilder<Boolean>()
                .name(Component.translatable("joinboard.config.show_favourite_stars"))
                .description(OptionDescription.of(Component.translatable("joinboard.config.show_favourite_stars.description")))
                .binding(
                    HANDLER.defaults().showFavouriteStars,
                    {HANDLER.instance().showFavouriteStars},
                    {newValue -> HANDLER.instance().showFavouriteStars = newValue})
                .controller(TickBoxControllerBuilder::create)
                .build()

            val showStripsOption = Option.createBuilder<Boolean>()
                .name(Component.translatable("joinboard.config.show_colour_strips"))
                .description(OptionDescription.of(Component.translatable("joinboard.config.show_colour_strips.description")))
                .binding(
                    HANDLER.defaults().showColourStrips,
                    {HANDLER.instance().showColourStrips},
                    {newValue -> HANDLER.instance().showColourStrips = newValue})
                .controller(TickBoxControllerBuilder::create)
                .build()

            val colourStripWidthOption = Option.createBuilder<Int>()
                .name(Component.translatable("joinboard.config.colour_strip_width"))
                .description(OptionDescription.of(Component.translatable("joinboard.config.colour_strip_width.description")))
                .binding(
                    HANDLER.defaults().colourStripWidth,
                    {HANDLER.instance().colourStripWidth},
                    {newValue -> HANDLER.instance().colourStripWidth = newValue})
                .controller {opt -> IntegerSliderControllerBuilder.create(opt)
                    .range(1, 8)
                    .step(1)
                }
                .build()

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
               .category(ConfigCategory.createBuilder()
                   .name(Component.translatable("joinboard.config.category.privacy"))
                   .group(OptionGroup.createBuilder()
                       .name(Component.translatable("joinboard.config.option.ip_hiding"))
                       .description(OptionDescription.of(Component.translatable("joinboard.config.option.ip_hiding.description")))
                       .option(hideAddressOption)
                       .option(hideDirectConnectOption)
                       .option(hiddenEditingOption)
                       .option(maskStyleOption)
                       .build())
                   .build())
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