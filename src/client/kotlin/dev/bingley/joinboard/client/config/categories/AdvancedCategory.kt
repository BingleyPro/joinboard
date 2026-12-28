package dev.bingley.joinboard.client.config.categories

import dev.isxander.yacl3.api.ConfigCategory
import net.minecraft.network.chat.Component

object AdvancedCategory {
    fun create(): ConfigCategory {
        return ConfigCategory.createBuilder()
            .name(Component.translatable("joinboard.config.category.advanced"))
            .build()
    }
}