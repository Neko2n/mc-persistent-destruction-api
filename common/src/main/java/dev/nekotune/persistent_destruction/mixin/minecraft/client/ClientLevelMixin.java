package dev.nekotune.persistent_destruction.mixin.minecraft.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.nekotune.persistent_destruction.client.PersistentDestructionClient;
import net.minecraft.client.multiplayer.ClientLevel;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {

    @Inject(method = "handleBlockChangedAck", at = @At("TAIL"))
    private void persistent_destruction$hookHandleBlockChangedAck(final int sequence,
            final CallbackInfo ci) {
        PersistentDestructionClient.onHandleBlockChangedAck(sequence);
    }
}
