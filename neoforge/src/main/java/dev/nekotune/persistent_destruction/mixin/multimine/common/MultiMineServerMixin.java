package dev.nekotune.persistent_destruction.mixin.multimine.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import atomicstryker.multimine.common.MultiMineServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Disable MultiMine in favor of Persistent Destruction API
 */
@Mixin(value = MultiMineServer.class, remap = false)
public abstract class MultiMineServerMixin {

    // Ignore client packets
    @Inject(method = "onClientSentPartialBlockPacket", at = @At("HEAD"), cancellable = true)
    private void persistent_destruction$disableOnClientSentPartialBlockPacket(final ServerPlayer player,
            final int x, final int y, final int z, final float value, final CallbackInfo ci) {
        ci.cancel();
    }

    // Disable ticking
    @Inject(method = "onTick", at = @At("HEAD"), cancellable = true)
    private void persistent_destruction$disableOnTick(final LevelTickEvent.Post event,
            final CallbackInfo ci) {
        ci.cancel();
    }

    // Skip syncing to players when they log in
    @Inject(method = "onPlayerLogin", at = @At("HEAD"), cancellable = true)
    private void persistent_destruction$disableOnPlayerLogin(final PlayerEvent.PlayerLoggedInEvent event,
            final CallbackInfo ci) {
        ci.cancel();
    }

    // Skip block break hook
    @Inject(method = "onBlockBreak", at = @At("HEAD"), cancellable = true)
    private void persistent_destruction$disableOnBlockBreak(final BlockEvent.BreakEvent event,
            final CallbackInfo ci) {
        ci.cancel();
    }
}
