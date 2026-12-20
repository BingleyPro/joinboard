package dev.bingley.joinboard.client.gui.screens

import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.config.categories.GeneralCategory
import dev.bingley.joinboard.client.manager.ServerHistoryManager
import dev.isxander.yacl3.api.YetAnotherConfigLib
import dev.isxander.yacl3.gui.YACLScreen
import net.minecraft.client.gui.screens.ConfirmScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

class JoinboardConfigScreen(config: YetAnotherConfigLib, parent: Screen) : YACLScreen(config, parent) {
    override fun finishOrSave() {
        val option = GeneralCategory.maxHistoryEntriesOption

        if (option.changed()) {
            val oldLimit = JoinboardConfig.HANDLER.instance().maxHistoryEntries
            val newLimit = option.pendingValue()
            val serverEntries = ServerHistoryManager.getEntries().count()
            val removalCount = serverEntries - newLimit

            if (serverEntries > newLimit && newLimit != -1) {
                minecraft.gui.setScreen(
                    ConfirmScreen( { confirmed ->
                        minecraft.gui.setScreen(this)

                        if (confirmed) {
                            super.finishOrSave()
                        }
                    },
                    Component.literal("Reduce history limit?"),
                    Component.literal("Reducing your history limit from $oldLimit to $newLimit will remove $removalCount history entries.")
                    )
                )
                return
            }

            super.finishOrSave()
        }
    }
}