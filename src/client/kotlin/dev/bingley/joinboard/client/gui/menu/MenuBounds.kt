package dev.bingley.joinboard.client.gui.menu

data class MenuBounds (
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
) {
    val right: Int
        get() = x + width
    val bottom: Int
        get() = y + height

    fun contains(mouseX: Int, mouseY: Int): Boolean {
        return mouseX in x..<right && mouseY in y..<bottom
    }
}