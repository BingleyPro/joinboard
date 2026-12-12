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
                .description(OptionDescription.of(Component.literal("The style to use for masking server addresses.")))
                .binding(
                    HANDLER.defaults().maskCharacter,
                    {HANDLER.instance().maskCharacter},
                    {newValue -> HANDLER.instance().maskCharacter = newValue})
                .controller {opt -> EnumControllerBuilder.create(opt)
                    .enumClass(MaskStyle::class.java)}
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
               .save {HANDLER.save()}
               .build()
               .generateScreen(parent)
        }
    }
}