package dev.bingley.joinboard.client.config

import dev.bingley.joinboard.client.config.JoinboardConfig.Companion.HANDLER
import dev.bingley.joinboard.client.data.Colour
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.controller.EnumControllerBuilder
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder
import net.minecraft.network.chat.Component
import kotlin.reflect.KMutableProperty1

object ConfigOptions {
    fun booleanOption(key: String, property: KMutableProperty1<JoinboardConfig, Boolean>): Option<Boolean> {
        return Option.createBuilder<Boolean>()
            .name(Component.translatable("joinboard.config.$key"))
            .description(OptionDescription.of(Component.translatable("joinboard.config.$key.description")))
            .binding(
                property.get(JoinboardConfig.HANDLER.defaults()), { property.get(JoinboardConfig.HANDLER.instance()) },
                { value -> property.set(JoinboardConfig.HANDLER.instance(), value) }
            )
            .controller(TickBoxControllerBuilder::create)
            .build()
    }

    fun integerSliderOption(key: String, property: KMutableProperty1<JoinboardConfig, Int>, min: Int, max: Int, step: Int = 1): Option<Int> {
        return Option.createBuilder<Int>()
            .name(Component.translatable("joinboard.config.$key"))
            .description(OptionDescription.of(Component.translatable("joinboard.config.$key.description")))
            .binding(
                property.get(JoinboardConfig.HANDLER.defaults()), { property.get(JoinboardConfig.HANDLER.instance()) },
                { value -> property.set(JoinboardConfig.HANDLER.instance(), value) }
            )
            .controller { opt ->
                IntegerSliderControllerBuilder.create(opt)
                    .range(min, max)
                    .step(step)
            }
            .build()
    }

    fun <T: Enum<T>> enumOption(key: String, property: KMutableProperty1<JoinboardConfig, T>, enumClass: Class<T>, description: ((T) -> OptionDescription)? = null): Option<T> {
        if (description != null) {
            val descriptionTouse = OptionDescription.createBuilder()
                .text()
        } else {
            val descriptionToUse = OptionDescription.of(Component.translatable("joinboard.config.accent_colour.description"))
        }

        return Option.createBuilder<T>()
            .name(Component.translatable("joinboard.config.accent_colour"))
            .description(descriptionToUse)
            .binding(
                property.get(JoinboardConfig.HANDLER.defaults()), { property.get(JoinboardConfig.HANDLER.instance()) },
                { value -> property.set(JoinboardConfig.HANDLER.instance(), value) }
            )
            .controller {opt -> EnumControllerBuilder.create(opt)
                .enumClass(enumClass)}
            .build()
    }
}