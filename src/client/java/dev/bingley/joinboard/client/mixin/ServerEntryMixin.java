package dev.bingley.joinboard.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.bingley.joinboard.client.config.ConfigManager;
import dev.bingley.joinboard.client.data.ServerMetadata;
import dev.bingley.joinboard.client.extension.ServerDataExtension;
import dev.bingley.joinboard.client.features.ServerContextMenu;
import dev.bingley.joinboard.client.manager.ServerMetadataManager;
import dev.bingley.joinboard.client.manager.ServerOrderManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(ServerSelectionList.OnlineServerEntry.class)
public class ServerEntryMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private JoinMultiplayerScreen screen;

    @Unique
    private UUID joinboard$getServerId() {
        var entry = (ServerSelectionList.OnlineServerEntry) (Object) this;
        return ((ServerDataExtension) entry.getServerData()).joinboard$getId();
    }

    @Inject(method = "extractContent", at = @At("RETURN"))
    private void newExtractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a, CallbackInfo ci) {
        var config = ConfigManager.INSTANCE.getConfig().getServerCustomisation();

        ServerSelectionList.OnlineServerEntry serverEntry = (ServerSelectionList.OnlineServerEntry) (Object) this;

        ServerMetadata metadata = ServerMetadataManager.INSTANCE.getMetadata(joinboard$getServerId());

        if (metadata == null) return;

        if (metadata.getFavourite() && config.getShowFavouriteStars()) {
            // Render star
            graphics.text(minecraft.font, "★", serverEntry.getContentX() - 18, serverEntry.getContentY() + 12, 0xFFFFAA00);
        }

        if (metadata.getColour() != null && config.getShowColourStrips()) {
            // Render colour strip
            int y1 = serverEntry.getContentY();
            int y2 = y1 + 32;

            int x2 = serverEntry.getContentX();
            int x1 = x2 - config.getColourStripWidth();

            graphics.fill(x1, y1, x2, y2, metadata.getColour().getOpaque());
        }
    }

    @Inject(method = "swap", at = @At("HEAD"), cancellable = true)
    private void joinboard$swap(int currentIndex, int newIndex, CallbackInfo ci) {
        if (!ConfigManager.INSTANCE.getConfig().getFeatures().getServerFolders()) {
            return;
        }
        if (!ConfigManager.INSTANCE.getConfig().getFeatures().getServerFolders()) {
            return;
        }
        ci.cancel();

        var id = joinboard$getServerId();

        if (newIndex < currentIndex) {
            ServerOrderManager.INSTANCE.moveUp(id);
        } else if (newIndex > currentIndex) {
            ServerOrderManager.INSTANCE.moveDown(id);
        }

        ServerContextMenu.INSTANCE.refreshEntries(screen);
    }

    @ModifyExpressionValue(
            method = {"extractContent", "mouseClicked", "keyPressed"},
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;indexOf(Ljava/lang/Object;)I"
            )
    )
    private int joinboard$getSiblingIndex(int original) {
        if (!ConfigManager.INSTANCE.getConfig().getFeatures().getServerFolders()) {
            return original;
        }
        if (original == -1) return original;

        var id = joinboard$getServerId();
        var siblings = ServerOrderManager.INSTANCE.getSiblings(id);

        return siblings.indexOf(id);
    }

    @ModifyExpressionValue(
            method = {"extractContent", "mouseClicked", "keyPressed"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/ServerList;size()I"
            )
    )
    private int joinboard$getSiblingCount(int original) {
        if (!ConfigManager.INSTANCE.getConfig().getFeatures().getServerFolders()) {
            return original;
        }
        return ServerOrderManager.INSTANCE.getSiblings(joinboard$getServerId()).size();
    }
}