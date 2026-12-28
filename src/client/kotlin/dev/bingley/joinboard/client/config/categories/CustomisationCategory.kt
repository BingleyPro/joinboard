package dev.bingley.joinboard.client.config.categories

import dev.bingley.joinboard.client.config.groups.AddressMaskingGroup
import dev.bingley.joinboard.client.config.groups.ServerCustomisationGroup
import dev.bingley.joinboard.client.config.groups.ServerFoldersGroup
import dev.bingley.joinboard.client.config.groups.ServerHistoryGroup
import dev.isxander.yacl3.api.ConfigCategory
import net.minecraft.network.chat.Component

object CustomisationCategory {
    fun create(): ConfigCategory {
        return ConfigCategory.createBuilder()
            .name(Component.translatable("joinboard.config.category.customisation"))
            .group(ServerHistoryGroup.create())
            .group(AddressMaskingGroup.create())
            .group(ServerFoldersGroup.create())
            .group(ServerCustomisationGroup.create())
            .build()
    }
}