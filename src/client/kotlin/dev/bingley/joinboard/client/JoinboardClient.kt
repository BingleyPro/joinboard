package dev.bingley.joinboard.client

import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.features.AddressHider
import net.fabricmc.api.ClientModInitializer

object JoinboardClient : ClientModInitializer {
	override fun onInitializeClient() {
		AddressHider.register()

		JoinboardConfig.HANDLER.load()
		JoinboardConfig.HANDLER.save()
	}
}