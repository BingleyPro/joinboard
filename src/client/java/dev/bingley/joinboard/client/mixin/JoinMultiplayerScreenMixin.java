package dev.bingley.joinboard.client.mixin;

import dev.bingley.joinboard.client.features.ServerHistory;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(JoinMultiplayerScreen.class)
public class JoinMultiplayerScreenMixin {
    @Shadow
    private ServerData editingServer;

    @Inject(method = "directJoinCallback", at = @At("HEAD"))
    private void newDirectJoinCallback(boolean result, CallbackInfo ci) {
        if (result) {
            ServerHistory.INSTANCE.beginAttempt(editingServer.ip);
        } else {
            ServerHistory.INSTANCE.cancelAttempt();
        }
    }
}
