package dev.nekotune.persistent_destruction.mixin.minecraft.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;

@Mixin(value = MultiPlayerGameMode.class)
public interface MultiPlayerGameModeAccessor {

    @Accessor(value = "destroyBlockPos")
    public BlockPos persistent_destruction$getDestroyBlockPos();

    @Accessor(value = "destroyProgress")
    public float persistent_destruction$getDestroyProgress();

    @Accessor(value = "destroyProgress")
    public void persistent_destruction$setDestroyProgress(final float destroyProgress);
}
