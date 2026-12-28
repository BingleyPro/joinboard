package dev.bingley.joinboard.client

import dev.bingley.joinboard.client.config.ConfigManager
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.features.AddressHider
import dev.bingley.joinboard.client.features.ServerContextMenu
import dev.bingley.joinboard.client.features.ServerHistory
import dev.bingley.joinboard.client.manager.ServerFolderManager
import dev.bingley.joinboard.client.manager.ServerHistoryManager
import dev.bingley.joinboard.client.manager.ServerMetadataManager
import dev.bingley.joinboard.client.manager.ServerOrderManager
import net.fabricmc.api.ClientModInitializer

object JoinboardClient : ClientModInitializer {
	override fun onInitializeClient() {
		// Load configuration
		ConfigManager.HANDLER.load()
		ConfigManager.HANDLER.save()

		// Load data
		ServerMetadataManager.load()
		ServerHistoryManager.load()
		ServerFolderManager.load()
		ServerOrderManager.load()

		// Register features
		AddressHider.register()
		ServerContextMenu.register()
		ServerHistory.register()
	}
}