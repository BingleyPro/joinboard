package dev.bingley.joinboard.client.gui.menu

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.Minecraft
import net.minecraft.client.input.MouseButtonEvent

class ContextMenu {
    var items = emptyList<ContextMenuItem>()
        private set
    var activeSubmenu: Submenu? = null
        private set
    var hoveredItem: ContextMenuItem? = null
        private set
    var width = MenuStyle.MENU_WIDTH
        private set

    private var x = 0
    private var y = 0

    val bounds: MenuBounds
        get() = MenuBounds(x, y, width, getMenuHeight())

    var isOpen = false
        private set

    fun open(x: Int, y: Int, items: List<ContextMenuItem>) {
        this.x = x
        this.y = y
        this.items = items

        width = calculateWidth(items)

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
        x = x.coerceIn(0, (screenWidth - width).coerceAtLeast(0))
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

                val newX = if (screenWidth - (x + width) >= width) {
                    // Enough room for menu on right
                    x + width

                } else {
                    // Place menu on left
                    x - width
                }

                val index = items.indexOf(mainItem)
                val itemY = y + index * MenuStyle.ITEM_HEIGHT

                val newY = itemY.coerceIn(0, (screenHeight - thisMenuHeight).coerceAtLeast(0))

                activeSubmenu = Submenu(mainItem, newX, newY, calculateWidth(mainItem.items))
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
        val bounds = MenuBounds(x, y, width, getMenuHeight(items))
        if (!bounds.contains(mouseX, mouseY)) return null

        return items.getOrNull(((mouseY - (y + MenuStyle.BORDER_WIDTH)) / MenuStyle.ITEM_HEIGHT))
    }

    fun isMouseOver(mouseX: Int, mouseY: Int): Boolean {
        if (!isOpen) return false

        if (bounds.contains(mouseX, mouseY)) return true

        val submenu = activeSubmenu ?: return false

        return(submenu.parent.items != null && mouseX in submenu.x..<submenu.x + width && mouseY in submenu.y..<submenu.y + getMenuHeight(submenu.parent.items))
    }

    private fun getMenuHeight(items: List<ContextMenuItem> = this.items): Int {
        return MenuStyle.ITEM_HEIGHT * items.size + MenuStyle.BORDER_WIDTH * 2
    }

    private fun calculateWidth(items: List<ContextMenuItem>): Int {
        val font = Minecraft.getInstance().font

        return (items.maxOfOrNull { item ->
            val padding = MenuStyle.HORZIONTAL_PADDING * 2
            val borders = MenuStyle.BORDER_WIDTH * 2
            val colourSquare = if (item.colourSquare != null) MenuStyle.COLOUR_SQUARE_PADDING else 0
            val submenuArrow = if (item.items != null) MenuStyle.SUBMENU_ARROW_SIZE else 0
            val checkmark = if (item.checked) font.width("✓") + MenuStyle.CHECKMARK_PADDING else 0


            padding + borders + font.width(item.label) + colourSquare + submenuArrow + checkmark
        } ?: MenuStyle.MENU_WIDTH)
            .coerceAtLeast(MenuStyle.MENU_WIDTH)
    }
}