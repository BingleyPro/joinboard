package dev.bingley.joinboard.client.config

import dev.bingley.joinboard.client.config.data.*
import dev.isxander.yacl3.config.v2.api.SerialEntry

@SerialEntry
class JoinboardConfig {
    var features = FeaturesConfig()
    var appearance = AppearanceConfig()

    var serverHistory = ServerHistoryConfig()
    var addressMasking = AddressMaskingConfig()
    var serverFolders = ServerFoldersConfig()
    var serverCustomisation = ServerCustomisationConfig()
    var contextMenus = ContextMenusConfig()

    var advanced = AdvancedConfig()
}