package dev.bingley.joinboard.client.data

import dev.bingley.joinboard.client.config.JoinboardConfig

data class ServerMetadata(
    val address: String,
    var pinned: Boolean = false,
    var favourite: Boolean = false,
    var colour: JoinboardConfig.Colour? = null,
    var notes: String = "",
    val tags: MutableList<String>? = mutableListOf()
)