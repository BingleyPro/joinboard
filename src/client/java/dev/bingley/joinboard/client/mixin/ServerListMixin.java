package dev.bingley.joinboard.client.mixin;

import dev.bingley.joinboard.client.extension.ServerDataExtension;
import net.minecraft.client.multiplayer.ServerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerList.class)
public class ServerListMixin {
    @Inject(method = "load", at = @At(
            value = "INVOKE",
            target = "Ljava/util/stream/Stream;forEach(Ljava/util/function/Consumer;)V",
            shift = At.Shift.AFTER
    ))
    private void newLoad(CallbackInfo ci) {
        var servers = (ServerList) (Object) this;

        for (int i = 0; i < servers.size(); i++) {
            var server = servers.get(i);
            var extension = (ServerDataExtension) server;

            if (extension.joinboard$needsIdSave()) {
                servers.save();
                return;
            }
        }
    }
}