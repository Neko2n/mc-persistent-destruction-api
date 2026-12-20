package dev.nekotune.persistent_destruction.common.api;

import java.util.function.Function;

import dev.nekotune.persistent_destruction.client.api.PersistentDestructionClientAPI;
import dev.nekotune.persistent_destruction.common.PersistentDestructionConfig;
import dev.nekotune.persistent_destruction.common.server.extension.PDServerLevel_;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import net.minecraft.server.level.ServerLevel;

/**
 * Library of useful helper methods for developers.
 * @see PersistentDestructionClientAPI
 */
public final class PersistentDestructionAPI {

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
     * Sets the implementation of {@link IBlockDestructionService} Persistent
     * Destruction uses to track the destruction of blocks.
     * 
     * @param factory The factory method used to instantiate your implementation of
     *                {@link IBlockDestructionService}
     * @apiNote Shorthand for setting
     *          {@link PersistentDestructionConfig#blockDestructionImplementationFactory}
     */
    public static void useDestructionService(final Function<ServerLevel, IBlockDestructionService> factory) {
        final PersistentDestructionConfig cfg = PersistentDestructionConfig.get();
        PersistentDestructionConfig.set(new PersistentDestructionConfig(
                cfg.allMiningIsPersistent(),
                factory));
    }

    /**
     * @apiNote Shorthand for {@link PersistentDestructionConfig#get}
     */
    public static PersistentDestructionConfig getConfig() {
        return PersistentDestructionConfig.get();
    }

    /**
     * @apiNote Shorthand for {@link PersistentDestructionConfig#set}
     */
    public static void setConfig(final PersistentDestructionConfig config) {
        PersistentDestructionConfig.set(config);
    }

    private PersistentDestructionAPI() {
    }
}
