package dev.bingley.joinboard.client.gui.screens

import com.mojang.blaze3d.platform.InputConstants
import dev.bingley.joinboard.client.config.ConfigManager
import dev.bingley.joinboard.client.data.ServerHistoryEntry
import dev.bingley.joinboard.client.features.ServerHistory
import dev.bingley.joinboard.client.gui.components.ServerHistoryList
import dev.bingley.joinboard.client.gui.components.ServerHistoryListEntry
import dev.bingley.joinboard.client.gui.menu.ContextMenu
import dev.bingley.joinboard.client.gui.menu.ContextMenuItem
import dev.bingley.joinboard.client.gui.menu.ContextMenuRenderer
import dev.bingley.joinboard.client.manager.ServerHistoryManager
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.ConfirmScreen
import net.minecraft.client.gui.screens.ConnectScreen
import net.minecraft.client.gui.screens.ManageServerScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.multiplayer.ServerData
import net.minecraft.client.multiplayer.ServerList
import net.minecraft.client.multiplayer.resolver.ServerAddress
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component

class ServerHistoryScreen(
    private val parent: Screen
) : Screen(Component.translatable("joinboard.history.title")) {
    private lateinit var historyList: ServerHistoryList
    private lateinit var joinButton: Button
    private lateinit var clearButton: Button

    private val menu = ContextMenu()

    override fun init() {
        historyList = ServerHistoryList(minecraft, width, height - 72, 32) {
            !menu.isOpen
        }

        addRenderableWidget(historyList)

        joinButton = addRenderableWidget(
            Button.builder(Component.translatable("selectServer.select")) {
                historyList.selected?.let { joinServer(it.entry) }
            }
                .bounds(width / 2 - 154, height - 28, 100, 20)
                .build()
        )

        clearButton = addRenderableWidget(
            Button.builder(Component.translatable("joinboard.history.clear")) {
                clearConfirmation()
            }
                .bounds(width / 2 - 50, height - 28, 100, 20)
                .build()
        )

        addRenderableWidget(
            Button.builder(CommonComponents.GUI_BACK) {
                onClose()
            }
                .bounds(width / 2 + 54, height - 28, 100, 20)
                .build()
        )

        updateButtons()
    }

    override fun onClose() {
        minecraft.gui.setScreen(parent)
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, a)

        graphics.centeredText(font, title, width / 2, 15, 0xFFFFFFFF.toInt())

        if (historyList.children().isEmpty()) {
            graphics.centeredText(
                font,
                Component.translatable("joinboard.history.empty"),
                width / 2,
                height / 2 - 10,
                0xFFFFFFFF.toInt()
            )

            graphics.centeredText(
                font,
                Component.translatable("joinboard.history.empty.description"),
                width / 2,
                height / 2 + 4,
                0xFFAAAAAA.toInt()
            )
        }

        // Context menu
        if (!menu.isOpen || !ConfigManager.config.features.contextMenus) return

        menu.updatePosition(this.width, this.height)
        menu.updateHover(mouseX, mouseY, this.width, this.height)

        ContextMenuRenderer.render(menu, graphics, minecraft.font)
    }

    fun joinServer(entry: ServerHistoryEntry) {
        ServerHistory.beginAttempt(entry.address)

        ConnectScreen.startConnecting(
            this,
            minecraft,
            ServerAddress.parseString(entry.address),
            ServerData("", entry.address, ServerData.Type.OTHER),
            false,
            null
        )
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        if (menu.handleClick(event) && ConfigManager.config.features.contextMenus) return true

        val clickedEntry = historyList.getChildAt(event.x, event.y).orElse(null)

        if (clickedEntry is ServerHistoryListEntry) {
            when (event.button()) {
                InputConstants.MOUSE_BUTTON_LEFT -> {
                    if (doubleClick) {
                        joinServer(clickedEntry.entry)
                        return true
                    }
                }

                InputConstants.MOUSE_BUTTON_RIGHT -> {
                    historyList.selected = clickedEntry

                    // Open context menu
                    menu.open(event.x.toInt(), event.y.toInt(), createMenuItems(clickedEntry.entry))

                    return true
                }
            }
        }

        updateButtons()

        return super.mouseClicked(event, doubleClick)
    }

    override fun mouseScrolled(x: Double, y: Double, scrollX: Double, scrollY: Double): Boolean {
        if (menu.isOpen) {
            menu.close()
            return true
        }

        return super.mouseScrolled(x, y, scrollX, scrollY)
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        if (event.isEscape && menu.isOpen) {
            menu.close()
            return true
        }

        return super.keyPressed(event)
    }

    override fun removed() {
        menu.close()
        super.removed()
    }

    private fun createMenuItems(entry: ServerHistoryEntry): List<ContextMenuItem> {
        val persistenceLabel = Component.translatable(
            if (entry.persistent) "joinboard.menu.unpersistent" else "joinboard.menu.persistent"
        )

        val servers = ServerList(minecraft)
        servers.load()

        val alreadySaved = (0 until servers.size()).any {
            servers.get(it).ip == entry.address
        }

        val addToServerListOption = ContextMenuItem(Component.translatable("joinboard.menu.add_to_server_list")) {
            addServer(entry)
        }

        if (alreadySaved) {
            addToServerListOption.enabled = false
        }

        return listOf(
            ContextMenuItem(Component.translatable("joinboard.menu.join")) {
                joinServer(entry)
            },
            addToServerListOption,
            ContextMenuItem(Component.translatable("joinboard.menu.copy_address")) {
                minecraft.keyboardHandler.clipboard = entry.address
            },
            ContextMenuItem(persistenceLabel) {
                entry.persistent = !entry.persistent
                ServerHistoryManager.save()
                historyList.refresh()
                updateButtons()
            },
            ContextMenuItem(Component.translatable("joinboard.menu.remove")) {
                ServerHistoryManager.remove(entry)
                historyList.refresh()
                updateButtons()
            }
        )
    }

    private fun addServer(entry: ServerHistoryEntry) {
        val data = ServerData("", entry.address, ServerData.Type.OTHER)

        val screen = ManageServerScreen(this, Component.translatable("manageServer.add.title"), { confirmed ->
            if (confirmed) {
                val servers = ServerList(minecraft)
                servers.load()

                val existing = servers.unhide(data.ip)

                if (existing != null) {
                    existing.copyNameIconFrom(data)
                } else {
                    servers.add(data, false)
                }

                servers.save()
            }

            minecraft.gui.setScreen(this)
        }, data)

        minecraft.gui.setScreen(screen)

        updateButtons()
    }

    private fun clearConfirmation() {
        minecraft.gui.setScreen(
            ConfirmScreen(
                { confirmed ->
                    minecraft.gui.setScreen(this)

                    if (confirmed) {
                        ServerHistoryManager.clear()
                        historyList.refresh()
                    }
                },
                Component.translatable("joinboard.history.clear"),
                Component.translatable("joinboard.history.clear.description")
            )
        )

        updateButtons()
    }

    private fun updateButtons() {
        joinButton.active = historyList.selected != null
        clearButton.active = ServerHistoryManager.getEntries().any { !it.persistent }
    }
}