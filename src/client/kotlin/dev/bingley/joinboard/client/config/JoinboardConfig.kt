package dev.bingley.joinboard.client.config

import dev.bingley.joinboard.client.config.data.AddressMaskingConfig
import dev.bingley.joinboard.client.config.data.AdvancedConfig
import dev.bingley.joinboard.client.config.data.AppearanceConfig
import dev.bingley.joinboard.client.config.data.ContextMenusConfig
import dev.bingley.joinboard.client.config.data.FeaturesConfig
import dev.bingley.joinboard.client.config.data.ServerCustomisationConfig
import dev.bingley.joinboard.client.config.data.ServerFoldersConfig
import dev.bingley.joinboard.client.config.data.ServerHistoryConfig
import dev.isxander.yacl3.config.v2.api.SerialEntry

@SerialEntry
class JoinboardConfig {
    val features = FeaturesConfig()
    val appearance = AppearanceConfig()

    val serverHistory = ServerHistoryConfig()
    val addressMasking = AddressMaskingConfig()
    val serverFolders = ServerFoldersConfig()
    val serverCustomisation = ServerCustomisationConfig()
    val contextMenus = ContextMenusConfig()
    var advanced = AdvancedConfig()
}