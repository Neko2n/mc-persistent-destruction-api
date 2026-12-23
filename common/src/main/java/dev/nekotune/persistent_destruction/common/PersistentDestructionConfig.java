package dev.nekotune.persistent_destruction.common;

import java.util.function.Function;

import javax.annotation.Nullable;

import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.persistent_destruction.common.server.service.implementation.IntegratedBlockDestructionService;
import net.minecraft.server.level.ServerLevel;

/**
 * For other mods to configure the persistent destruction API.
 */
public final class PersistentDestructionConfig {

    private static volatile boolean defaultPersistentDestruction = false;
    private static volatile Function<ServerLevel, IBlockDestructionService> blockDestructionServiceFactory = IntegratedBlockDestructionService::new;
    private static volatile @Nullable String blockDestructionServiceOwner = null;

    /**
     * Makes all block damage persistent by default.
     */
    public static void enableDefaultPersistentDestruction() {
        defaultPersistentDestruction = true;
    }

    /**
     * @return Whether all block damage should be persistent by default.
     */
    public static boolean isDefaultPersistentDestructionEnabled() {
        return defaultPersistentDestruction;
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
     */
    public static Function<ServerLevel, IBlockDestructionService> useDestructionService(final String modId,
            final Function<ServerLevel, IBlockDestructionService> factory) {
        if (blockDestructionServiceOwner != null) {

            // Built-in mod integration should not override custom mod integration
            if (modId.equals(PersistentDestruction.MOD_ID))
                return blockDestructionServiceFactory;

            // Warn when one mod's integration overrode another mod's integration
            PersistentDestruction.LOG.warn(
                    "Mod with ID {} overrode custom factory implementation from other mod with ID {}. You can ignore this message.",
                    modId, blockDestructionServiceOwner);
        }
        final Function<ServerLevel, IBlockDestructionService> overridden = blockDestructionServiceFactory;
        blockDestructionServiceFactory = factory;
        blockDestructionServiceOwner = modId;
        return overridden;
    }

    public static Function<ServerLevel, IBlockDestructionService> getDestructionService() {
        return blockDestructionServiceFactory;
    }

    private PersistentDestructionConfig() {
    }
}
