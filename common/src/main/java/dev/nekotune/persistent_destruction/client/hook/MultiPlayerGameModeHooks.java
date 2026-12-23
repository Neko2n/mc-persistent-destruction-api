package dev.nekotune.persistent_destruction.client.hook;

import javax.annotation.Nullable;

import dev.nekotune.persistent_destruction.client.PersistentDestructionClient;
import dev.nekotune.persistent_destruction.mixin.minecraft.client.MultiPlayerGameModeAccessor;
import dev.nekotune.persistent_destruction.mixin.minecraft.client.MultiPlayerGameModeMixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class MultiPlayerGameModeHooks {

    /**
     * @see MultiPlayerGameModeMixin#persistent_destruction$hookStartDestroyBlock
     */
    public static void onStartDestroyBlock(final BlockPos pos, final Direction face) {
        final Minecraft mc = Minecraft.getInstance();
        final @Nullable MultiPlayerGameMode gameMode = mc.gameMode;
        if (gameMode == null || !gameMode.isDestroying())
            return;
        final var accessor = (MultiPlayerGameModeAccessor) gameMode;
        final float damage = PersistentDestructionClient.getBlockDestruction(pos).damage();
        accessor.persistent_destruction$setDestroyProgress(damage);
    }

    private MultiPlayerGameModeHooks() {
    }
}
