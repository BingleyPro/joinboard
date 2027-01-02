package dev.bingley.joinboard.client.features

import com.mojang.blaze3d.platform.InputConstants
import dev.bingley.joinboard.client.config.ConfigManager
import dev.bingley.joinboard.client.data.Colour
import dev.bingley.joinboard.client.extension.ServerDataExtension
import dev.bingley.joinboard.client.gui.components.FolderListEntry
import dev.bingley.joinboard.client.gui.menu.ContextMenu
import dev.bingley.joinboard.client.gui.menu.ContextMenuItem
import dev.bingley.joinboard.client.gui.menu.ContextMenuRenderer
import dev.bingley.joinboard.client.gui.screens.ManageFolderScreen
import dev.bingley.joinboard.client.manager.ServerFolderManager
import dev.bingley.joinboard.client.manager.ServerMetadataManager
import dev.bingley.joinboard.client.manager.ServerOrderManager
import dev.bingley.joinboard.client.mixin.ServerSelectionListInvoker
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList
import net.minecraft.client.input.InputWithModifiers
import net.minecraft.network.chat.Component
import java.util.*

object ServerContextMenu {
    private val menu = ContextMenu()
    private val minecraft
        get() = Minecraft.getInstance()

    fun register() {
        ScreenEvents.AFTER_INIT.register { _, screen, _, _ ->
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
                if (menu.handleClick(event) || !ConfigManager.config.features.contextMenus) return@click false

                // Ignore other clicks
                if (event.button() != InputConstants.MOUSE_BUTTON_RIGHT) {
                    return@click true
                }

                val serverList: ServerSelectionList =
                    screen.children().filterIsInstance<ServerSelectionList>().firstOrNull() ?: return@click true

                if (!serverList.isMouseOver(event.x, event.y)) return@click true

                when (val clickedEntry = serverList.getChildAt(event.x, event.y).orElse(null)) {
                    is ServerSelectionList.OnlineServerEntry -> {
                        val extension = clickedEntry.serverData as ServerDataExtension

                        menu.open(
                            event.x.toInt(),
                            event.y.toInt(),
                            createServerMenuItems(extension.`joinboard$getId`(), screen)
                        )

                        serverList.selected = clickedEntry
                        return@click false
                    }

                    is FolderListEntry -> {
                        menu.open(
                            event.x.toInt(),
                            event.y.toInt(),
                            createFolderMenuItems(clickedEntry.folder.id, screen)
                        )

                        serverList.selected = clickedEntry
                        return@click false
                    }

                    null -> {
                        menu.open(event.x.toInt(), event.y.toInt(), createEmptyMenuItems(screen))
                        return@click false
                    }
                }

                return@click true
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

    private fun createServerMenuItems(id: UUID, screen: JoinMultiplayerScreen): List<ContextMenuItem> {
        val server = ServerMetadataManager.getOrCreateMetadata(id)

        val favouriteLabel =
            Component.translatable(if (server.favourite) "joinboard.menu.unfavourite" else "joinboard.menu.favourite")

        val colourItems = Colour.entries.map { colour ->
            ContextMenuItem(colour.displayName, colourSquare = colour, checked = server.colour == colour) {
                server.colour = colour
                ServerMetadataManager.save()
            }
        }

        val feature = ConfigManager.config.features.serverFolders
        if (feature) {

            val orderedFolders = ServerOrderManager.getOrder().mapNotNull { ServerFolderManager.getFolder(it) }

            val folderItems = orderedFolders.map { folder ->
                ContextMenuItem(
                    Component.literal(folder.name),
                    colourSquare = folder.colour,
                    checked = server.folderId == folder.id,
                    enabled = server.folderId != folder.id
                ) {
                    ServerMetadataManager.setFolder(server.id, folder.id)
                    refreshEntries(screen)
                }
            }


            val folderOption = if (server.folderId == null) {
                ContextMenuItem(Component.translatable("joinboard.menu.create_folder_with_server")) {
                    minecraft.gui.setScreen(ManageFolderScreen(screen, serverIds = listOf(id)) {
                        refreshEntries(screen)
                    })
                }
            } else {
                ContextMenuItem(Component.translatable("joinboard.menu.remove_from_folder")) {
                    ServerMetadataManager.setFolder(server.id, null)
                    refreshEntries(screen)
                }
            }

            return listOf(
                ContextMenuItem(Component.translatable("joinboard.menu.edit")) { input ->
                    pressVanillaButton(screen, "selectServer.edit", input)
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
                ),
                ContextMenuItem(
                    Component.translatable("joinboard.menu.move_to_folder"),
                    items = folderItems,
                    enabled = folderItems.isNotEmpty()
                ),
                folderOption)

        } else {

            return listOf(
                ContextMenuItem(Component.translatable("joinboard.menu.edit")) { input ->
                    pressVanillaButton(screen, "selectServer.edit", input)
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
                ))
        }
    }

    private fun createEmptyMenuItems(screen: JoinMultiplayerScreen): List<ContextMenuItem> {
        return listOf(
            ContextMenuItem(Component.translatable("joinboard.menu.create_folder")) {
                minecraft.gui.setScreen(ManageFolderScreen(screen) {
                    refreshEntries(screen)
                })
            },
            ContextMenuItem(Component.translatable("selectServer.add")) { input ->
                pressVanillaButton(screen, "selectServer.add", input)
            },
            ContextMenuItem(Component.translatable("selectServer.refresh")) { input ->
                pressVanillaButton(screen, "selectServer.refresh", input)
            }
        )
    }

    private fun createFolderMenuItems(id: UUID, screen: JoinMultiplayerScreen): List<ContextMenuItem> {
        val folder = ServerFolderManager.getFolder(id) ?: return listOf()

        val collapseLabel =
            Component.translatable(if (folder.collapsed) "joinboard.menu.expand" else "joinboard.menu.collapse")

        val colourItems = Colour.entries.map { colour ->
            ContextMenuItem(colour.displayName, colourSquare = colour, checked = folder.colour == colour) {
                ServerFolderManager.setColour(id, colour)
            }
        }

        return listOf(
            ContextMenuItem(collapseLabel) {
                ServerFolderManager.toggleCollapsed(id)
                refreshEntries(screen)
            },
            ContextMenuItem(Component.translatable("joinboard.menu.edit_folder")) {
                minecraft.gui.setScreen(ManageFolderScreen(screen, folder = folder) {
                    refreshEntries(screen)
                })
            },
            ContextMenuItem(
                Component.translatable("joinboard.menu.set_colour"), items = colourItems +
                        ContextMenuItem(Component.translatable("joinboard.menu.remove")) {
                            ServerFolderManager.setColour(id, null)
                        }
            ),
            ContextMenuItem(Component.translatable("joinboard.menu.delete_folder")) {
                ServerFolderManager.deleteFolder(id)
                refreshEntries(screen)
            }
        )
    }

    private fun pressVanillaButton(screen: JoinMultiplayerScreen, translationKey: String, input: InputWithModifiers) {
        val button = screen.children().filterIsInstance<Button>().firstOrNull {
            it.message == Component.translatable(
                translationKey
            )
        }
        button?.onPress(input)
    }

    fun refreshEntries(screen: JoinMultiplayerScreen) {
        val list = screen.children()
            .filterIsInstance<ServerSelectionList>()
            .firstOrNull() ?: return

        (list as ServerSelectionListInvoker).`joinboard$refreshEntries`()
    }
}