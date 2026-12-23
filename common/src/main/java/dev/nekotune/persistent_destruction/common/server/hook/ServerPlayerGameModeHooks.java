package dev.nekotune.persistent_destruction.common.server.hook;

import dev.nekotune.persistent_destruction.common.PersistentDestructionConfig;
import dev.nekotune.persistent_destruction.common.core.IBlockBreakHandler;
import dev.nekotune.persistent_destruction.common.server.extension.PDServerLevel_;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.persistent_destruction.mixin.minecraft.common.ServerPlayerGameModeMixin;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public final class ServerPlayerGameModeHooks {

    /**
     * @see ServerPlayerGameModeMixin#persistent_destruction$hookIncrementDestroyProgress
     */
    public static void onIncrementDestroyProgress(final BlockState state, final BlockPos pos,
            final int startTick, final ServerLevel level, final ServerPlayer player) {
        if (!PersistentDestructionConfig.isDefaultPersistentDestructionEnabled())
            return;
        if (!player.mayInteract(level, pos))
            return;
        final IBlockDestructionService levelDestruction = PDServerLevel_.get(level).blockDestruction();
        final float damage = state.getDestroyProgress(player, level, pos);
        levelDestruction.add(player, pos, damage, IBlockBreakHandler.DEFAULT);
    }

    /**
     * @see ServerPlayerGameModeMixin#persistent_destruction$hookHandleBlockBreakAction
     */
    public static void onHandleBlockBreakAction(final BlockPos pos,
            final ServerboundPlayerActionPacket.Action action, final Direction face,
            final int maxBuildHeight, final int sequence,
            final ServerLevel level, final ServerPlayer player) {
        final IBlockDestructionService levelDestruction = PDServerLevel_.get(level).blockDestruction();
        if (action == ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK)
            levelDestruction.sync(player, pos);
    }

    private ServerPlayerGameModeHooks() {
    }
}
