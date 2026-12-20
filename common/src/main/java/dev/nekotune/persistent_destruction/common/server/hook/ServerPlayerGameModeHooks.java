package dev.nekotune.persistent_destruction.common.server.hook;

import dev.nekotune.persistent_destruction.common.PersistentDestructionConfig;
import dev.nekotune.persistent_destruction.common.server.extension.PDServerLevel_;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.persistent_destruction.common.server.service.IWriteableBlockDestructionService;
import dev.nekotune.persistent_destruction.mixin.minecraft.common.ServerPlayerGameModeMixin;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public final class ServerPlayerGameModeHooks {

    /**
     * @see ServerPlayerGameModeMixin#persistent_destruction$hookIncrementDestroyProgress
     */
    public static void onIncrementDestroyProgress(final BlockState state, final BlockPos pos,
            final int startTick, final ServerLevel level, final ServerPlayer player) {
        if (!PersistentDestructionConfig.get().allMiningIsPersistent())
            return;
        final IBlockDestructionService destruction = PDServerLevel_.get(level).blockDestruction();
        if (destruction instanceof final IWriteableBlockDestructionService writeable) {
            final float damage = state.getDestroyProgress(player, level, pos);
            writeable.add(player, pos, damage);
        }
    }

    private ServerPlayerGameModeHooks() {
    }
}
