package dev.nekotune.persistent_destruction.common.server.service;

import java.util.Collection;
import java.util.function.Consumer;

import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import net.minecraft.core.BlockPos;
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
}
