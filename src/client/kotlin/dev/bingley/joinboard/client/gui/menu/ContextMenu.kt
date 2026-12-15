package dev.bingley.joinboard.client.gui.menu

class ContextMenu {
    private var items = emptyList<ContextMenuItem>()
    private var activeSubmenu: Submenu? = null

    private var x = 0
    private var y = 0

    private var isOpen = false

    private fun close() {
        menuState = MenuState.CLOSED
        activeSubmenu = null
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

    fun isMouseOver(mouseX: Int, mouseY: Int): Boolean {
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
}}