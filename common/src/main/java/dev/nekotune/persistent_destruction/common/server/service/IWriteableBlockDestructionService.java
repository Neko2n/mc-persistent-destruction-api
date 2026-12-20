package dev.nekotune.persistent_destruction.common.server.service;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

/**
 * The writeable form of {@link IBlockDestructionService}
 */
public interface IWriteableBlockDestructionService extends IBlockDestructionService {

    /**
     * Adds persistent destruction to the given block.
     * 
     * @param breaker  The player responsible for the destruction, or null if the
     *                 destruction was not caused by a player.
     * @param blockPos The block to add destruction to
     * @param damage   Amount of destruction to add. Values <= 0 are ignored.
     */
    public void add(final @Nullable ServerPlayer breaker, final BlockPos blockPos,
            final float damage);

    /**
     * Clears persistent destruction from the given block.
     * 
     * @param blockPos The block to clear destruction from
     */
    public void clear(final BlockPos blockPos);

    /**
     * Syncs the destruction data for the given block to the given player.
     * 
     * @param player The player to sync the block's destruction data to
     * @param pos    The block to sync the destruction data of
     */
    public void sync(final ServerPlayer player, final BlockPos pos);

    /**
     * Syncs the destruction data for all blocks in a given chunk to the given
     * player.
     * 
     * @param player   The player to sync the blocks' destruction data to
     * @param chunkPos The chunk to sync the block destruction data of
     */
    public default void syncChunk(final ServerPlayer player, final ChunkPos chunkPos) {
        this.forEach(data -> {
            if (new ChunkPos(data.pos()).equals(chunkPos))
                this.sync(player, data.pos());
        });
    }
}
