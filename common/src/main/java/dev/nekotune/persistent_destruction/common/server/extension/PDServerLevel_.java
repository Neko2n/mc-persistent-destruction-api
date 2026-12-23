package dev.nekotune.persistent_destruction.common.server.extension;

import java.util.function.BooleanSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

import dev.nekotune.persistent_destruction.common.PersistentDestructionConfig;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.persistent_destruction.common.server.service.IChunkAware;
import dev.nekotune.persistent_destruction.common.server.service.ITickable;
import dev.nekotune.persistent_destruction.mixin.ClassExtensionMixin;
import dev.nekotune.persistent_destruction.mixin.minecraft.common.ServerLevelMixin;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * Extended logic appended to ServerLevels.
 *
 * @see ServerLevelMixin
 */
@ParametersAreNonnullByDefault
public final class PDServerLevel_ {

    /**
     * Returns the extension associated with the given server level.
     *
     * @param level The server level to get the extension for
     * @return SlashedServerLevel extension for the given server level
     */
    @SuppressWarnings("unchecked")
    public static PDServerLevel_ get(final ServerLevel level) {
        return ((ClassExtensionMixin<PDServerLevel_>) level).persistent_destruction$getExtension();
    }

    public final ServerLevel level;
    private final IBlockDestructionService blockDestruction;

    public PDServerLevel_(final ServerLevel level) {
        this.level = level;
        this.blockDestruction = PersistentDestructionConfig.getDestructionService().apply(level);
    }

    /**
     * @return Service for persistent block damage
     */
    public IBlockDestructionService blockDestruction() {
        return this.blockDestruction;
    }

    /**
     * @see ServerLevelMixin#persistent_destruction$hookTick
     */
    public void tick(final BooleanSupplier hasTimeLeft) {
        final IBlockDestructionService blockDestruction = this.blockDestruction();
        if (blockDestruction instanceof final ITickable tickable) {
            tickable.tick();
        }
    }

    /**
     * @see ServerLevelMixin#persistent_destruction$hookOnBlockStateChange
     */
    public void onBlockStateChange(final BlockPos pos, final BlockState oldState,
            final BlockState newState) {
        if (oldState.getBlock() != newState.getBlock()) {
            this.blockDestruction().clear(pos);
        }
    }

    public void onChunkUnload(final ChunkAccess chunk) {
        if (this.blockDestruction() instanceof final IChunkAware chunkAware) {
            chunkAware.onChunkUnload(chunk);
        }
    }
}
