package net.vansen.fastserverpings.mixin;

import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerData;
import net.vansen.fastserverpings.pipeline.utils.IconUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerSelectionList.OnlineServerEntry.class)
public abstract class OnlineServerEntryMixin {
    @Shadow
    @Final
    private ServerData serverData;

    @Inject(
            method = "updateServerList",
            at = @At("HEAD"),
            cancellable = true
    )
    // Vanilla only calls this when an icon changes
    private void fastping$queueSave(CallbackInfo ci) {
        IconUtils.queueSave(serverData);
        ci.cancel();
    }
}
