package dev.bingley.joinboard.client.features

import ca.weblite.objc.Client
import dev.bingley.joinboard.client.data.ServerJoinResult
import dev.bingley.joinboard.client.manager.ServerHistoryManager
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.minecraft.client.gui.screens.DisconnectedScreen
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen

object ServerHistory {
    private var pendingAddress: String? = null

    fun register() {
        ClientPlayConnectionEvents.JOIN.register { listener, _, _ ->
            val address = listener.serverData?.ip

            if (address != null && address == pendingAddress) {
                completeAttempt(ServerJoinResult.SUCCESS)
            } else {
                cancelAttempt()
            }
        }

        ScreenEvents.AFTER_INIT.register { _, screen, _, _ ->
            if (pendingAddress == null) return@register

            when (screen) {
                is DisconnectedScreen -> completeAttempt(ServerJoinResult.FAIL)
                is JoinMultiplayerScreen -> cancelAttempt()
            }
        }

    }

    fun beginAttempt(address: String) {
        pendingAddress = address
    }

    fun completeAttempt(result: ServerJoinResult) {
        val address = pendingAddress ?: return

        ServerHistoryManager.recordAttempt(address, result)
        pendingAddress = null
    }

    fun cancelAttempt() {
        pendingAddress = null
    }
}