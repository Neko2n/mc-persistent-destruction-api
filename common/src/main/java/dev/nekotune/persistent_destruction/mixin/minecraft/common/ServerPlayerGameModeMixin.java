package dev.nekotune.persistent_destruction.mixin.minecraft.common;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.nekotune.persistent_destruction.common.server.extension.PDServerLevel_;
import dev.nekotune.persistent_destruction.common.server.hook.ServerPlayerGameModeHooks;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.persistent_destruction.common.server.service.IWriteableBlockDestructionService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(value = ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {

    @Shadow
    protected ServerLevel level;

    @Shadow
    @Final
    protected ServerPlayer player;

    @Inject(method = "incrementDestroyProgress", at = @At("RETURN"), cancellable = true)
    private void persistent_destruction$hookIncrementDestroyProgress(final BlockState state, final BlockPos pos,
            final int startTick, final CallbackInfoReturnable<Float> cir) {
        ServerPlayerGameModeHooks.onIncrementDestroyProgress(state, pos, startTick, this.level, this.player);
        final IBlockDestructionService blockDestruction = PDServerLevel_.get(this.level).blockDestruction();
        cir.setReturnValue(Math.max(cir.getReturnValueF(), blockDestruction.get(pos).damage()));
    }

    @Inject(method = "handleBlockBreakAction", at = @At("RETURN"))
    private void persistent_destruction$syncOnAbort(final BlockPos pos,
            final ServerboundPlayerActionPacket.Action action, final Direction face,
            final int maxBuildHeight, final int sequence, final CallbackInfo ci) {
        final IBlockDestructionService blockDestruction = PDServerLevel_.get(this.level).blockDestruction();
        if (action == ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK
                && blockDestruction instanceof final IWriteableBlockDestructionService writeable)
            writeable.sync(this.player, pos);
    }

    @ModifyConstant(method = "handleBlockBreakAction", constant = @Constant(floatValue = 0.7F))
    private float persistent_destruction$acceptStoredDamage(final float required, final BlockPos pos) {
        final IBlockDestructionService blockDestruction = PDServerLevel_.get(this.level).blockDestruction();
        return blockDestruction.get(pos).damage() >= required ? 0f : required;
    }
}
