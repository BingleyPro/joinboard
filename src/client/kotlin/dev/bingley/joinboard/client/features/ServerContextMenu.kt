package dev.bingley.joinboard.client.features

import com.mojang.blaze3d.platform.InputConstants
import dev.bingley.joinboard.client.manager.ServerMetadataManager
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList
import net.minecraft.client.input.InputWithModifiers
import net.minecraft.network.chat.Component
import org.slf4j.LoggerFactory

object ServerContextMenu {
    private val LOGGER = LoggerFactory.getLogger("joinboard")
    private var menuItems = emptyList<ContextMenuItem>()

    private const val menuWidth = 100
    private const val itemHeight = 18
    private const val borderWidth = 1
    private val menuHeight: Int
        get() = itemHeight * menuItems.size + borderWidth * 2

    data class ContextMenuItem (
        val label: String,
        val enabled: Boolean = true,
        val action: (InputWithModifiers) -> Unit
    )

    enum class MenuState {
        CLOSED, MAIN, COLOUR
    }

    fun register() {

        ScreenEvents.AFTER_INIT.register { minecraft, screen, _, _ ->
            if (screen !is JoinMultiplayerScreen) return@register

            var menuOpen = MenuState.CLOSED
            var menuX = 0
            var menuY = 0
            var selectedServer: ServerSelectionList.OnlineServerEntry? = null

            ScreenMouseEvents.allowMouseClick(screen).register click@{ _, event ->
                // Clicked inside open menu
                if (menuOpen != MenuState.CLOSED && isInsideMenu(event.x, event.y, menuX, menuY)) {
                    // Handle menu interaction
                    if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return@click false

                    val clickedItem = getItemAt(event.x.toInt(), event.y.toInt(), menuX, menuY) ?: return@click false

                    if (clickedItem.enabled) {
                        clickedItem.action(event)
                        menuOpen = MenuState.CLOSED
                        selectedServer = null
                    }

                    return@click false
                }

                // Clicked outside an open menu
                if (menuOpen != MenuState.CLOSED) {
                    menuOpen = MenuState.CLOSED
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

                menuOpen = MenuState.MAIN
                menuX = event.x.toInt()
                menuY = event.y.toInt()
                selectedServer = clickedEntry

                serverList.selected = selectedServer
                return@click false
            }

            ScreenEvents.afterExtract(screen).register { screen, graphics, mouseX, mouseY, tickProgress ->
                if (menuOpen == MenuState.CLOSED) return@register

                menuX = menuX.coerceIn(0, screen.width - menuWidth)
                menuY = menuY.coerceIn(0, screen.height - menuHeight)

                val x2 = menuX + menuWidth
                val y2 = menuY + menuHeight

                val hoveredItem = getItemAt(mouseX, mouseY, menuX, menuY)

                // --- Draw the context menu ---

                // Border
                graphics.fill(menuX, menuY, x2, y2,
                    0xFF505050.toInt()
                )

                // Background
                graphics.fill(menuX + borderWidth, menuY + borderWidth, x2 - borderWidth, y2 - borderWidth,
                    0xF0101010.toInt()
                )

                val ix1 = menuX + borderWidth
                val ix2 = x2 - borderWidth

                // Items
                menuItems.forEachIndexed { index, item ->
                    val iy1 = menuY + borderWidth + index * itemHeight
                    val iy2 = iy1 + itemHeight

                    if (item == hoveredItem && item.enabled) {
                        graphics.fill(ix1, iy1, ix2, iy2, 0x8055FFF0.toInt())
                    }

                    val textColour = if (item.enabled) 0xFFFFFFFF.toInt() else 0xFF2A2A2F.toInt()

                    graphics.text(minecraft.font, item.label, ix1 + 6, iy1 + (itemHeight - minecraft.font.lineHeight) / 2, textColour)
                }
            }
        }
    }

    private fun isInsideMenu(mouseX: Double, mouseY: Double, menuX: Int, menuY: Int): Boolean {
        return mouseX.toInt() in menuX..<menuX + menuWidth && mouseY.toInt() in menuY..<menuY + menuHeight
    }

    private fun getItemAt(mouseX: Int, mouseY: Int, menuX: Int, menuY: Int): ContextMenuItem? {
        if (mouseX !in menuX..<menuX + menuWidth) return null
        if (mouseY !in menuY..<menuY + menuHeight) return null

        return menuItems.getOrNull(((mouseY - (menuY + borderWidth)) / itemHeight))
    }

    private fun createMenuItems(address: String, screen: JoinMultiplayerScreen): List<ContextMenuItem> {
        val server = ServerMetadataManager.getOrCreateMetadata(address)

        val favouriteLabel = if (server.favourite) "Unfavourite" else "Favourite"

        return listOf(
            ContextMenuItem("Edit") { input ->
                val editButton = screen.children().filterIsInstance<Button>().firstOrNull(
                    { it.message == Component.translatable("selectServer.edit") }
                )
                editButton?.onPress(input)
            },
            ContextMenuItem(favouriteLabel) {
                server.favourite = !server.favourite
                ServerMetadataManager.save()
            },
            ContextMenuItem("Set Colour", enabled = false) {
            }
        )
    }
}