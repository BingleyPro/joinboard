package dev.bingley.joinboard.client.gui.menu

import dev.bingley.joinboard.client.config.JoinboardConfig
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.resources.Identifier

object ContextMenuRenderer {
    private val ARROW = Identifier.fromNamespaceAndPath("joinboard", "submenu_arrow")
    
    private val config
        get() = JoinboardConfig.HANDLER.instance()

    fun render(menu: ContextMenu, graphics: GuiGraphicsExtractor, font: Font) {
        if (!menu.isOpen) return

        renderMenu(menu, graphics, font, menu.bounds, menu.items)

        menu.activeSubmenu?.let { (parent, x, y) ->
            parent.items?.let { items ->
                val bounds = MenuBounds(x, y, MenuStyle.MENU_WIDTH, MenuStyle.ITEM_HEIGHT * items.size + MenuStyle.BORDER_WIDTH * 2)

                renderMenu(menu, graphics, font, bounds, items)
            }
        }
    }

    private fun renderMenu(
        menu: ContextMenu,
        graphics: GuiGraphicsExtractor,
        font: Font,
        bounds: MenuBounds,
        items: List<ContextMenuItem>
    ) {
        val menuX = bounds.x
        val menuY = bounds.y
        val x2 = bounds.right
        val y2 = bounds.bottom

        val hoveredItem = menu.hoveredItem
        val activeSubmenu = menu.activeSubmenu

        // Border
        graphics.fill(
            menuX, menuY, x2, y2,
            0xFF505050.toInt()
        )

        // Background
        graphics.fill(
            menuX + MenuStyle.BORDER_WIDTH, menuY + MenuStyle.BORDER_WIDTH, x2 - MenuStyle.BORDER_WIDTH, y2 - MenuStyle.BORDER_WIDTH,
            0xF0101010.toInt()
        )

        val ix1 = menuX + MenuStyle.BORDER_WIDTH
        val ix2 = x2 - MenuStyle.BORDER_WIDTH

        // Items
        items.forEachIndexed { index, item ->
            // Item coordinates
            val iy1 = menuY + MenuStyle.BORDER_WIDTH + index * MenuStyle.ITEM_HEIGHT
            val iy2 = iy1 + MenuStyle.ITEM_HEIGHT

            if ((item == hoveredItem || item == activeSubmenu?.parent) && item.enabled) {
                graphics.fill(
                    ix1, iy1, ix2, iy2,
                    0x80000000.toInt() or config.accentColour.rgb
                )
            }

            var textX1 = ix1

            if (item.colourSquare != null) {
                // Draw colour square
                val padding = 5

                graphics.fill(ix1 + padding, iy1 + padding, ix1 + MenuStyle.ITEM_HEIGHT - padding, iy1 + MenuStyle.ITEM_HEIGHT - padding, 0xFF000000.toInt())

                graphics.fill(ix1 + (padding + 1), iy1 + (padding + 1), ix1 + MenuStyle.ITEM_HEIGHT - (padding + 1), iy1 + MenuStyle.ITEM_HEIGHT - (padding + 1), item.colourSquare.opaque)

                textX1 = textX1 + MenuStyle.ITEM_HEIGHT - padding
            }

            val textColour = if (item.enabled) 0xFFFFFFFF.toInt() else 0xFF2A2A2F.toInt()

            graphics.text(font, item.label, textX1 + 6, iy1 + (MenuStyle.ITEM_HEIGHT - font.lineHeight) / 2 + 1, textColour)

            if (item.items != null) {
                // Draw submenu arrow
                graphics.blitSprite(
                    RenderPipelines.GUI_TEXTURED,
                    ARROW,
                    ix1 + MenuStyle.MENU_WIDTH - 14,
                    iy1 + 5,
                    9,
                    9
                )
            }

            if (item.checked) {
                graphics.text(font, "✓", ix2 - 12, iy1 + (MenuStyle.ITEM_HEIGHT - font.lineHeight) / 2 + 1, 0xFFFFFFFF.toInt())
            }
        }
    }
}