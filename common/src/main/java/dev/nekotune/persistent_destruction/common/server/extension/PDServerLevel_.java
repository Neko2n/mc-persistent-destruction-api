package dev.nekotune.persistent_destruction.common.server.extension;

import java.util.function.BooleanSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

import dev.nekotune.persistent_destruction.common.PersistentDestructionConfig;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.persistent_destruction.common.server.service.ITickableService;
import dev.nekotune.persistent_destruction.common.server.service.implementation.PDBlockDestructionService;
import dev.nekotune.persistent_destruction.mixin.ClassExtensionMixin;
import dev.nekotune.persistent_destruction.mixin.minecraft.common.ServerLevelMixin;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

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
        this.blockDestruction = PersistentDestructionConfig.get()
                .blockDestructionImplementationFactory().apply(level);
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
        if (blockDestruction instanceof final ITickableService tickable) {
            tickable.tick();
        }
    }

    /**
     * @see ServerLevelMixin#persistent_destruction$hookOnBlockStateChange
     */
    public void onBlockStateChange(final BlockPos pos, final BlockState oldState,
            final BlockState newState) {
        if (oldState.getBlock() != newState.getBlock()) {

            // Clear block destruction data when the block changes
            final IBlockDestructionService blockDestruction = this.blockDestruction();
            if (blockDestruction instanceof final PDBlockDestructionService slashedBlockDestruction) {
                slashedBlockDestruction.clear(pos);
            }
        }
    }
}
