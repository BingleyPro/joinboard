package dev.bingley.joinboard.client.config.categories

import dev.bingley.joinboard.client.config.ConfigOptions
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.config.data.FeaturesConfig
import dev.isxander.yacl3.api.ConfigCategory
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.OptionGroup
import net.minecraft.network.chat.Component
import org.spongepowered.asm.mixin.transformer.Config

object GeneralCategory {
    private val features = ConfigOptions(JoinboardConfig::features)
    private val appearance = ConfigOptions(JoinboardConfig::appearance)

    lateinit var serverHistory: Option<Boolean>
        private set

    fun create(): ConfigCategory {
        serverHistory = features.booleanOption(
            "features.server_history",
            FeaturesConfig::serverHistory
        )

        return ConfigCategory.createBuilder()
            .name(Component.translatable("joinboard.config.category.general"))
            .group(
                OptionGroup.createBuilder()
                    .name(Component.translatable("joinboard.config.group.features"))
                    .option(serverHistory)
                    .build()
            )
            .build()
    }
}