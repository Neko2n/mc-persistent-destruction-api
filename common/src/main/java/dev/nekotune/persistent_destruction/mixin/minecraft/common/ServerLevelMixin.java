package dev.nekotune.persistent_destruction.mixin.minecraft.common;

import java.util.function.BooleanSupplier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.nekotune.persistent_destruction.common.server.extension.PDServerLevel_;
import dev.nekotune.persistent_destruction.mixin.ClassExtensionMixin;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = ServerLevel.class)
public abstract class ServerLevelMixin implements ClassExtensionMixin<PDServerLevel_> {

    @Unique
    private final PDServerLevel_ persistent_destruction$levelExtension = new PDServerLevel_(
            (ServerLevel) (Object) this);

    @Override
    public PDServerLevel_ persistent_destruction$getExtension() {
        return this.persistent_destruction$levelExtension;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void persistent_destruction$hookTick(final BooleanSupplier hasTimeLeft, final CallbackInfo ci) {
        this.persistent_destruction$levelExtension.tick(hasTimeLeft);
    }

    @Inject(method = "onBlockStateChange", at = @At("HEAD"))
    private void persistent_destruction$hookOnBlockStateChange(final BlockPos pos, final BlockState oldState,
            final BlockState newState, final CallbackInfo ci) {
        this.persistent_destruction$levelExtension.onBlockStateChange(pos, oldState, newState);
    }
}
