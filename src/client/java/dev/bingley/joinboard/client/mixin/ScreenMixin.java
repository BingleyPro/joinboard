package dev.bingley.joinboard.client.mixin;

import dev.bingley.joinboard.client.features.ServerContextMenu;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Screen.class)
public class ScreenMixin {
    @ModifyArgs(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/Renderable;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"
            )
    )
    private void modifyMousePosition(Args args) {
        int mouseX = args.get(1);
        int mouseY = args.get(2);

        Screen screen = (Screen) (Object) this;

        if (ServerContextMenu.INSTANCE.isMouseOverMenu(mouseX, mouseY) && screen instanceof JoinMultiplayerScreen) {
            args.set(1, -1);
            args.set(2, -1);
        }
    }
}
