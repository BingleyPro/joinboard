package dev.bingley.joinboard.client.features

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.Screens
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.ManageServerScreen
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.util.FormattedCharSequence
import org.slf4j.LoggerFactory

object AddressHider {
    private val logger = LoggerFactory.getLogger("Joinboard")
    private var hidden = true

    fun register() {
        ScreenEvents.AFTER_INIT.register { _, screen, _, _ ->
            if (screen is ManageServerScreen) {
                logger.info("Server editor opened")

                // Default is to hide IP
                hidden = true

                var addressBox: EditBox? = null

                for (i in screen.children()) {
                    if (i is EditBox) {
                        logger.info("x: ${i.x}")
                        logger.info("y: ${i.y}")
                        logger.info("width: ${i.width}")
                        logger.info("height: ${i.height}")
                        logger.info("message: ${i.message}")

                        if (i.message == Component.translatable("manageServer.enterIp")) {
                            addressBox = i
                            break
                        }
                    }
                }

                if (addressBox != null) {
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
                    val eyeButtonBuilder = Button.builder(Component.literal("E")) { _ ->
                        buttonClicked(addressBox)
                    }
                    eyeButtonBuilder.bounds(addressBox.x + addressBox.width + 6, addressBox.y, 20, 20)
                    val eyeButton = eyeButtonBuilder.build()

                    Screens.getWidgets(screen).add(eyeButton)
                }
            }
        }
    }

    fun buttonClicked(addressBox: EditBox) {
        hidden = !hidden
        if (hidden) {
            addressBox.setEditable(false)
        } else {
            addressBox.setEditable(true)
        }
    }
}