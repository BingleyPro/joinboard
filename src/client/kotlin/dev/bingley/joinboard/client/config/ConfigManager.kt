package dev.bingley.joinboard.client.config

import dev.bingley.joinboard.client.config.categories.AdvancedCategory
import dev.bingley.joinboard.client.config.categories.AppearanceCategory
import dev.bingley.joinboard.client.config.categories.CustomisationCategory
import dev.bingley.joinboard.client.config.categories.GeneralCategory
import dev.bingley.joinboard.client.config.categories.PrivacyCategory
import dev.bingley.joinboard.client.gui.screens.JoinboardConfigScreen
import dev.bingley.joinboard.client.manager.ServerHistoryManager
import dev.isxander.yacl3.api.YetAnotherConfigLib
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

object ConfigManager {
    val config: JoinboardConfig
        get() = HANDLER.instance()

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
            .category(CustomisationCategory.create())
            .category(AdvancedCategory.create())
            .save {
                HANDLER.save()
                ServerHistoryManager.save()
            }
            .build()

        return JoinboardConfigScreen(config, parent)
    }
}