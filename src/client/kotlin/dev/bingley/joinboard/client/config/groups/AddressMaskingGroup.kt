package dev.bingley.joinboard.client.config.groups

import dev.bingley.joinboard.client.config.ConfigOptions
import dev.bingley.joinboard.client.config.JoinboardConfig
import dev.bingley.joinboard.client.config.data.AddressMaskingConfig
import dev.bingley.joinboard.client.config.dependsOn
import dev.isxander.yacl3.api.OptionGroup
import net.minecraft.network.chat.Component

object AddressMaskingGroup {
    private val options = ConfigOptions(
        JoinboardConfig::addressMasking,
        "address_masking"
    )

    fun create(): OptionGroup {
        val hideServerAddresses = options.booleanOption(
            "hide_server_addresses",
            AddressMaskingConfig::hideServerAddresses
        )

        val hideDirectConnectAddresses = options.booleanOption(
            "hide_direct_connect_addresses",
            AddressMaskingConfig::hideDirectConnectAddresses
        )

        val hideHistoryAddresses = options.booleanOption(
            "hide_history_addresses",
            AddressMaskingConfig::hideHistoryAddresses
        )

        val allowHiddenEditing = options.booleanOption(
            "allow_hidden_editing",
            AddressMaskingConfig::allowHiddenEditing
        )

        val maskCharacter = options.enumOption(
            "mask_character",
            AddressMaskingConfig::maskCharacter,
            AddressMaskingConfig.MaskStyle::class.java
        )

        val feature = FeaturesGroup.addressMasking

        hideServerAddresses.dependsOn(feature)
        hideDirectConnectAddresses.dependsOn((feature))
        hideHistoryAddresses.dependsOn(feature)
        allowHiddenEditing.dependsOn(feature)
        maskCharacter.dependsOn((feature))

        return OptionGroup.createBuilder()
            .name(Component.translatable("joinboard.config.group.address_masking"))
            .option(hideServerAddresses)
            .option(hideDirectConnectAddresses)
            .option(hideHistoryAddresses)
            .option(allowHiddenEditing)
            .option(maskCharacter)
            .build()
    }
}