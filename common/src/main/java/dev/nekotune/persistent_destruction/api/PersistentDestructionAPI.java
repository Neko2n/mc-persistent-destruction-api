package dev.nekotune.persistent_destruction.api;

import dev.nekotune.persistent_destruction.common.PersistentDestructionConfig;

/**
 * Library of useful helper methods for developers.
 * 
 * @see PersistentDestructionClientAPI
 * @see PersistentDestructionServerAPI
 */
public final class PersistentDestructionAPI {

    /**
     * Makes all block damage persistent by default.
     * 
     * @apiNote Shorthand for
     *          {@link PersistentDestructionConfig#enableDefaultPersistentDestruction}
     */
    public static void enableDefaultPersistentDestruction() {
        PersistentDestructionConfig.enableDefaultPersistentDestruction();
    }

    /**
     * @return Whether all block damage should be persistent by default.
     * 
     * @apiNote Shorthand for
     *          {@link PersistentDestructionConfig#isDefaultPersistentDestructionEnabled}
     */
    public static boolean isDefaultPersistentDestructionEnabled() {
        return PersistentDestructionConfig.isDefaultPersistentDestructionEnabled();
    }

    private PersistentDestructionAPI() {
    }
}
