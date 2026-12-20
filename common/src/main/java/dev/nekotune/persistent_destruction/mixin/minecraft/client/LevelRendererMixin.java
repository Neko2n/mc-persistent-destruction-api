package dev.nekotune.persistent_destruction.mixin.minecraft.client;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.nekotune.persistent_destruction.client.extension.PDLevelRenderer_;
import dev.nekotune.persistent_destruction.mixin.ClassExtensionMixin;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = LevelRenderer.class)
public abstract class LevelRendererMixin implements ClassExtensionMixin<PDLevelRenderer_> {

    @Unique
    private final PDLevelRenderer_ persistent_destruction$levelRendererExtension = new PDLevelRenderer_(
            (LevelRenderer) (Object) this);

    @Override
    public PDLevelRenderer_ persistent_destruction$getExtension() {
        return this.persistent_destruction$levelRendererExtension;
    }

    @Inject(method = "setLevel", at = @At("HEAD"))
    private void persistent_destruction$hookSetLevel(final @Nullable ClientLevel level,
            final CallbackInfo ci) {
        this.persistent_destruction$levelRendererExtension.setLevel(level);
    }

    @Inject(method = "blockChanged", at = @At("HEAD"))
    private void persistent_destruction$hookBlockChanged(final BlockGetter level, final BlockPos pos,
            final BlockState oldState, final BlockState newState, final int flags, final CallbackInfo ci) {
        this.persistent_destruction$levelRendererExtension.blockChanged(level, pos, oldState, newState, flags);
    }

    @Inject(method = "destroyBlockProgress", at = @At("HEAD"), cancellable = true)
    private void persistent_destruction$hookDestroyBlockProgress(final int breakerId,
            final BlockPos pos, final int progress, final CallbackInfo ci) {
        this.persistent_destruction$levelRendererExtension.destroyBlockProgress(breakerId, pos, progress, ci);
    }

    @Inject(method = "onChunkLoaded", at = @At("HEAD"))
    private void persistent_destruction$hookOnChunkLoaded(final ChunkPos chunkPos,
            final CallbackInfo ci) {
        this.persistent_destruction$levelRendererExtension.onChunkLoaded(chunkPos);
    }
}
