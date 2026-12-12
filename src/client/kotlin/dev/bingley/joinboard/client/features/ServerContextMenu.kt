package dev.bingley.joinboard.client.features

import com.mojang.blaze3d.platform.InputConstants
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList
import org.slf4j.LoggerFactory

object ServerContextMenu {
    private val LOGGER = LoggerFactory.getLogger("joinboard")
    private val menuItems = listOf(
        ContextMenuItem("Pin") {
            LOGGER.info("Pin clicked")
        },
        ContextMenuItem("Favourite") {
            LOGGER.info("Favourite clicked")
        },
        ContextMenuItem("Set Colour") {
            LOGGER.info("Colour clicked")
        },
    )

    private const val menuWidth = 100
    private const val itemHeight = 18
    private const val borderWidth = 1
    private val menuHeight = itemHeight * menuItems.size + borderWidth * 2

    data class ContextMenuItem (
        val label: String,
        val enabled: Boolean = true,
        val action: () -> Unit
    )

    fun register() {
        ScreenEvents.AFTER_INIT.register { minecraft, screen, _, _ ->
            if (screen !is JoinMultiplayerScreen) return@register

            var menuOpen = false
            var menuX = 0
            var menuY = 0
            var selectedServer: ServerSelectionList.OnlineServerEntry? = null

            ScreenMouseEvents.allowMouseClick(screen).register click@{ _, event ->
                // Clicked inside open menu
                if (menuOpen && isInsideMenu(event.x, event.y, menuX, menuY)) {
                    // Handle menu interaction
                    if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return@click false

                    val clickedItem = getItemAt(event.x.toInt(), event.y.toInt(), menuX, menuY) ?: return@click false

                    clickedItem.action()

                    menuOpen = false
                    selectedServer = null
                    return@click false
                }

                // Clicked outside an open menu
                if (menuOpen) {
                    menuOpen = false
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

                menuOpen = true
                menuX = event.x.toInt()
                menuY = event.y.toInt()
                selectedServer = clickedEntry

                serverList.selected = selectedServer
                return@click false
            }

            ScreenEvents.afterExtract(screen).register { screen, graphics, mouseX, mouseY, tickProgress ->
                if (!menuOpen) return@register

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

                    graphics.text(minecraft.font, item.label, ix1 + 6, iy1 + (itemHeight - minecraft.font.lineHeight) / 2, 0xFFFFFFFF.toInt())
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
}