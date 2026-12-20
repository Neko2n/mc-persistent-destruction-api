package dev.nekotune.persistent_destruction.mixin.minecraft.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.nekotune.persistent_destruction.client.hook.MultiPlayerGameModeHooks;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

@Mixin(value = MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {

    @Inject(method = "startDestroyBlock", at = @At("RETURN"))
    private void persistent_destruction$hookStartDestroyBlock(final BlockPos pos,
            final Direction face, final CallbackInfoReturnable<Boolean> cir) {
        MultiPlayerGameModeHooks.onStartDestroyBlock(pos, face);
    }
}
