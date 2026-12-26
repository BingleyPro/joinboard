package dev.bingley.joinboard.client.mixin;

import dev.bingley.joinboard.client.config.JoinboardConfig;
import dev.bingley.joinboard.client.data.ServerMetadata;
import dev.bingley.joinboard.client.extension.ServerDataExtension;
import dev.bingley.joinboard.client.manager.ServerMetadataManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerSelectionList.OnlineServerEntry.class)
public class ServerEntryMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "extractContent", at = @At("RETURN"))
    private void newExtractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a, CallbackInfo ci) {
        var config = JoinboardConfig.Companion.getHANDLER().instance();

        ServerSelectionList.OnlineServerEntry serverEntry = (ServerSelectionList.OnlineServerEntry) (Object) this;

        var extension = (ServerDataExtension) serverEntry.getServerData();

        ServerMetadata metadata = ServerMetadataManager.INSTANCE.getMetadata(extension.joinboard$getId());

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
}