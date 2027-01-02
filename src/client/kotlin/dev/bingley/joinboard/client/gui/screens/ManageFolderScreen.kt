package dev.bingley.joinboard.client.gui.screens

import dev.bingley.joinboard.client.data.Colour
import dev.bingley.joinboard.client.data.ServerFolder
import dev.bingley.joinboard.client.gui.menu.ContextMenu
import dev.bingley.joinboard.client.gui.menu.ContextMenuItem
import dev.bingley.joinboard.client.gui.menu.ContextMenuRenderer
import dev.bingley.joinboard.client.manager.ServerFolderManager
import dev.bingley.joinboard.client.manager.ServerMetadataManager
import dev.bingley.joinboard.client.manager.ServerOrderManager
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import java.util.*

class ManageFolderScreen(
    private val parent: Screen,
    private val folder: ServerFolder? = null,
    private val serverIds: List<UUID> = emptyList(),
    private val onConfirm: () -> Unit = {}
) : Screen(
    Component.translatable(
        if (folder == null) "joinboard.folder.create" else "joinboard.folder.edit"
    )
) {
    private lateinit var nameInput: EditBox
    private lateinit var doneButton: Button
    private lateinit var colourButton: Button

    private var selectedColour: Colour? = folder?.colour
    private var pendingName = folder?.name ?: ""
    private val colourMenu = ContextMenu()

    override fun init() {
        nameInput = EditBox(font, width / 2 - 100, 66, 200, 20, Component.translatable("joinboard.folder.name"))
        nameInput.setMaxLength(32)
        nameInput.value = pendingName

        doneButton = addRenderableWidget(
            Button.builder(CommonComponents.GUI_DONE) {
                confirm()
            }
                .bounds(width / 2 - 100, height / 4 + 96 + 18, 200, 20)
                .build()
        )

        addRenderableWidget(
            Button.builder(CommonComponents.GUI_CANCEL) {
                onClose()
            }
                .bounds(width / 2 - 100, height / 4 + 120 + 18, 200, 20)
                .build()
        )

        colourButton = addRenderableWidget(
            Button.builder(getColourLabel()) {
                colourMenu.open(colourButton.x, colourButton.y + colourButton.height, createColourMenuItems())
            }
                .bounds(width / 2 - 100, 107, 200, 20)
                .build()
        )

        nameInput.setResponder {
            pendingName = it
            updateDoneButton()
        }
        addRenderableWidget(nameInput)

        setInitialFocus(nameInput)
        updateDoneButton()

        colourMenu.close()
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        val widgetMouseX = if (colourMenu.isOpen) -1 else mouseX
        val widgetMouseY = if (colourMenu.isOpen) -1 else mouseY

        super.extractRenderState(graphics, widgetMouseX, widgetMouseY, a)

        // Title
        graphics.centeredText(font, title, width / 2, 17, 0xFFFFFFFF.toInt())

        // Folder name label
        graphics.text(font, Component.translatable("joinboard.folder.name"), width / 2 - 100, 53, 0xFFA0A0A0.toInt())

        // Colour label
        graphics.text(font, Component.translatable("joinboard.folder.colour"), width / 2 - 100, 94, 0xFFA0A0A0.toInt())

        // Colour dropdown
        if (!colourMenu.isOpen) return

        colourMenu.updatePosition(width, height)
        colourMenu.updateHover(mouseX, mouseY, width, height)

        ContextMenuRenderer.render(colourMenu, graphics, font)
    }

    private fun selectColour(colour: Colour?) {
        selectedColour = colour
        colourButton.message = getColourLabel()
    }

    private fun getColourLabel(): Component {
        return selectedColour?.displayName ?: Component.translatable("joinboard.folder.colour.none")
    }

    private fun createColourMenuItems(): List<ContextMenuItem> {
        val noneItem =
            ContextMenuItem(Component.translatable("joinboard.folder.colour.none"), checked = selectedColour == null) {
                selectColour(null)
            }

        val colours = Colour.entries.map { colour ->
            ContextMenuItem(
                colour.displayName,
                colourSquare = colour,
                checked = selectedColour == colour
            ) {
                selectColour(colour)
            }
        }

        return listOf(noneItem) + colours
    }

    private fun updateDoneButton() {
        doneButton.active = nameInput.value.isNotBlank()
    }

    private fun confirm() {
        val name = nameInput.value.trim()
        val targetFolder = folder ?: ServerFolderManager.createFolder(name) ?: return

        targetFolder.name = name
        targetFolder.colour = selectedColour

        if (folder == null && serverIds.isNotEmpty()) {
            ServerOrderManager.insertBefore(targetFolder.id, serverIds.first())
            ServerOrderManager.save()
        }

        for (id in serverIds) {
            ServerMetadataManager.setFolder(id, targetFolder.id)
        }

        ServerFolderManager.save()

        if (serverIds.isNotEmpty()) {
            ServerMetadataManager.save()
        }

        onClose()
        onConfirm()
    }

    override fun onClose() {
        minecraft.gui.setScreen(parent)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        if (colourMenu.handleClick(event)) return true

        return super.mouseClicked(event, doubleClick)
    }

    override fun mouseScrolled(x: Double, y: Double, scrollX: Double, scrollY: Double): Boolean {
        if (colourMenu.isOpen) {
            colourMenu.close()
            return true
        }

        return super.mouseScrolled(x, y, scrollX, scrollY)
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        if (event.isEscape && colourMenu.isOpen) {
            colourMenu.close()
            return true
        }

        return super.keyPressed(event)
    }

    override fun removed() {
        colourMenu.close()
        super.removed()
    }

}