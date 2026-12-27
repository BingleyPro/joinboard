package dev.bingley.joinboard.client.data

import java.util.UUID

data class ServerMetadata(
    val id: UUID,
    var pinned: Boolean = false,
    var favourite: Boolean = false,
    var colour: Colour? = null,
    var notes: String = "",
    val tags: MutableList<String> = mutableListOf(),
    var folderId: UUID? = null
)