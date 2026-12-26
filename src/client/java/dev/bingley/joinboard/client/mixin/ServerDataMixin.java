package dev.bingley.joinboard.client.mixin;

import dev.bingley.joinboard.client.extension.ServerDataExtension;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.nbt.CompoundTag;
import org.apache.logging.log4j.core.jmx.Server;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(ServerData.class)
public class ServerDataMixin implements ServerDataExtension {
    @Unique
    private UUID joinboard$id = UUID.randomUUID();

    @Override
    public UUID joinboard$getId() {
        return joinboard$id;
    }

    @Override
    public void joinboard$setId(UUID id) {
        joinboard$id = id;
    }

    @Inject(method = "write", at = @At("RETURN"))
    private void joinboard$writeId(CallbackInfoReturnable<CompoundTag> cir) {
        var nbt = cir.getReturnValue();
        nbt.putString("joinboard:id", joinboard$id.toString());
    }

    @Inject(method = "read", at = @At("RETURN"))
    private static void joinboard$readId(CompoundTag tag, CallbackInfoReturnable<ServerData> cir) {
        var storedId = tag.getString("joinboard:id");
        var server = cir.getReturnValue();
        var extension = (ServerDataExtension) server;

        return extension.joinboard$getId();
    }
}
