package dev.nekotune.persistent_destruction.api;

import java.util.function.Function;

import dev.nekotune.persistent_destruction.common.PersistentDestructionConfig;
import dev.nekotune.persistent_destruction.common.server.extension.PDServerLevel_;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import net.minecraft.server.level.ServerLevel;

/**
 * Library of useful helper methods for developers.
 * 
 * @see PersistentDestructionClientAPI
 * @see PersistentDestructionAPI
 */
public final class PersistentDestructionServerAPI {

    /**
     * Gets the implementation of {@link IBlockDestructionService} being used to
     * track block destruction in the given level.
     * 
     * @param level The level to get the block destruction service for
     * @return Implementation of {@link IBlockDestructionService}
     * @apiNote Shorthand for {@link PDServerLevel_#blockDestruction}
     */
    public static IBlockDestructionService getDestructionInLevel(final ServerLevel level) {
        return PDServerLevel_.get(level).blockDestruction();
    }

    /**
     * Changes the implementation of {@link IBlockDestructionService} used for
     * tracking block destruction on the server.
     * 
     * @param modId   The ID of the mod setting the implementation. Used for
     *                debugging.
     * @param factory The factory method used to instantiate the chosen
     *                implementation of {@link IBlockDestructionService}
     * @return The previous factory method, overridden by the call to this method.
     * @apiNote Shorthand for
     *          {@link PersistentDestructionConfig#useDestructionService}
     */
    public static Function<ServerLevel, IBlockDestructionService> useDestructionService(final String modId,
            final Function<ServerLevel, IBlockDestructionService> factory) {
        return PersistentDestructionConfig.useDestructionService(modId, factory);
    }

    private PersistentDestructionServerAPI() {
    }
}
