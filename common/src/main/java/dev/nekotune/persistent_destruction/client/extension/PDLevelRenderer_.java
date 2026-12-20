package dev.nekotune.persistent_destruction.client.extension;

import java.util.SortedSet;
import java.util.TreeSet;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import dev.nekotune.persistent_destruction.mixin.ClassExtensionMixin;
import dev.nekotune.persistent_destruction.mixin.minecraft.client.LevelRendererAccessor;
import dev.nekotune.persistent_destruction.mixin.minecraft.client.LevelRendererMixin;
import dev.nekotune.persistent_destruction.mixin.minecraft.client.MultiPlayerGameModeAccessor;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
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
    }

    /**
     * @return Whether to use the mod's custom block damage renderer
     */
    public boolean useCustomBlockDestructionRenderer() {
        return PDLevelRenderer_.blockDamageRendererEnabled
                && !PersistentDestruction.Dependencies.MULTI_MINE.isLoaded();
    }

    /**
     * @see LevelRendererMixin#persistent_destruction$hookSetLevel
     */
    public void setLevel(final @Nullable ClientLevel level) {
        if (this.level != level) {
            this.level = level;
            for (final long key : this.persistentBlockDestruction.keySet().toLongArray())
                this.clearBlockDestruction(BlockPos.of(key));
        }
    }

    /**
     * @see LevelRendererMixin#persistent_destruction$hookBlockChanged
     */
    public void blockChanged(final BlockGetter level, final BlockPos pos,
            final BlockState oldState, final BlockState newState, final int flags) {
        if (this.useCustomBlockDestructionRenderer()
                && oldState.getBlock() != newState.getBlock())
            this.clearBlockDestruction(pos);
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
        if (progress >= 0 && progress < 10 && progress > this.getBlockDestruction(blockPos))
            this.setBlockDestruction(blockPos, progress);
    }

    /**
     * @see LevelRendererMixin#persistent_destruction$hookOnChunkLoaded
     */
    public void onChunkLoaded(final ChunkPos chunkPos) {
        for (final long key : this.persistentBlockDestruction.keySet().toLongArray()) {
            final BlockPos pos = BlockPos.of(key);
            if (new ChunkPos(pos).equals(chunkPos))
                this.clearBlockDestruction(pos);
        }
    }

    public void raisePredictiveDestroyingProgress(final MultiPlayerGameMode gameMode,
            final BlockPos blockPos, final int stage) {
        if (!this.useCustomBlockDestructionRenderer())
            return;
        final var accessor = (MultiPlayerGameModeAccessor) gameMode;
        if (accessor.persistent_destruction$getDestroyBlockPos().equals(blockPos))
            accessor.persistent_destruction$setDestroyProgress(
                    Math.max(accessor.persistent_destruction$getDestroyProgress(), stage / 10f));
    }

    /**
     * Get the destruction level being rendered for the given block.
     * 
     * @param pos The block to get the destruction level for
     * @return The destruction stage being rendered for the given block
     */
    public int getBlockDestruction(final BlockPos pos) {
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
    public void setBlockDestruction(final BlockPos blockPos, final int stage) {
        this.clearBlockDestruction(blockPos);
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
    public void clearBlockDestruction(final BlockPos blockPos) {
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
