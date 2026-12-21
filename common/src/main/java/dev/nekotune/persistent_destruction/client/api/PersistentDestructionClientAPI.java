package dev.nekotune.persistent_destruction.client.api;

import dev.nekotune.persistent_destruction.client.extension.PDLevelRenderer_;
import dev.nekotune.persistent_destruction.common.api.PersistentDestructionAPI;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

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

    /**
     * Get the destruction level being rendered for the given block.
     * 
     * @param pos The block to get the destruction level for
     * @return The destruction stage being rendered for the given block
     * @apiNote Shorthand for {@link PDLevelRenderer_#getBlockDestruction}
     */
    public int getRenderedBlockDestruction(final BlockPos pos) {
        return PDLevelRenderer_.get(Minecraft.getInstance().levelRenderer).getBlockDestruction(pos);
    }
    
    /**
     * Sets the block destruction to render for the given block.
     * 
     * @param blockPos The block to render the destruction for
     * @param stage    The destruction stage to render
     * @apiNote Shorthand for {@link PDLevelRenderer_#setBlockDestruction}
     */
    public void setRenderedBlockDestruction(final BlockPos blockPos, final int stage) {
        PDLevelRenderer_.get(Minecraft.getInstance().levelRenderer).setBlockDestruction(blockPos, stage);
    }

    private PersistentDestructionClientAPI() {
    }
}
