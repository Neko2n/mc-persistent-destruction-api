package dev.nekotune.persistent_destruction.client.api;

import dev.nekotune.persistent_destruction.client.extension.PDLevelRenderer_;
import dev.nekotune.persistent_destruction.common.api.PersistentDestructionAPI;

/**
 * Library of useful helper methods for developers.
 * @see PersistentDestructionAPI
 */
public final class PersistentDestructionClientAPI {

    /**
     * Disables the mod's custom block damage rendering.
     * Only use this if incompatibility with another mod's block cracks is
     * unavoidable.
     * 
     * @apiNote Shorthand for setting
     *          {@link PDLevelRenderer_#blockDamageRendererEnabled} to false.
     */
    public static void disableBlockDestructionRenderer() {
        PDLevelRenderer_.blockDamageRendererEnabled = false;
    }

    private PersistentDestructionClientAPI() {
    }
}
