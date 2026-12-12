package dev.bingley.joinboard.client.features

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents
import net.fabricmc.fabric.api.client.screen.v1.Screens
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.ImageButton
import net.minecraft.client.gui.components.WidgetSprites
import net.minecraft.client.gui.screens.ManageServerScreen
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier
import net.minecraft.util.FormattedCharSequence
import org.slf4j.LoggerFactory

object AddressHider {
    private val logger = LoggerFactory.getLogger("Joinboard")

    fun register() {
        ScreenEvents.AFTER_INIT.register { _, screen, _, _ ->
            if (screen is ManageServerScreen) {
                // Get the IP address box
                var addressBox: EditBox? = null

                for (i in screen.children()) {
                    if (i is EditBox) {
                        if (i.message == Component.translatable("manageServer.enterIp")) {
                            addressBox = i
                            break
                        }
                    }
                }

                if (addressBox != null) {
                    var hidden = true

                    // Create hidden formatter
                    addressBox.addFormatter { text, _ ->
                        if (hidden) {
                            FormattedCharSequence.forward("*".repeat(text.length), Style.EMPTY)
                        } else {
                            null
                        }
                    }

                    addressBox.setEditable(false)

                    // Create the eye icon button
                    val eyeIconEnabled = Identifier.fromNamespaceAndPath("joinboard", "eye_icon_enabled")
                    val eyeIconDisabled = Identifier.fromNamespaceAndPath("joinboard", "eye_icon_disabled")

                    val sprites = WidgetSprites(eyeIconEnabled)

                    val iconSize = 12
                    val iconX = addressBox.x + addressBox.width - iconSize - 4
                    val iconY = addressBox.y + ((addressBox.height - iconSize) / 2)

                    val eyeButton = ImageButton(iconX, iconY, iconSize, iconSize, sprites) { _ ->
                        hidden = !hidden
                        addressBox.setEditable(!hidden)
                    }

                    Screens.getWidgets(screen).add(eyeButton)

                    ScreenEvents.afterExtract(screen).register { screen, graphics, mouseX, mouseY, tickProgress ->
                        eyeButton.extractRenderState(graphics, mouseX, mouseY, tickProgress)
                    }

                    ScreenMouseEvents.allowMouseClick(screen).register { _, event ->
                        !eyeButton.mouseClicked(event, false)
                    }
                }
            }
        }
    }
}