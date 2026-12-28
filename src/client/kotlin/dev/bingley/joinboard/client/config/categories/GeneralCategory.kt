package dev.bingley.joinboard.client.config.categories

import dev.bingley.joinboard.client.config.groups.AppearanceGroup
import dev.bingley.joinboard.client.config.groups.FeaturesGroup
import dev.isxander.yacl3.api.ConfigCategory
import net.minecraft.network.chat.Component

object GeneralCategory {
    fun create(): ConfigCategory {
        return ConfigCategory.createBuilder()
            .name(Component.translatable("joinboard.config.category.general"))
            .group(FeaturesGroup.create())
            .group(AppearanceGroup.create())
            .build()
    }
}