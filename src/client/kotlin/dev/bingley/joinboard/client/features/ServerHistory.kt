package dev.bingley.joinboard.client.features

import dev.bingley.joinboard.client.config.ConfigManager
import dev.bingley.joinboard.client.data.ServerJoinResult
import dev.bingley.joinboard.client.gui.screens.ServerHistoryScreen
import dev.bingley.joinboard.client.manager.ServerHistoryManager
import dev.bingley.joinboard.client.mixin.ConnectScreenAccessor
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.Screens
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.SpriteIconButton
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.screens.ConnectScreen
import net.minecraft.client.gui.screens.DisconnectedScreen
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

object ServerHistory {
    private var pendingAddress: String? = null

    private val historyIcon = Identifier.fromNamespaceAndPath("joinboard", "history_icon")

    fun register() {
        ClientPlayConnectionEvents.JOIN.register { listener, _, _ ->
            val address = listener.serverData?.ip

            if (address != null && address == pendingAddress) {
                completeAttempt(ServerJoinResult.SUCCESS)
            } else {
                pendingAddress = null
            }
        }

        ScreenEvents.AFTER_INIT.register { _, screen, _, _ ->
            if (pendingAddress == null) return@register

            when (screen) {
                is ConnectScreen -> {
                    ScreenEvents.remove(screen).register { removedScreen ->
                        val accessor = removedScreen as ConnectScreenAccessor
                        if (accessor.`joinboard$isAborted`()) {
                            cancelAttempt()
                        }
                    }
                }

                is DisconnectedScreen -> completeAttempt(ServerJoinResult.FAIL)
            }
        }

        ScreenEvents.AFTER_INIT.register { minecraft, screen, _, _ ->
            if (screen !is JoinMultiplayerScreen) return@register
            if (!ConfigManager.config.features.serverHistory) return@register

            val editButton = screen.children()
                .filterIsInstance<Button>()
                .firstOrNull {
                    it.message.contents == Component.translatable("selectServer.edit").contents
                } ?: return@register

            var historyButton = Screens.getWidgets(screen)
                .filterIsInstance<Button>()
                .firstOrNull {
                    it.message.contents == Component.translatable("joinboard.history.title").contents
                }

            if (historyButton == null) {
                historyButton = SpriteIconButton.builder(Component.translatable("joinboard.history.title"), {
                    minecraft.gui.setScreen(ServerHistoryScreen(screen))
                }, true)
                    .sprite(historyIcon, 12, 12)
                    .size(editButton.height, editButton.height)
                    .build()

                Screens.getWidgets(screen).add(historyButton)

                historyButton.setTooltip(
                    Tooltip.create(
                        Component.translatable("joinboard.history.tooltip")
                    )
                )
            }

            historyButton.setPosition(
                editButton.x - editButton.height - 4,
                editButton.y
            )
        }
    }

    fun beginAttempt(address: String) {
        pendingAddress = address
    }

    fun completeAttempt(result: ServerJoinResult) {
        val address = pendingAddress ?: return
        pendingAddress = null

        ServerHistoryManager.recordAttempt(address, result)
    }

    fun cancelAttempt() {
        completeAttempt(ServerJoinResult.ABORTED)
    }
}