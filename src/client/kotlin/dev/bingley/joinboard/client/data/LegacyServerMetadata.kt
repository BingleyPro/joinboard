package dev.bingley.joinboard.client.data

data class LegacyServerMetadata(
    val address: String,
    var pinned: Boolean = false,
    var favourite: Boolean = false,
    var colour: Colour? = null,
    var notes: String = "",
    val tags: MutableList<String> = mutableListOf()
)