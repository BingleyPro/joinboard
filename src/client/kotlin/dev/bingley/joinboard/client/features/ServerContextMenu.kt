package dev.bingley.joinboard.client.features

import com.mojang.blaze3d.platform.InputConstants
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.manager.ServerMetadataManager
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList
import net.minecraft.client.input.InputWithModifiers
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

object ServerContextMenu {
    private var menuItems = emptyList<ContextMenuItem>()

    // Constants
    private const val MENU_WIDTH = 100
    private const val ITEM_HEIGHT = 18
    private const val BORDER_WIDTH = 1

    private val ARROW = Identifier.fromNamespaceAndPath("joinboard", "submenu_arrow")

    private var activeSubmenu: Submenu? = null

    private val config = JoinboardConfig.HANDLER.instance()

    data class ContextMenuItem(
        val label: String,
        val enabled: Boolean = true,
        val checked: Boolean = false,
        val items: List<ContextMenuItem>? = null,
        val colourSquare: JoinboardConfig.Colour? = null,
        val action: (InputWithModifiers) -> Unit
    )

    data class Submenu(
        val parent: ContextMenuItem,
        val x: Int,
        val y: Int
    )

    enum class MenuState {
        CLOSED, MAIN
    }

    private var menuState = MenuState.CLOSED
    private var menuX = 0
    private var menuY = 0

    fun register() {
        ScreenEvents.AFTER_INIT.register { minecraft, screen, _, _ ->
            if (screen !is JoinMultiplayerScreen) return@register

            ScreenMouseEvents.allowMouseClick(screen).register click@{ _, event ->
                if (menuState != MenuState.CLOSED) {
                    val clickedSubmenuItem = activeSubmenu?.let { (parent, x, y) ->
                        parent.items?.let { getItemAt(event.x.toInt(), event.y.toInt(), x, y, it) }
                    }

                    val clickedMainItem =
                        getItemAt(event.x.toInt(), event.y.toInt(), menuX, menuY, menuItems)

                    val clickedItem = clickedSubmenuItem ?: clickedMainItem

                    if (clickedItem != null) {
                        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return@click false

                        if (clickedItem.enabled && clickedItem.items == null) {
                            clickedItem.action(event)
                            closeMenu()
                        }

                        return@click false
                    }

                    // Clicked outside both menus
                    closeMenu()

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

                serverList.selected = clickedEntry
                return@click false
            }

            ScreenEvents.afterExtract(screen).register { screen, graphics, mouseX, mouseY, _ ->
                if (menuState == MenuState.CLOSED) return@register

                menuX = menuX.coerceIn(0, screen.width - MENU_WIDTH)
                menuY = menuY.coerceIn(0, screen.height - getMenuHeight(menuItems))

                renderMenu(mouseX, mouseY, menuX, menuY, graphics, minecraft.font, screen, menuItems)
            }

            ScreenKeyboardEvents.allowKeyPress(screen).register { _, event ->
                if (event.isEscape && menuState == MenuState.MAIN) {
                    closeMenu()
                    false
                } else {
                    true
                }
            }
        }
    }

    private fun getItemAt(
        mouseX: Int,
        mouseY: Int,
        menuX: Int,
        menuY: Int,
        items: List<ContextMenuItem>
    ): ContextMenuItem? {
        if (mouseX !in menuX..<menuX + MENU_WIDTH) return null
        if (mouseY !in menuY..<menuY + getMenuHeight(items)) return null

        return items.getOrNull(((mouseY - (menuY + BORDER_WIDTH)) / ITEM_HEIGHT))
    }

    fun isMouseOverMenu(mouseX: Int, mouseY: Int): Boolean {
        if (menuState == MenuState.CLOSED) return false

        if (mouseX in menuX..<menuX + MENU_WIDTH && mouseY in menuY..<menuY + getMenuHeight(menuItems)) {
            return true
        }

        val submenu = activeSubmenu ?: return false

        return(submenu.parent.items != null && mouseX in submenu.x..<submenu.x + MENU_WIDTH && mouseY in submenu.y..<submenu.y + getMenuHeight(submenu.parent.items))
    }

    private fun getMenuHeight(items: List<ContextMenuItem>): Int {
        return ITEM_HEIGHT * items.size + BORDER_WIDTH * 2
    }

    private fun closeMenu() {
        menuState = MenuState.CLOSED
        activeSubmenu = null
    }

    private fun createMenuItems(address: String, screen: JoinMultiplayerScreen): List<ContextMenuItem> {
        val server = ServerMetadataManager.getOrCreateMetadata(address)

        val favouriteLabel = if (server.favourite) "Unfavourite" else "Favourite"

        val colourItems = JoinboardConfig.Colour.entries.map { colour ->
            ContextMenuItem(colour.name, colourSquare = colour, checked = server.colour == colour) {
                server.colour = colour
                ServerMetadataManager.save()
            }
        }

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
            ContextMenuItem(
                "Set Colour", items = colourItems +
                    ContextMenuItem("Remove") {
                        server.colour = null
                        ServerMetadataManager.save()
                    }
                ) {}
            )
    }

