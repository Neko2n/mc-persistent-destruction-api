package dev.nekotune.persistent_destruction.client.extension;

import java.util.SortedSet;
import java.util.TreeSet;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.nekotune.persistent_destruction.client.PersistentDestructionClient;
import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import dev.nekotune.persistent_destruction.mixin.ClassExtensionMixin;
import dev.nekotune.persistent_destruction.mixin.minecraft.client.LevelRendererAccessor;
import dev.nekotune.persistent_destruction.mixin.minecraft.client.LevelRendererMixin;
import dev.nekotune.platform_api.api.Platform;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Extended logic appended to the LevelRenderer.
 *
 * @see LevelRendererMixin
 */
@ParametersAreNonnullByDefault
public final class PDLevelRenderer_ {

    /**
     * When false, level renderers use vanilla's block destruction rendering.
     * 
     * @apiNote Set this to false to use your own block destruction rendering,
     *          eg. for compatibility with another mod's persistent block
     *          destruction system.
     */
    public static volatile boolean blockDamageRendererEnabled = true;

    /**
     * Returns the extension associated with the given level renderer.
     *
     * @param levelRenderer The level renderer to get the extension for
     * @return SlashedLevelRenderer extension for the given level renderer
     */
    @SuppressWarnings("unchecked")
    public static PDLevelRenderer_ get(final LevelRenderer levelRenderer) {
        return ((ClassExtensionMixin<PDLevelRenderer_>) levelRenderer).persistent_destruction$getExtension();
    }

    public final LevelRenderer levelRenderer;
    private @Nullable ClientLevel level = null;
    private final Long2ObjectMap<BlockDestructionProgress> persistentBlockDestruction = new Long2ObjectOpenHashMap<>();

    public PDLevelRenderer_(final LevelRenderer levelRenderer) {
        this.levelRenderer = levelRenderer;

        // Clear rendered block cracks when the chunk they're in is unloaded
        Platform.get().events().onChunkUnloadEvent().subscribe(payload -> {
            if (!this.useCustomBlockDestructionRenderer()
                    || !payload.level().isClientSide())
                return;
            for (final long key : this.persistentBlockDestruction.keySet().toLongArray()) {
                final BlockPos pos = BlockPos.of(key);
                if (new ChunkPos(pos).equals(payload.chunk().getPos()))
                    this.clearRenderedBlockDestruction(pos);
            }
        });
    }

    /**
     * @return Whether to use the mod's custom block damage renderer
     */
    protected boolean useCustomBlockDestructionRenderer() {
        return PDLevelRenderer_.blockDamageRendererEnabled;
    }

    /**
     * @see LevelRendererMixin#persistent_destruction$hookSetLevel
     */
    public void setLevel(final @Nullable ClientLevel level) {
        if (this.level != level) {
            this.level = level;
            for (final long key : this.persistentBlockDestruction.keySet().toLongArray())
                this.clearRenderedBlockDestruction(BlockPos.of(key));
        }
    }

    /**
     * @see LevelRendererMixin#persistent_destruction$hookBlockChanged
     */
    public void blockChanged(final BlockGetter level, final BlockPos pos,
            final BlockState oldState, final BlockState newState, final int flags) {
        if (this.useCustomBlockDestructionRenderer()
                && oldState.getBlock() != newState.getBlock()) {
            this.clearRenderedBlockDestruction(pos);
            final BlockDestructionData d = PersistentDestructionClient
                    .getBlockDestruction(pos);
            if (!newState.isAir() && d.isDamaged() && !d.isBroken())
                this.setRenderedBlockDestructionStage(pos, d.stage());
        }
    }

    /**
     * @see LevelRendererMixin#persistent_destruction$hookDestroyBlockProgress
     */
    public void destroyBlockProgress(final int breakerId, final BlockPos blockPos,
            final int progress, final CallbackInfo ci) {
        if (!this.useCustomBlockDestructionRenderer())
            return;
        final @Nullable LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || breakerId != player.getId())
            return;
        ci.cancel();
        if (progress >= 0 && progress < 10 && progress > this.getRenderedBlockDestructionStage(blockPos))
            this.setRenderedBlockDestructionStage(blockPos, progress);
    }

    /**
     * Get the destruction level being rendered for the given block.
     * 
     * @param pos The block to get the destruction level for
     * @return The destruction stage being rendered for the given block
     */
    public int getRenderedBlockDestructionStage(final BlockPos pos) {
        final @Nullable BlockDestructionProgress current = this.persistentBlockDestruction
                .get(pos.asLong());
        return current == null ? -1 : current.getProgress();
    }

    /**
     * Sets the block destruction to render for the given block.
     * 
     * @param blockPos The block to render the destruction for
     * @param stage    The destruction stage to render
     */
    public void setRenderedBlockDestructionStage(final BlockPos blockPos, final int stage) {
        if (!this.useCustomBlockDestructionRenderer())
            return;
        this.clearRenderedBlockDestruction(blockPos);
        final var entry = new BlockDestructionProgress(Integer.MIN_VALUE, blockPos.immutable());
        entry.setProgress(stage);
        this.persistentBlockDestruction.put(blockPos.asLong(), entry);
        this.destructionProgress().computeIfAbsent(blockPos.asLong(), $ -> new TreeSet<>()).add(entry);
    }

    /**
     * Clears block destruction rendering from the given block position.
     * 
     * @param blockPos The position to clear the destruction rendering for
     */
    public void clearRenderedBlockDestruction(final BlockPos blockPos) {
        if (!this.useCustomBlockDestructionRenderer())
            return;
        final @Nullable BlockDestructionProgress entry = this.persistentBlockDestruction
                .remove(blockPos.asLong());
        final @Nullable SortedSet<BlockDestructionProgress> set = this.destructionProgress().get(blockPos.asLong());
        if (entry == null || set == null)
            return;
        set.remove(entry);
        if (set.isEmpty())
            this.destructionProgress().remove(blockPos.asLong());
    }

    private Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress() {
        return ((LevelRendererAccessor) this.levelRenderer).persistent_destruction$getDestructionProgress();
    }
}
