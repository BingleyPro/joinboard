package dev.bingley.joinboard.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.bingley.joinboard.client.config.ConfigManager;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EditBox.class)
public class EditBoxMixin {
    @ModifyReturnValue(method = "getInnerWidth", at = @At("RETURN"))
    private int getNewInnerWidth(int original) {
        EditBox editBox = (EditBox) (Object) this;

        if (editBox.getMessage().equals(Component.translatable("manageServer.enterIp")) && ConfigManager.INSTANCE.getConfig().getFeatures().getAddressMasking()) {
            return original - 20;
        } else {
            return original;
        }
    }
}
