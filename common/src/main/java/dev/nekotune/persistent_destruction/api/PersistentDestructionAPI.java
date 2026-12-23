package dev.nekotune.persistent_destruction.api;

import dev.nekotune.persistent_destruction.common.PersistentDestructionConfig;
import dev.nekotune.persistent_destruction.common.core.content.IDestructionAction;
import dev.nekotune.persistent_destruction.common.core.content.registry.PDRegistries;
import net.minecraft.core.Registry;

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

    public static final class Registries {

        public static final Registry<IDestructionAction> DESTRUCTION_ACTIONS = PDRegistries.DESTRUCTION_ACTIONS;

        private Registries() {
        }
    }

    private PersistentDestructionAPI() {
    }
}
