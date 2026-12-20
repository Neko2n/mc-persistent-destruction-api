package dev.nekotune.persistent_destruction.common;

import java.util.function.Function;

import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.persistent_destruction.common.server.service.implementation.PDBlockDestructionService;
import net.minecraft.server.level.ServerLevel;

/**
 * For developers to configure the persistent destruction API.
 * 
 * Call {@link PersistentDestructionConfig#set} during mod setup to configure
 * how the persistent destruction API interacts with your mod.
 * 
 * @param allMiningIsPersistent                 Set to true for all mining to be
 *                                              persistent.
 * @param blockDestructionImplementationFactory Change this factory to use your
 *                                              own block damage system.
 */
public record PersistentDestructionConfig(
        boolean allMiningIsPersistent,
        Function<ServerLevel, IBlockDestructionService> blockDestructionImplementationFactory) {

    private static volatile PersistentDestructionConfig INSTANCE = new PersistentDestructionConfig(
            false,
            PDBlockDestructionService::new);

    public static void set(final PersistentDestructionConfig config) {
        PersistentDestructionConfig.INSTANCE = config;
    }

    public static PersistentDestructionConfig get() {
        return PersistentDestructionConfig.INSTANCE;
    }
}
