package dev.bingley.joinboard.client.config

import dev.isxander.yacl3.api.Option

fun Option<*>.dependsOn(parent: Option<Boolean>) {
    setAvailable(parent.pendingValue())

    parent.addEventListener { option, _ ->
        setAvailable(option.pendingValue())
    }
}