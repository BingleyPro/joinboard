package dev.bingley.joinboard.client.data

data class ServerMetadata(
    val address: String,
    var pinned: Boolean = false,
    var favourite: Boolean = false,
    var colour: String? = null,
    var notes: String = "",
    val tags: MutableList<String>? = mutableListOf()
)