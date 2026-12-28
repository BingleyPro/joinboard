package dev.bingley.joinboard.client.integration

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import dev.bingley.joinboard.client.config.ConfigManager
import dev.bingley.joinboard.client.config.JoinboardConfig

class ModMenuIntegration : ModMenuApi {
    override fun getModConfigScreenFactory(): ConfigScreenFactory<*> {
        return ConfigScreenFactory { parent ->
            ConfigManager.createScreen(parent)
        }
    }
}