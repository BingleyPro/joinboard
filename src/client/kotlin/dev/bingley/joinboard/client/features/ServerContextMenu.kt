package dev.bingley.joinboard.client.features

import com.mojang.blaze3d.platform.InputConstants
import dev.bingley.joinboard.client.manager.ServerMetadataManager
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList
import net.minecraft.client.input.InputWithModifiers
import net.minecraft.network.chat.Component
import org.slf4j.LoggerFactory

object ServerContextMenu {
    private val LOGGER = LoggerFactory.getLogger("joinboard")
    private var menuItems = emptyList<ContextMenuItem>()

    private const val MENU_WIDTH = 100
    private const val ITEM_HEIGHT = 18
    private const val BORDER_WIDTH = 1

    var activeSubmenu: ContextMenuItem? = null

    data class ContextMenuItem (
        val label: String,
        val enabled: Boolean = true,
        val items: List<ContextMenuItem>? = null,
        val action: (InputWithModifiers) -> Unit
    )

    enum class MenuState {
        CLOSED, MAIN, COLOUR
    }

    fun register() {
        ScreenEvents.AFTER_INIT.register { minecraft, screen, _, _ ->
            if (screen !is JoinMultiplayerScreen) return@register

            var menuState = MenuState.CLOSED
            var menuX = 0
            var menuY = 0
            var selectedServer: ServerSelectionList.OnlineServerEntry? = null

            ScreenMouseEvents.allowMouseClick(screen).register click@{ _, event ->
                // Clicked inside open menu
                if (menuState != MenuState.CLOSED && isInsideMenu(event.x, event.y, menuX, menuY)) {
                    // Handle menu interaction
                    if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return@click false

                    val clickedItem = getItemAt(event.x.toInt(), event.y.toInt(), menuX, menuY) ?: return@click false

                    if (clickedItem.enabled) {
                        clickedItem.action(event)
                        menuState = MenuState.CLOSED
                        selectedServer = null
                    }

                    return@click false
                }

                // Clicked outside an open menu
                if (menuState != MenuState.CLOSED) {
                    menuState = MenuState.CLOSED
                    selectedServer = null

                    if (event.button() != InputConstants.MOUSE_BUTTON_RIGHT) {
                        return@click false
                    }
                }

                // Ignore other clicks
                if (event.button() != InputConstants.MOUSE_BUTTON_RIGHT) {
                    return@click true
                }

                val serverList: ServerSelectionList =
                    screen.children().filterIsInstance<ServerSelectionList>().firstOrNull() ?: return@click true

                val clickedEntry = serverList.getChildAt(event.x, event.y).orElse(null)

                if (clickedEntry !is ServerSelectionList.OnlineServerEntry) return@click true

                menuItems = createMenuItems(clickedEntry.serverData.ip, screen)

                menuState = MenuState.MAIN
                menuX = event.x.toInt()
                menuY = event.y.toInt()
                selectedServer = clickedEntry

                serverList.selected = selectedServer
                return@click false
            }

            ScreenEvents.afterExtract(screen).register { screen, graphics, mouseX, mouseY, _ ->
                if (menuState == MenuState.CLOSED) return@register

                val menuX = menuX.coerceIn(0, screen.width - MENU_WIDTH)
                val menuY = menuY.coerceIn(0, screen.height - getMenuHeight(menuItems))

                renderMenu(mouseX, mouseY, menuX, menuY, graphics, minecraft.font, screen, menuItems)
            }
        }
    }

    private fun isInsideMenu(mouseX: Double, mouseY: Double, menuX: Int, menuY: Int): Boolean {
        return mouseX.toInt() in menuX..<menuX + MENU_WIDTH && mouseY.toInt() in menuY..<menuY + getMenuHeight(menuItems)
    }

    private fun getItemAt(mouseX: Int, mouseY: Int, menuX: Int, menuY: Int): ContextMenuItem? {
        if (mouseX !in menuX..<menuX + MENU_WIDTH) return null
        if (mouseY !in menuY..<menuY + getMenuHeight(menuItems)) return null

        return menuItems.getOrNull(((mouseY - (menuY + BORDER_WIDTH)) / ITEM_HEIGHT))
    }

    private fun getMenuHeight(items: List<ContextMenuItem>): Int {
        return ITEM_HEIGHT * items.size + BORDER_WIDTH * 2
    }

    private fun createMenuItems(address: String, screen: JoinMultiplayerScreen): List<ContextMenuItem> {
        val server = ServerMetadataManager.getOrCreateMetadata(address)

        val favouriteLabel = if (server.favourite) "Unfavourite" else "Favourite"

        return listOf(
            ContextMenuItem("Edit") { input ->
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
            ContextMenuItem("Set Colour", enabled = true, items = listOf(
                ContextMenuItem("Red") {},
                ContextMenuItem("Blue") {},
                ContextMenuItem("Green") {},
                ContextMenuItem("Yellow") {},
            )) {
            }
        )
    }

    private fun renderMenu(mouseX: Int, mouseY: Int, menuX: Int, menuY: Int, graphics: GuiGraphicsExtractor, font: Font, screen: Screen, items: List<ContextMenuItem>) {
        val x2 = menuX + MENU_WIDTH
        val y2 = menuY + getMenuHeight(items)

        val hoveredItem = getItemAt(mouseX, mouseY, menuX, menuY)

        // Border
        graphics.fill(menuX, menuY, x2, y2,
            0xFF505050.toInt()
        )

        // Background
        graphics.fill(menuX + BORDER_WIDTH, menuY + BORDER_WIDTH, x2 - BORDER_WIDTH, y2 - BORDER_WIDTH,
            0xF0101010.toInt()
        )

        val ix1 = menuX + BORDER_WIDTH
        val ix2 = x2 - BORDER_WIDTH

        // Items
        items.forEachIndexed { index, item ->
            val iy1 = menuY + BORDER_WIDTH + index * ITEM_HEIGHT
            val iy2 = iy1 + ITEM_HEIGHT

            if (item == hoveredItem && item.enabled) {
                graphics.fill(ix1, iy1, ix2, iy2, 0x8055FFF0.toInt())

                if (item.items != null) {
                    val thisMenuHeight = ITEM_HEIGHT * item.items.size + BORDER_WIDTH * 2

                    val newY = iy1.coerceIn(0, screen.height - thisMenuHeight)

                    val newX = if (screen.width - (menuX + MENU_WIDTH) > MENU_WIDTH) {
                        // Enough room for menu on right
                        menuX + MENU_WIDTH

                    } else {
                        // Place menu on left
                        menuX - MENU_WIDTH
                    }

                    renderMenu(mouseX, mouseY, newX, newY, graphics, font, screen, item.items)
                }
            }

            val textColour = if (item.enabled) 0xFFFFFFFF.toInt() else 0xFF2A2A2F.toInt()

            graphics.text(font, item.label, ix1 + 6, iy1 + (ITEM_HEIGHT - font.lineHeight) / 2, textColour)
        }
    }
}