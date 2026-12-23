package dev.nekotune.persistent_destruction.api;

import dev.nekotune.persistent_destruction.client.PersistentDestructionClient;
import dev.nekotune.persistent_destruction.client.extension.PDLevelRenderer_;
import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import dev.nekotune.persistent_destruction.common.core.definition.IDestructionAction;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

/**
 * Library of useful helper methods for developers.
 * 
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

    /**
     * Get the local destruction data for the given block.
     * 
     * @param pos The block to get the destruction of
     * @return The local destruction data for the given block
     * @apiNote Shorthand for
     *          {@link PersistentDestructionClient#getBlockDestruction}
     */
    public static BlockDestructionData getBlockDestruction(final BlockPos pos) {
        return PersistentDestructionClient.getBlockDestruction(pos);
    }

    /**
     * Executes a destruction action on the given block position.
     * 
     * @param action The destruction action to execute
     * @param pos The position of the block to use the action on
     * @apiNote Shorthand for
     *          {@link PersistentDestructionClient#localPlayerUseDestructionAction}
     */
    public static void localPlayerUseDestructionAction(final IDestructionAction action,
            final BlockPos pos) {
        PersistentDestructionClient.localPlayerUseDestructionAction(action, pos);
    }

    /**
     * Get the destruction level being rendered for the given block.
     * 
     * @param pos The block to get the destruction level for
     * @return The destruction stage being rendered for the given block
     * @apiNote Shorthand for {@link PDLevelRenderer_#getBlockDestruction}
     */
    public static int getRenderedBlockDestructionStage(final BlockPos pos) {
        return PDLevelRenderer_.get(Minecraft.getInstance().levelRenderer)
                .getRenderedBlockDestructionStage(pos);
    }

    private PersistentDestructionClientAPI() {
    }
}
