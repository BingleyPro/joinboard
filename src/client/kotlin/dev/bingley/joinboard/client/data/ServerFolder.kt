package dev.bingley.joinboard.client.data

import java.util.*

data class ServerFolder(
    val id: UUID = UUID.randomUUID(),
    var name: String,
    var colour: Colour? = null,
    var collapsed: Boolean = false
)
