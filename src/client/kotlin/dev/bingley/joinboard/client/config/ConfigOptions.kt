package dev.bingley.joinboard.client.config

import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.OptionDescription
import dev.isxander.yacl3.api.controller.EnumControllerBuilder
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder
import net.minecraft.network.chat.Component
import kotlin.reflect.KMutableProperty1

class ConfigOptions<C>(
    private val section: (JoinboardConfig) -> C,
    private val prefix: String
) {
    private val defaults
        get() = section(ConfigManager.HANDLER.defaults())

    private val config
        get() = section(ConfigManager.config)

    fun booleanOption(key: String, property: KMutableProperty1<C, Boolean>): Option<Boolean> {
        return Option.createBuilder<Boolean>()
            .name(Component.translatable("joinboard.config.$prefix.$key"))
            .description(OptionDescription.of(Component.translatable("joinboard.config.$prefix.$key.description")))
            .binding(
                property.get(defaults), { property.get(config) },
                { property.set(config, it) }
            )
            .controller(TickBoxControllerBuilder::create)
            .build()
    }

    fun integerSliderOption(
        key: String,
        property: KMutableProperty1<C, Int>,
        min: Int,
        max: Int,
        step: Int = 1
    ): Option<Int> {
        return Option.createBuilder<Int>()
            .name(Component.translatable("joinboard.config.$prefix.$key"))
            .description(OptionDescription.of(Component.translatable("joinboard.config.$prefix.$key.description")))
            .binding(
                property.get(defaults), { property.get(config) },
                { property.set(config, it) }
            )
            .controller { opt ->
                IntegerSliderControllerBuilder.create(opt)
                    .range(min, max)
                    .step(step)
            }
            .build()
    }

    fun <T : Enum<T>> enumOption(
        key: String,
        property: KMutableProperty1<C, T>,
        enumClass: Class<T>,
        description: ((T) -> OptionDescription)? = null
    ): Option<T> {
        return Option.createBuilder<T>()
            .name(Component.translatable("joinboard.config.$prefix.$key"))
            .description { value ->
                description?.invoke(value)
                    ?: OptionDescription.of(Component.translatable("joinboard.config.$prefix.$key.description"))
            }
            .binding(
                property.get(defaults), { property.get(config) },
                { property.set(config, it) }
            )
            .controller { opt ->
                EnumControllerBuilder.create(opt)
                    .enumClass(enumClass)
            }
            .build()
    }
}