package dev.nekotune.persistent_destruction.common.server.service;

import java.util.Collection;
import java.util.function.Consumer;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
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
     * @return Collection of all blocks with active destruction data.
     */
    public Collection<BlockDestructionData> getDamaged();

    /**
     * @return The level this service is bound to.
     */
    public Level level();

    /**
     * Runs a consumer on all elements returned by
     * {@link IBlockDestructionService#getDamaged}.
     * 
     * @param consumer The consumer to apply
     */
    public default void forEach(final Consumer<BlockDestructionData> consumer) {
        this.getDamaged().forEach(consumer);
    }

    public static record BlockDestructionData(BlockPos pos, float damage) {

        public static final StreamCodec<ByteBuf, BlockDestructionData> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, BlockDestructionData::pos,
                ByteBufCodecs.FLOAT, BlockDestructionData::damage,
                BlockDestructionData::new);

        public BlockDestructionData {
            pos = pos.immutable();
            damage = Math.clamp(damage, 0f, 1f);
        }

        public boolean isBroken() {
            return this.damage() == 1f;
        }

        public boolean isDamaged() {
            return this.damage() > 0f;
        }

        public int stage() {
            if (!this.isDamaged())
                return -1;
            if (this.isBroken())
                return 10;
            return (int) (this.damage() * 10f);
        }
    }
}
