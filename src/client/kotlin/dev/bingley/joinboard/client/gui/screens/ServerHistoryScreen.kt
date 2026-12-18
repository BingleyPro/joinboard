package dev.bingley.joinboard.client.gui.screens

import dev.bingley.joinboard.client.gui.components.ServerHistoryList
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component

class ServerHistoryScreen(
    private val parent: Screen
) : Screen(Component.translatable("joinboard.history.title")) {
    private lateinit var historyList: ServerHistoryList

    override fun init() {
        historyList = ServerHistoryList(minecraft, width, height - 72, 32)

        addRenderableWidget(historyList)

        addRenderableWidget(
            Button.builder(CommonComponents.GUI_BACK) {
                onClose()
            }
                .bounds(width / 2 - 100, height - 28, 200, 20)
                .build()
        )
    }

    override fun onClose() {
        minecraft.gui.setScreen(parent)
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, a)

        graphics.centeredText(font, title, width / 2, 15, 0xFFFFFFFF.toInt())

        if (historyList.children().isEmpty()) {
            graphics.centeredText(font, Component.translatable("joinboard.history.empty"), width / 2, height / 2 - 10, 0xFFFFFFFF.toInt())

            graphics.centeredText(font, Component.translatable("joinboard.history.empty.description"), width / 2, height / 2 + 4, 0xFFAAAAAA.toInt())
        }
    }
}