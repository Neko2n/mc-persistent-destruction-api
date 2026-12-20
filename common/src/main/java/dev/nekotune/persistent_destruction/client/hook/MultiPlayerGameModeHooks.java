package dev.nekotune.persistent_destruction.client.hook;

import javax.annotation.Nullable;

import dev.nekotune.persistent_destruction.client.extension.PDLevelRenderer_;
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
        final @Nullable MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;
        if (gameMode == null || !gameMode.isDestroying())
            return;
        final PDLevelRenderer_ renderer = PDLevelRenderer_.get(Minecraft.getInstance().levelRenderer);
        renderer.raisePredictiveDestroyingProgress(gameMode, pos, renderer.getBlockDestruction(pos));
    }

    private MultiPlayerGameModeHooks() {
    }
}
