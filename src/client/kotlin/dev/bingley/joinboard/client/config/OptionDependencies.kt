package dev.bingley.joinboard.client.config

import dev.isxander.yacl3.api.Option

fun Option<*>.dependsOn(vararg parents: Option<Boolean>) {
    fun updateAvailability() {
        setAvailable(parents.all { it.pendingValue() })
    }
    
    updateAvailability()

    parents.forEach { parent ->
        parent.addEventListener { _, _ ->
            updateAvailability()
        }
    }
}