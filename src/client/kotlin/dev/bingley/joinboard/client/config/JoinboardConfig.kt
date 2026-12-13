package dev.bingley.joinboard.client.config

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

    enum class Colour(val hex: String) {
        Red("#FF5555"),
        Blue("#5555FF"),
        Yellow("#FFFF55"),
        Green("#55FF55"),
        Turquoise("#55FFF0");

        val rgb: Int
            get() = hex.removePrefix("#").toInt(16)

        val opaque: Int
            get() = 0xFF000000.toInt() or rgb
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
            .name(Component.literal("Hide Server Addresses"))
                .description(OptionDescription.of(Component.literal("Whether server addresses should be hidden by default when viewing them.")))
                .binding(
                    HANDLER.defaults().hideServerAddresses,
                    {HANDLER.instance().hideServerAddresses},
                    {newValue -> HANDLER.instance().hideServerAddresses = newValue})
                .controller(TickBoxControllerBuilder::create)
                .build()

            val hideDirectConnectOption = Option.createBuilder<Boolean>()
                .name(Component.literal("Hide Direct Connection Server Addresses"))
                .description(OptionDescription.of(Component.literal("Whether server addresses on the direct connection should be hidden by default when viewing them.")))
                .binding(
                    HANDLER.defaults().hideDirectConnect,
                    {HANDLER.instance().hideDirectConnect},
                    {newValue -> HANDLER.instance().hideDirectConnect = newValue})
                .controller(TickBoxControllerBuilder::create)
                .build()

            val hiddenEditingOption = Option.createBuilder<Boolean>()
                .name(Component.literal("Allow Hidden Editing"))
                .description(OptionDescription.of(Component.literal("Whether server addresses can be edited when hidden.")))
                .binding(
                    HANDLER.defaults().allowHiddenEditing,
                    {HANDLER.instance().allowHiddenEditing},
                    {newValue -> HANDLER.instance().allowHiddenEditing = newValue})
                .controller(TickBoxControllerBuilder::create)
                .build()

            val maskStyleOption = Option.createBuilder<MaskStyle>()
                .name(Component.literal("Masking Character Style"))
                .description { value ->
                    val image = when (value) {
                        MaskStyle.Asterisks -> "asterisks.png"
                        MaskStyle.Bullets -> "bullets.png"
                        MaskStyle.Equals -> "equals.png"
                        MaskStyle.Blank -> "blank.png"
                        MaskStyle.Obfuscated -> "obfuscated.png"
                    }

                    val builder = OptionDescription.createBuilder()
                        .text(Component.literal("The style of masking to use for hidden server addresses."))

                    val identifier = Identifier.fromNamespaceAndPath(
                        "joinboard",
                        "config/mask_$image"
                    )

                    if (false) {
                        builder.webpImage(identifier)
                    } else {
                        builder.image(identifier, 1976, 452)
                    }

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
                .name(Component.literal("Show Favourite Stars"))
                .description(OptionDescription.of(Component.literal("Shows stars next to favourite servers.")))
                .binding(
                    HANDLER.defaults().showFavouriteStars,
                    {HANDLER.instance().showFavouriteStars},
                    {newValue -> HANDLER.instance().showFavouriteStars = newValue})
                .controller(TickBoxControllerBuilder::create)
                .build()

            val showStripsOption = Option.createBuilder<Boolean>()
                .name(Component.literal("Show Colour Strips"))
                .description(OptionDescription.of(Component.literal("Shows colour strips next to servers.")))
                .binding(
                    HANDLER.defaults().showColourStrips,
                    {HANDLER.instance().showColourStrips},
                    {newValue -> HANDLER.instance().showColourStrips = newValue})
                .controller(TickBoxControllerBuilder::create)
                .build()

            val colourStripWidthOption = Option.createBuilder<Int>()
                .name(Component.literal("Colour Strip Width"))
                .description(OptionDescription.of(Component.literal("The width of the colour strip next to servers, in pixels.")))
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
                .name(Component.literal("Accent Colour"))
                .description(OptionDescription.of(Component.literal("The accent colour used in various places.")))
                .binding(
                    HANDLER.defaults().accentColour,
                    {HANDLER.instance().accentColour},
                    {newValue -> HANDLER.instance().accentColour = newValue})
                .controller {opt -> EnumControllerBuilder.create(opt)
                    .enumClass(Colour::class.java)}
                .build()

           return YetAnotherConfigLib.createBuilder()
               .title(Component.literal("Joinboard Settings"))
               .category(ConfigCategory.createBuilder()
                   .name(Component.literal("Privacy"))
                   .tooltip(Component.literal("Privacy settings"))
                   .group(OptionGroup.createBuilder()
                       .name(Component.literal("IP Hiding"))
                       .description(OptionDescription.of(Component.literal("Description here")))
                       .option(hideAddressOption)
                       .option(hideDirectConnectOption)
                       .option(hiddenEditingOption)
                       .option(maskStyleOption)
                       .build())
                   .build())
               .category(ConfigCategory.createBuilder()
                   .name(Component.literal("Appearance"))
                   .group(OptionGroup.createBuilder()
                       .name(Component.literal("General"))
                       .description(OptionDescription.of(Component.literal("General appearance settings")))
                       .option(accentColourOption)
                       .build())
                   .group(OptionGroup.createBuilder()
                       .name(Component.literal("Favourite/Stars"))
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