    private fun renderMenu(
        mouseX: Int,
        mouseY: Int,
        menuX: Int,
        menuY: Int,
        graphics: GuiGraphicsExtractor,
        font: Font,
        screen: Screen,
        items: List<ContextMenuItem>,
        isSubmenu: Boolean = false
    ) {
        val x2 = menuX + MENU_WIDTH
        val y2 = menuY + getMenuHeight(items)

        val hoveredItem = getItemAt(mouseX, mouseY, menuX, menuY, items)

        // Border
        graphics.fill(
            menuX, menuY, x2, y2,
            0xFF505050.toInt()
        )

        // Background
        graphics.fill(
            menuX + BORDER_WIDTH, menuY + BORDER_WIDTH, x2 - BORDER_WIDTH, y2 - BORDER_WIDTH,
            0xF0101010.toInt()
        )

        val ix1 = menuX + BORDER_WIDTH
        val ix2 = x2 - BORDER_WIDTH

        // Items
        items.forEachIndexed { index, item ->
            // Item coordinates
            val iy1 = menuY + BORDER_WIDTH + index * ITEM_HEIGHT
            val iy2 = iy1 + ITEM_HEIGHT

            if ((item == hoveredItem || item == activeSubmenu?.parent) && item.enabled) {
                // Draw hover highlight
                graphics.fill(ix1, iy1, ix2, iy2, 0x80000000.toInt() or config.accentColour.rgb)
            }

            if (item == hoveredItem && item.enabled && !isSubmenu) {
                // Update active submenu
                if (item.items != null) {
                    val thisMenuHeight = getMenuHeight(item.items)

                    val newX = if (screen.width - (menuX + MENU_WIDTH) >= MENU_WIDTH) {
                        // Enough room for menu on right
                        menuX + MENU_WIDTH

                    } else {
                        // Place menu on left
                        menuX - MENU_WIDTH
                    }

                    val newY = (iy1 - BORDER_WIDTH).coerceIn(0, screen.height - thisMenuHeight)

                    activeSubmenu = Submenu(item, newX, newY)
                } else {
                    activeSubmenu = null
                }
            }

            if (item == activeSubmenu?.parent && item.items != null) {
                activeSubmenu?.let { (val x, val y) ->
                    renderMenu(
                        mouseX,
                        mouseY,
                        x,
                        y,
                        graphics,
                        font,
                        screen,
                        item.items,
                        isSubmenu = true
                    )
                }
            }

            var textX1 = ix1

            if (item.colourSquare != null) {
                // Draw colour square
                val padding = 5

                graphics.fill(ix1 + padding, iy1 + padding, ix1 + ITEM_HEIGHT - padding, iy1 + ITEM_HEIGHT - padding, 0xFF000000.toInt())

                graphics.fill(ix1 + (padding + 1), iy1 + (padding + 1), ix1 + ITEM_HEIGHT - (padding + 1), iy1 + ITEM_HEIGHT - (padding + 1), item.colourSquare.opaque)

                textX1 = textX1 + ITEM_HEIGHT - padding
            }

            val textColour = if (item.enabled) 0xFFFFFFFF.toInt() else 0xFF2A2A2F.toInt()

            graphics.text(font, item.label, textX1 + 6, iy1 + (ITEM_HEIGHT - font.lineHeight) / 2 + 1, textColour)

            if (item.items != null) {
                // Draw submenu arrow
                graphics.blitSprite(
                    RenderPipelines.GUI_TEXTURED,
                    ARROW,
                    ix1 + MENU_WIDTH - 14,
                    iy1 + 5,
                    9,
                    9
                )
            }

            if (item.checked) {
                graphics.text(font, "✓", ix2 - 12, iy1 + (ITEM_HEIGHT - font.lineHeight) / 2 + 1, 0xFFFFFFFF.toInt())
            }
        }
    }
}