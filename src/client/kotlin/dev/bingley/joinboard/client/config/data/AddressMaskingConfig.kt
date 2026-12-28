package dev.bingley.joinboard.client.config.data

class AddressMaskingConfig {
    var hideServerAddresses = true
    var hideDirectConnectAddresses = false
    var hideHistoryAddresses = false
    var allowHiddenEditing = false
    var maskCharacter = MaskStyle.Asterisks

    enum class MaskStyle {
        Asterisks, Bullets, Equals, Blank, Obfuscated
    }
}