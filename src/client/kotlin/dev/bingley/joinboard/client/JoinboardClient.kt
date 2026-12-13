package dev.bingley.joinboard.client

import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.features.AddressHider
import dev.bingley.joinboard.client.features.ServerContextMenu
import dev.bingley.joinboard.client.manager.ServerMetadataManager
import net.fabricmc.api.ClientModInitializer

object JoinboardClient : ClientModInitializer {
	override fun onInitializeClient() {
		// Load configuration
		JoinboardConfig.HANDLER.load()
		JoinboardConfig.HANDLER.save()

		// Load server metadata
		ServerMetadataManager.load()

		// Register features
		AddressHider.register()
		ServerContextMenu.register()
	}
}