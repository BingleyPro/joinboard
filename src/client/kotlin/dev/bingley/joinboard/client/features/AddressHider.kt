package dev.bingley.joinboard.client.features

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents
import net.fabricmc.fabric.api.client.screen.v1.Screens
import net.minecraft.client.gui.components.CycleButton
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.DirectJoinServerScreen
import net.minecraft.client.gui.screens.ManageServerScreen
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier
import net.minecraft.util.FormattedCharSequence

object AddressHider {
    fun register() {
        ScreenEvents.AFTER_INIT.register { _, screen, _, _ ->
            if (screen !is ManageServerScreen && screen !is DirectJoinServerScreen) return@register

            // Get the IP address box
            val addressBox = screen.children().filterIsInstance<EditBox>().firstOrNull {
                it.message == Component.translatable("manageServer.enterIp")
            }

            if (addressBox == null) return@register

            var hidden = addressBox.value.isNotEmpty()
            addressBox.setEditable(!hidden)

            // Create hidden formatter
            addressBox.addFormatter { text, _ ->
                if (hidden) {
                    FormattedCharSequence.forward("*".repeat(text.length), Style.EMPTY)
                } else {
                    null
                }
            }

            // Create the eye icon button
            val eyeIconEnabled = Identifier.fromNamespaceAndPath("joinboard", "eye_icon_enabled")
            val eyeIconDisabled = Identifier.fromNamespaceAndPath("joinboard", "eye_icon_disabled")

            val iconSize = 12
            val iconX = addressBox.x + addressBox.width - iconSize - 4
            val iconY = addressBox.y + ((addressBox.height - iconSize) / 2)

            val eyeButton = CycleButton.onOffBuilder(hidden)
                .withSprite { _, value ->
                if (value) eyeIconDisabled else eyeIconEnabled
            }
                .displayState(CycleButton.DisplayState.HIDE)
                .create(iconX, iconY, iconSize, iconSize, Component.literal("")) { _, value ->
                    hidden = value
                    addressBox.setEditable(!hidden)
                }

            // Add the eye button to the screen
            Screens.getWidgets(screen).add(eyeButton)

            // Draw the button above the text box
            ScreenEvents.afterExtract(screen).register { _, graphics, mouseX, mouseY, tickProgress ->
                eyeButton.extractRenderState(graphics, mouseX, mouseY, tickProgress)
            }

            // Register a click to the button instead of the text box
            ScreenMouseEvents.allowMouseClick(screen).register { _, event ->
                !eyeButton.mouseClicked(event, false)
            }
        }
    }
}