package dev.nekotune.persistent_destruction.mixin.minecraft.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.nekotune.persistent_destruction.common.server.hook.PlayerChunkSenderHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.PlayerChunkSender;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.chunk.LevelChunk;

@Mixin(value = PlayerChunkSender.class)
public abstract class PlayerChunkSenderMixin {

    @Inject(method = "sendChunk", at = @At("TAIL"))
    private static void persistent_destruction$hookSendChunk(final ServerGamePacketListenerImpl packetListener,
            final ServerLevel level, final LevelChunk chunk, final CallbackInfo ci) {
        PlayerChunkSenderHooks.onSendChunk(packetListener, level, chunk);
    }
}
