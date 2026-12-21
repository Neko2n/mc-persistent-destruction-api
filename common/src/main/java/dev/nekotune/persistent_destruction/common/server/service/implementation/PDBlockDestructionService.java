package dev.nekotune.persistent_destruction.common.server.service.implementation;

import java.util.Collection;
import java.util.List;

import javax.annotation.Nullable;

import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import dev.nekotune.persistent_destruction.common.server.hook.ServerPlayerGameModeHooks;
import dev.nekotune.persistent_destruction.common.server.service.IWriteableBlockDestructionService;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.persistent_destruction.common.server.service.ITickableService;
import dev.nekotune.platform_api.api.Platform;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

/**
 * The default implementation of {@link IBlockDestructionService}
 */
public class PDBlockDestructionService implements IWriteableBlockDestructionService, ITickableService {

    private static final int REGEN_DELAY_TICKS = 100;
    private static final float REGEN_PER_TICK = 0.1f / SharedConstants.TICKS_PER_SECOND;

    private final Long2ObjectMap<BlockDestructionData> destructionData = new Long2ObjectOpenHashMap<>();
    private final Long2LongMap blockLastDamagedTicks = new Long2LongOpenHashMap();

    public final ServerLevel level;

    public PDBlockDestructionService(final ServerLevel level) {
        this.level = level;
    }

    protected int regenDelayTicks(final BlockDestructionData target) {
        return REGEN_DELAY_TICKS;
    }

    protected float regenPerTick(final BlockDestructionData target) {
        return REGEN_PER_TICK;
    }

    @Override
    public final BlockDestructionData get(final BlockPos blockPos) {
        return this.destructionData.getOrDefault(blockPos.asLong(),
                new BlockDestructionData(blockPos, 0f));
    }

    @Override
    public final Collection<BlockDestructionData> getDamaged() {
        return this.destructionData.values();
    }

    @Override
    public final ServerLevel level() {
        return this.level;
    }

    // Handles block regen
    @Override
    public final void tick() {
        final long now = this.level().getGameTime();
        List.copyOf(this.destructionData.values()).forEach(blockDestruction -> {
            final long key = blockDestruction.pos().asLong();
            final long lastDamagedTick = this.blockLastDamagedTicks
                    .getOrDefault(key, 0L);
            if (now - lastDamagedTick >= this.regenDelayTicks(blockDestruction)) {
                final BlockDestructionData healed = new BlockDestructionData(blockDestruction.pos(),
                        blockDestruction.damage() - this.regenPerTick(blockDestruction));
                this.put(null, healed);
                if (!healed.isDamaged())
                    this.blockLastDamagedTicks.remove(key);
            }
            this.onTicked(blockDestruction);
        });
    }

    /**
     * Called each time a {@link BlockDestructionData} object is updated in
     * {@link PDBlockDestructionService#tick}.
     * 
     * @param ticked The block destruction that was updated this tick
     */
    protected void onTicked(final BlockDestructionData ticked) {
    }

    /**
     * @see ServerPlayerGameModeHooks#onIncrementDestroyProgress
     */
    @Override
    public final void add(final @Nullable ServerPlayer breaker, final BlockPos blockPos,
            final float damage) {
        if (damage <= 0f)
            return;
        this.put(breaker, new BlockDestructionData(blockPos, this.get(blockPos).damage() + damage));
    }

    @Override
    public final void clear(final BlockPos blockPos) {
        this.put(null, new BlockDestructionData(blockPos, 0f));
    }

    private void put(final @Nullable ServerPlayer breaker, final BlockDestructionData data) {
        final BlockDestructionData old = this.get(data.pos());
        if (data.isDamaged())
            this.destructionData.put(data.pos().asLong(), data);
        else
            this.destructionData.remove(data.pos().asLong());
        final float delta = data.damage() - old.damage();
        if (delta > 0f)
            this.blockLastDamagedTicks.put(data.pos().asLong(), this.level().getGameTime());
        if (data.stage() != old.stage()) {
            final var payload = new BlockDestructionBroadcastPayload(data.pos(), data.stage());
            for (final ServerPlayer player : this.level.getChunkSource().chunkMap
                    .getPlayers(new ChunkPos(data.pos()), false)) {
                if (player == breaker)
                    continue;
                Platform.get().network().sendToClient(player, payload);
            }
        }
        this.onChanged(breaker, old, data);
    }

    /**
     * Called each time a change is made to a block's destruction data through a
     * call to {@link PDBlockDestructionService#put}.
     * 
     * @param breaker            The player responsible for the change in
     *                           destruction, or null if the destruction was not
     *                           caused by a player
     * @param oldDestructionData The block's old destruction data from before the
     *                           change was applied
     * @param newDestructionData The block's new destruction data
     */
    protected void onChanged(final @Nullable ServerPlayer breaker,
            final BlockDestructionData oldDestructionData,
            final BlockDestructionData newDestructionData) {
    }

    @Override
    public final void sync(final ServerPlayer player, final BlockPos pos) {
        Platform.get().network().sendToClient(player,
                new BlockDestructionBroadcastPayload(pos, this.get(pos).stage()));
    }

    public static record BlockDestructionBroadcastPayload(BlockPos pos, int stage) implements CustomPacketPayload {

        public static final Type<BlockDestructionBroadcastPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(PersistentDestruction.MOD_ID, "block_destruction_broadcast"));

        public static final StreamCodec<ByteBuf, BlockDestructionBroadcastPayload> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, BlockDestructionBroadcastPayload::pos,
                ByteBufCodecs.VAR_INT, BlockDestructionBroadcastPayload::stage,
                BlockDestructionBroadcastPayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
