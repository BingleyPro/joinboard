package dev.bingley.joinboard.client.gui.menu

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.input.MouseButtonEvent

class ContextMenu {
    var items = emptyList<ContextMenuItem>()
        private set
    var activeSubmenu: Submenu? = null
        private set
    var hoveredItem: ContextMenuItem? = null
        private set

    private var x = 0
    private var y = 0

    val bounds: MenuBounds
        get() = MenuBounds(x, y, MenuStyle.MENU_WIDTH, getMenuHeight())

    var isOpen = false
        private set

    fun open(x: Int, y: Int, items: List<ContextMenuItem>) {
        this.x = x
        this.y = y
        this.items = items

        isOpen = true
        activeSubmenu = null
        hoveredItem = null
    }

    fun close() {
        items = emptyList()

        isOpen = false
        activeSubmenu = null
        hoveredItem = null
    }

    fun updatePosition(screenWidth: Int, screenHeight: Int) {
        x = x.coerceIn(0, (screenWidth - MenuStyle.MENU_WIDTH).coerceAtLeast(0))
        y = y.coerceIn(0, (screenHeight - getMenuHeight()).coerceAtLeast(0))
    }

    fun updateHover(mouseX: Int, mouseY: Int, screenWidth: Int, screenHeight: Int) {
        val submenuItem = activeSubmenu?.let { (parent, x, y) ->
            parent.items?.let { getItemAt(mouseX, mouseY, x, y, it) }
        }

        val mainItem = getItemAt(mouseX, mouseY)

        hoveredItem = submenuItem ?: mainItem

        if (mainItem != null && mainItem.enabled && submenuItem == null) {
            // Update active submenu
            if (mainItem.items != null) {
                val thisMenuHeight = getMenuHeight(mainItem.items)

                val newX = if (screenWidth - (x + MenuStyle.MENU_WIDTH) >= MenuStyle.MENU_WIDTH) {
                    // Enough room for menu on right
                    x + MenuStyle.MENU_WIDTH

                } else {
                    // Place menu on left
                    x - MenuStyle.MENU_WIDTH
                }

                val index = items.indexOf(mainItem)
                val itemY = y + index * MenuStyle.ITEM_HEIGHT

                val newY = itemY.coerceIn(0, (screenHeight - thisMenuHeight).coerceAtLeast(0))

                activeSubmenu = Submenu(mainItem, newX, newY)
            } else {
                activeSubmenu = null
            }
        }
    }

    fun handleClick(event: MouseButtonEvent): Boolean {
        if (!isOpen) return false

        val clickedSubmenuItem = activeSubmenu?.let { (parent, x, y) ->
            parent.items?.let { getItemAt(event.x.toInt(), event.y.toInt(), x, y, it) }
        }

        val clickedMainItem =
            getItemAt(event.x.toInt(), event.y.toInt(), x, y, items)

        val clickedItem = clickedSubmenuItem ?: clickedMainItem

        if (clickedItem != null) {
            if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return true

            if (clickedItem.enabled && clickedItem.items == null) {
                clickedItem.action(event)
                close()
            }

            return true
        }

        // Clicked outside both menus
        close()

        return event.button() != InputConstants.MOUSE_BUTTON_RIGHT
    }

    private fun getItemAt(mouseX: Int, mouseY: Int, x: Int = this.x, y: Int = this.y, items: List<ContextMenuItem> = this.items): ContextMenuItem? {
        val bounds = MenuBounds(x, y, MenuStyle.MENU_WIDTH, getMenuHeight(items))
        if (!bounds.contains(mouseX, mouseY)) return null

        return items.getOrNull(((mouseY - (y + MenuStyle.BORDER_WIDTH)) / MenuStyle.ITEM_HEIGHT))
    }

    fun isMouseOver(mouseX: Int, mouseY: Int): Boolean {
        if (!isOpen) return false

        if (bounds.contains(mouseX, mouseY)) return true

        val submenu = activeSubmenu ?: return false

        return(submenu.parent.items != null && mouseX in submenu.x..<submenu.x + MenuStyle.MENU_WIDTH && mouseY in submenu.y..<submenu.y + getMenuHeight(submenu.parent.items))
    }

    private fun getMenuHeight(items: List<ContextMenuItem> = this.items): Int {
        return MenuStyle.ITEM_HEIGHT * items.size + MenuStyle.BORDER_WIDTH * 2
    }
}