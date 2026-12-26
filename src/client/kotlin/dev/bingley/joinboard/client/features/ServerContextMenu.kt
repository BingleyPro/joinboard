package dev.bingley.joinboard.client.features

import com.mojang.blaze3d.platform.InputConstants
import dev.bingley.joinboard.client.data.Colour
import dev.bingley.joinboard.client.extension.ServerDataExtension
import dev.bingley.joinboard.client.gui.menu.ContextMenu
import dev.bingley.joinboard.client.gui.menu.ContextMenuItem
import dev.bingley.joinboard.client.gui.menu.ContextMenuRenderer
import dev.bingley.joinboard.client.manager.ServerMetadataManager
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList
import net.minecraft.network.chat.Component
import java.util.UUID

object ServerContextMenu {
    private val menu = ContextMenu()

    fun register() {
        ScreenEvents.AFTER_INIT.register { minecraft, screen, _, _ ->
            if (screen !is JoinMultiplayerScreen) return@register

            // Migrate old server metadata if needed
            ServerMetadataManager.migrateLegacyMetadata(screen.servers)

            menu.close()

            ScreenEvents.remove(screen).register {
                menu.close()
            }

            ScreenMouseEvents.beforeMouseScroll(screen).register { _, _, _, _, _ ->
                menu.close()
            }

            ScreenMouseEvents.allowMouseClick(screen).register click@{ _, event ->
                if (menu.handleClick(event)) return@click false

                // Ignore other clicks
                if (event.button() != InputConstants.MOUSE_BUTTON_RIGHT) {
                    return@click true
                }

                val serverList: ServerSelectionList =
                    screen.children().filterIsInstance<ServerSelectionList>().firstOrNull() ?: return@click true

                val clickedEntry = serverList.getChildAt(event.x, event.y).orElse(null)

                if (clickedEntry !is ServerSelectionList.OnlineServerEntry) return@click true

                val extension = clickedEntry.serverData as ServerDataExtension

                menu.open(event.x.toInt(), event.y.toInt(), createMenuItems(extension.`joinboard$getId`(), screen))

                serverList.selected = clickedEntry
                return@click false
            }

            ScreenEvents.afterExtract(screen).register { screen, graphics, mouseX, mouseY, _ ->
                if (!menu.isOpen) return@register

                menu.updatePosition(screen.width, screen.height)
                menu.updateHover(mouseX, mouseY, screen.width, screen.height)

                ContextMenuRenderer.render(menu, graphics, minecraft.font)
            }

            ScreenKeyboardEvents.allowKeyPress(screen).register { _, event ->
                if (event.isEscape && menu.isOpen) {
                    menu.close()
                    false
                } else {
                    true
                }
            }
        }
    }


    fun isMouseOverMenu(mouseX: Int, mouseY: Int): Boolean {
        return menu.isMouseOver(mouseX, mouseY)
    }

    private fun createMenuItems(id: UUID, screen: JoinMultiplayerScreen): List<ContextMenuItem> {
        val server = ServerMetadataManager.getOrCreateMetadata(id)

        val favouriteLabel = Component.translatable(if (server.favourite) "joinboard.menu.unfavourite" else "joinboard.menu.favourite")

        val colourItems = Colour.entries.map { colour ->
            ContextMenuItem(colour.displayName, colourSquare = colour, checked = server.colour == colour) {
                server.colour = colour
                ServerMetadataManager.save()
            }
        }

        return listOf(
            ContextMenuItem(Component.translatable("joinboard.menu.edit")) { input ->
                val editButton = screen.children().filterIsInstance<Button>().firstOrNull {
                    it.message == Component.translatable(
                        "selectServer.edit"
                    )
                }
                editButton?.onPress(input)
            },
            ContextMenuItem(favouriteLabel) {
                server.favourite = !server.favourite
                ServerMetadataManager.save()
            },
            ContextMenuItem(
                Component.translatable("joinboard.menu.set_colour"), items = colourItems +
                    ContextMenuItem(Component.translatable("joinboard.menu.remove")) {
                        server.colour = null
                        ServerMetadataManager.save()
                    }
                )
            )
    }
}