package dev.bingley.joinboard.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.bingley.joinboard.client.gui.components.ServerFolderList;
import kotlin.Unit;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ServerSelectionList.class)
public class ServerSelectionListMixin {
    @Inject(method = "refreshEntries", at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/gui/screens/multiplayer/ServerSelectionList;lanHeader:Lnet/minecraft/client/gui/screens/multiplayer/ServerSelectionList$Entry;"
    ))
    private void joinboard$insertFolders(CallbackInfo ci, @Local List<ServerSelectionList.Entry> entriesToAdd) {
        ServerFolderList.INSTANCE.groupEntries(entriesToAdd, () -> {
            ((ServerSelectionListInvoker) this).joinboard$refreshEntries();
            return Unit.INSTANCE;
        });
    }
}
