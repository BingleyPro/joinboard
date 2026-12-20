package dev.bingley.joinboard.client.config

import dev.bingley.joinboard.client.config.categories.PrivacyCategory
import dev.bingley.joinboard.client.config.categories.AppearanceCategory
import dev.bingley.joinboard.client.config.categories.GeneralCategory
import dev.bingley.joinboard.client.data.Colour
import dev.bingley.joinboard.client.gui.screens.JoinboardConfigScreen
import dev.bingley.joinboard.client.manager.ServerHistoryManager
import dev.isxander.yacl3.api.YetAnotherConfigLib
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler
import dev.isxander.yacl3.config.v2.api.SerialEntry
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder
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

    // History
    @SerialEntry
    var recordHistory = true

    @SerialEntry
    var recordFailedAttempts = true

    @SerialEntry
    var recordAbortedAttempts = true

    @SerialEntry
    var maxHistoryEntries: Int = 50

    @SerialEntry
    var maxTooltipAttemptLength: Int = 10

    @SerialEntry
    var alwaysCombineTooltipAttempts = false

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
            val config = YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("joinboard.config.title"))
                .category(GeneralCategory.create())
                .category(PrivacyCategory.create())
                .category(AppearanceCategory.create())
                .save {
                    HANDLER.save()
                    ServerHistoryManager.save()
                }
                .build()

            return JoinboardConfigScreen(config, parent)
        }
    }
}