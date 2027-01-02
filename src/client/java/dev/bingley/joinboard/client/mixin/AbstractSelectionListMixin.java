package dev.bingley.joinboard.client.mixin;

import dev.bingley.joinboard.client.config.ConfigManager;
import dev.bingley.joinboard.client.data.ServerMetadata;
import dev.bingley.joinboard.client.extension.ServerDataExtension;
import dev.bingley.joinboard.client.manager.ServerMetadataManager;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(AbstractSelectionList.class)
public class AbstractSelectionListMixin {
    @ModifyArg(method = "extractSelection", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V"),
            index = 0
    )
    private int modifyOutlineX0(int original) {
        AbstractSelectionList<?> list = (AbstractSelectionList<?>) (Object) this;

        if (!(list instanceof ServerSelectionList serverList)) {
            return original;
        }

        var selected = serverList.getSelected();
        if (!(selected instanceof ServerSelectionList.OnlineServerEntry)) {
            return original;
        }

        var config = ConfigManager.INSTANCE.getConfig().getServerCustomisation();

        var extension = (ServerDataExtension) ((ServerSelectionList.OnlineServerEntry) selected).getServerData();

        ServerMetadata metadata = ServerMetadataManager.INSTANCE.getMetadata(extension.joinboard$getId());

        if (!config.getShowColourStrips() || metadata == null || metadata.getColour() == null) {
            return original;
        }

        return original - config.getColourStripWidth();
    }
}