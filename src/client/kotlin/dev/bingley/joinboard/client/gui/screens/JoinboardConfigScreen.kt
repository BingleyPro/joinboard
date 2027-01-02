package dev.bingley.joinboard.client.gui.screens

import dev.bingley.joinboard.client.config.ConfigManager
import dev.bingley.joinboard.client.config.groups.ServerHistoryGroup
import dev.bingley.joinboard.client.manager.ServerHistoryManager
import dev.isxander.yacl3.api.YetAnotherConfigLib
import dev.isxander.yacl3.gui.YACLScreen
import net.minecraft.client.gui.screens.ConfirmScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

class JoinboardConfigScreen(config: YetAnotherConfigLib, parent: Screen) : YACLScreen(config, parent) {
    override fun finishOrSave() {
        val option = ServerHistoryGroup.maxHistoryEntries

        if (option.changed()) {
            val oldLimit = ConfigManager.config.serverHistory.maxHistoryEntries
            val newLimit = option.pendingValue()
            val removalCount = ServerHistoryManager.getRemovalCount(newLimit)

            if (removalCount > 0) {
                minecraft.gui.setScreen(
                    ConfirmScreen(
                        { confirmed ->
                            minecraft.gui.setScreen(this)

                            if (confirmed) {
                                super.finishOrSave()
                            }
                        },
                        Component.translatable("joinboard.config.max_history_entries.confirm"),
                        Component.translatable(
                            "joinboard.config.max_history_entries.confirm.description",
                            oldLimit,
                            newLimit,
                            removalCount
                        )
                    )
                )
                return
            }
        }
        super.finishOrSave()
    }
}