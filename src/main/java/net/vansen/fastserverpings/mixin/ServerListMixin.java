package net.vansen.fastserverpings.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.multiplayer.ServerList;
import net.vansen.fastserverpings.pipeline.utils.IconUtils;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ServerList.class)
public abstract class ServerListMixin {
    @WrapMethod(method = "load")
    private void fastping$lockLoad(Operation<Void> original) {
        synchronized (IconUtils.SERVERS_FILE_LOCK) {
            original.call();
        }
    }

    @WrapMethod(method = "save")
    private void fastping$lockSave(Operation<Void> original) {
        synchronized (IconUtils.SERVERS_FILE_LOCK) {
            original.call();
        }
    }
}
