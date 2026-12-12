package dev.bingley.joinboard.client

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen

object JoinboardClient : ClientModInitializer {
	override fun onInitializeClient() {
		ScreenEvents.AFTER_INIT.register { client, screen, width, height ->
			if (screen is JoinMultiplayerScreen) {
				// Multiplayer screen opened?
                return@register
			}
		}
	}
}