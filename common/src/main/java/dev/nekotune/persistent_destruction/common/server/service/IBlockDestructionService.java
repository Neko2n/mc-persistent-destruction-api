package dev.nekotune.persistent_destruction.common.server.service;

import java.util.Collection;
import java.util.Set;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import dev.nekotune.persistent_destruction.common.core.IBlockBreakHandler;
import dev.nekotune.persistent_destruction.common.core.network.payload.BlockDestructionBroadcastPayload;
import dev.nekotune.platform_api.api.Platform;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/**
 * The read-only interface for a persistent block destruction service.
 * 
 * @see IWriteableBlockDestructionService
 */
public interface IBlockDestructionService {

    /**
     * Gets the block destruction data for the given block.
     * 
     * @param blockPos The block to read the destruction data for
     * @return Destruction data for the given block
     */
    public BlockDestructionData get(final BlockPos blockPos);

    /**
     * @return Collection of all blocks with active destruction data
     * @implNote Implementations should return an immutable set
     */
    public Collection<BlockDestructionData> getActive();

    /**
     * @param chunk Filters for only blocks in this chunk
     * @return Collection of all blocks with active destruction data in the given
     *         chunk
     * @implNote Implementations should return an immutable set
     */
    public Collection<BlockDestructionData> getActiveInChunk(final ChunkPos chunk);

    /**
     * @return The level this service is bound to.
     */
    public Level level();

    /**
     * Runs a consumer on all elements returned by
     * {@link IBlockDestructionService#getActive}.
     * 
     * @param consumer The consumer to apply
     */
    public void forEach(final Consumer<BlockDestructionData> consumer);

    /**
     * Adds persistent destruction to the given block.
     * 
     * @param breaker      The entity responsible for the destruction, or null if
     *                     the
     *                     destruction was not caused by an entity.
     * @param blockPos     The block to add destruction to
     * @param damage       Amount of destruction to add. Values <= 0 are ignored.
     * @param breakHandler How to handle when blocks' destruction values reach 1
     */
    public void add(final @Nullable Entity breaker, final BlockPos blockPos,
            final float damage, final IBlockBreakHandler breakHandler);

    /**
     * Adds persistent destruction to many blocks at once.
     * 
     * @param breaker     The entity responsible for the destruction, or null if the
     *                    destruction was not caused by an entity.
     * @param destruction The destruction to add
     * @param breakHandler How to handle when blocks' destruction values reach 1
     */
    public void add(final @Nullable Entity breaker,
            final Collection<BlockDestructionData> destruction,
            final IBlockBreakHandler breakHandler);

    /**
     * Clears persistent destruction from the given block.
     * 
     * @param blockPos The block to clear destruction from
     */
    public void clear(final BlockPos blockPos);

    /**
     * Clears persistent destruction from many blocks.
     * 
     * @param blocks The block positions to clear destruction from
     */
    public void clear(final Collection<BlockPos> blocks);

    /**
     * Syncs the destruction data for the given block to the given player.
     * 
     * @param player   The player to sync destruction data to
     * @param blockPos The block to sync the destruction data of
     */
    public default void sync(final ServerPlayer player, final BlockPos blockPos) {
        this.sync(player, new BlockDestructionBroadcastPayload(Set.of(this.get(blockPos))));
    }

    /**
     * Syncs all active destruction data in the given chunk to the given player.
     * 
     * @param player   The player to sync destruction data to
     * @param chunkPos The chunk to sync the destruction data of
     */
    public default void sync(final ServerPlayer player, final ChunkPos chunkPos) {
        this.sync(player, new BlockDestructionBroadcastPayload(this.getActiveInChunk(chunkPos)));
    }

    /**
     * Syncs the given destruction data to the given player.
     * 
     * @param player  The player to sync destruction data to
     * @param payload The destruction data to sync to the player
     */
    public default void sync(final ServerPlayer player,
            final BlockDestructionBroadcastPayload payload) {
        Platform.get().network().sendToClient(player, payload);
    }
}
