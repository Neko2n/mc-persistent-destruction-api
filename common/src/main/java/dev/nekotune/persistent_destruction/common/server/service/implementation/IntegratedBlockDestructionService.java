package dev.nekotune.persistent_destruction.common.server.service.implementation;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import dev.nekotune.persistent_destruction.common.core.IBlockBreakHandler;
import dev.nekotune.persistent_destruction.common.core.network.payload.BlockDestructionBroadcastPayload;
import dev.nekotune.persistent_destruction.common.server.hook.ServerPlayerGameModeHooks;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.persistent_destruction.common.server.service.IChunkAware;
import dev.nekotune.persistent_destruction.common.server.service.ITickable;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongMaps;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The default implementation of {@link IBlockDestructionService}
 */
public class IntegratedBlockDestructionService implements IBlockDestructionService,
        ITickable, IChunkAware {

    private static final int REGEN_DELAY_TICKS = 100;
    private static final float REGEN_PER_TICK = 0.1f / SharedConstants.TICKS_PER_SECOND;

    // Chunk pos -> block pos -> destruction data
    private final Long2ObjectMap<Long2ObjectMap<BlockDestructionData>> destructionData = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectMap<Long2LongMap> blockLastDamagedTicks = new Long2ObjectOpenHashMap<>();

    public final ServerLevel level;

    public IntegratedBlockDestructionService(final ServerLevel level) {
        this.level = level;
    }

    protected int regenDelayTicks(final BlockDestructionData target) {
        return REGEN_DELAY_TICKS;
    }

    protected float regenPerTick(final BlockDestructionData target) {
        return REGEN_PER_TICK;
    }

    protected boolean destructionPersistsInUnloadedChunks() {
        return false;
    }

    @Override
    public final void onChunkLoad(final ChunkAccess chunk) {
    }

    @Override
    public final void onChunkUnload(final ChunkAccess chunk) {
        if (this.destructionPersistsInUnloadedChunks())
            return;
        final long chunkIndex = chunk.getPos().toLong();
        this.destructionData.remove(chunkIndex);
        this.blockLastDamagedTicks.remove(chunkIndex);
    }

    @Override
    public final BlockDestructionData get(final BlockPos blockPos) {
        return this.destructionData
                .getOrDefault(ChunkPos.asLong(blockPos), Long2ObjectMaps.emptyMap())
                .getOrDefault(blockPos.asLong(), new BlockDestructionData(blockPos, 0f));
    }

    @Override
    public final Collection<BlockDestructionData> getActive() {
        final HashSet<BlockDestructionData> damaged = new HashSet<>();
        this.forEach(damaged::add);
        return damaged;
    }

    @Override
    public final Collection<BlockDestructionData> getActiveInChunk(final ChunkPos chunkPos) {
        return Set.copyOf(this.destructionData
                .getOrDefault(chunkPos.toLong(), Long2ObjectMaps.emptyMap())
                .values());
    }

    @Override
    public final void forEach(final Consumer<BlockDestructionData> consumer) {
        this.destructionData.values()
                .forEach(inChunk -> inChunk.values()
                        .forEach(consumer));
    }

    @Override
    public final ServerLevel level() {
        return this.level;
    }

    @Override
    public final void tick() {
        final HashSet<BlockDestructionData> snapshot = new HashSet<>();
        this.forEach(snapshot::add);
        final HashSet<BlockDestructionData> healedBlocks = new HashSet<>();
        snapshot.forEach((final BlockDestructionData blockDestruction) -> {
            final long chunkIndex = ChunkPos.asLong(blockDestruction.pos());
            final long blockIndex = blockDestruction.pos().asLong();
            final long now = this.level().getGameTime();
            final long lastDamagedTick = this.blockLastDamagedTicks
                    .getOrDefault(chunkIndex, Long2LongMaps.EMPTY_MAP)
                    .getOrDefault(blockIndex, 0L);
            if (now - lastDamagedTick >= this.regenDelayTicks(blockDestruction)) {
                final BlockDestructionData healed = new BlockDestructionData(blockDestruction.pos(),
                        blockDestruction.damage() - this.regenPerTick(blockDestruction));
                healedBlocks.add(healed);
                if (!healed.isDamaged()) {
                    final @Nullable Long2LongMap map = this.blockLastDamagedTicks.get(chunkIndex);
                    if (map != null) {
                        map.remove(blockIndex);
                        if (map.isEmpty())
                            this.blockLastDamagedTicks.remove(chunkIndex);
                    }
                }
            }
            this.onTicked(blockDestruction);
        });
        this.put(null, healedBlocks, IBlockBreakHandler.DEFAULT);
    }

    /**
     * Called each time a {@link BlockDestructionData} object is updated in
     * {@link IntegratedBlockDestructionService#tick}.
     * 
     * @param ticked The block destruction that was updated this tick
     */
    protected void onTicked(final BlockDestructionData ticked) {
    }

    /**
     * @see ServerPlayerGameModeHooks#onIncrementDestroyProgress
     */
    @Override
    public final void add(final @Nullable Entity breaker, final BlockPos blockPos,
            final float damage, final IBlockBreakHandler breakHandler) {
        if (damage <= 0f)
            return;
        final float added = this.get(blockPos).damage() + damage;
        this.put(breaker, Set.of(new BlockDestructionData(blockPos, added)), breakHandler);
    }

    @Override
    public void add(final @Nullable Entity breaker,
            final Collection<BlockDestructionData> destruction,
            final IBlockBreakHandler breakHandler) {
        this.put(breaker, destruction.stream()
                .filter(d -> d.isDamaged())
                .map(d -> new BlockDestructionData(d.pos(), this.get(d.pos()).damage() + d.damage()))
                .toList(), breakHandler);
    }

    @Override
    public final void clear(final BlockPos blockPos) {
        this.put(null, Set.of(new BlockDestructionData(blockPos, 0f)),
                IBlockBreakHandler.DEFAULT);
    }

    @Override
    public final void clear(final Collection<BlockPos> blocks) {
        this.put(null, blocks.stream()
                .map(pos -> new BlockDestructionData(pos, 0f))
                .toList(), IBlockBreakHandler.DEFAULT);
    }

    private void put(final @Nullable Entity breaker,
            final Collection<BlockDestructionData> destruction,
            final IBlockBreakHandler breakHandler) {
        if (destruction.isEmpty())
            return;

        final HashSet<BlockDestructionData> toSync = new HashSet<>();
        destruction.forEach((final BlockDestructionData blockDestruction) -> {
            final BlockPos pos = blockDestruction.pos();
            final long chunkIndex = ChunkPos.asLong(pos);
            final long blockIndex = pos.asLong();
            final BlockDestructionData old = this.get(pos);
            if (blockDestruction.isDamaged() && !blockDestruction.isBroken()) {
                this.destructionData
                        .computeIfAbsent(chunkIndex, $ -> new Long2ObjectOpenHashMap<>())
                        .put(blockIndex, blockDestruction);
                final float delta = blockDestruction.damage() - old.damage();
                if (delta > 0f)
                    this.blockLastDamagedTicks
                            .computeIfAbsent(chunkIndex, $ -> new Long2LongOpenHashMap())
                            .put(blockIndex, level.getGameTime());
            } else {
                final @Nullable Long2ObjectMap<BlockDestructionData> map1 = this.destructionData.get(chunkIndex);
                if (map1 != null) {
                    map1.remove(blockIndex);
                    if (map1.isEmpty())
                        this.destructionData.remove(chunkIndex);
                }
                final @Nullable Long2LongMap map2 = this.blockLastDamagedTicks.get(chunkIndex);
                if (map2 != null) {
                    map2.remove(blockIndex);
                    if (map2.isEmpty())
                        this.blockLastDamagedTicks.remove(chunkIndex);
                }
            }

            this.onChanged(breaker, old, blockDestruction);

            if (blockDestruction.isBroken()) {
                if (old.isDamaged())
                    toSync.add(new BlockDestructionData(pos, 0f));
                final BlockState state = level.getBlockState(pos);
                if (!state.isAir()) {
                    breakHandler.breakBlock(level, pos, state, breaker);
                }
            } else if (blockDestruction.stage() != old.stage()) {
                toSync.add(blockDestruction);
            }
        });

        // Replicate changes to tracking players
        for (final ServerPlayer player : level.players()) {
            final Collection<BlockDestructionData> toSyncToPlayer = toSync.stream()
                    .filter(d -> {
                        final ChunkPos chunkPos = new ChunkPos(d.pos());
                        return player.getChunkTrackingView().contains(chunkPos)
                                && !player.connection.chunkSender.isPending(chunkPos.toLong());
                    })
                    .toList();
            if (toSyncToPlayer.isEmpty())
                continue;
            this.sync(player, new BlockDestructionBroadcastPayload(toSyncToPlayer));
        }
    }

    /**
     * Called each time a change is made to a block's destruction data through a
     * call to {@link IntegratedBlockDestructionService#put}.
     * 
     * @param breaker            The entity responsible for the change in
     *                           destruction, or null if the destruction was not
     *                           caused by an entity
     * @param oldDestructionData The block's old destruction data from before the
     *                           change was applied
     * @param newDestructionData The block's new destruction data
     */
    protected void onChanged(final @Nullable Entity breaker,
            final BlockDestructionData oldDestructionData,
            final BlockDestructionData newDestructionData) {
    }
}
