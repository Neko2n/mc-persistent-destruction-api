package dev.nekotune.persistent_destruction.common.core;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

@FunctionalInterface
public interface IBlockBreakHandler {

    public void breakBlock(final ServerLevel level, final BlockPos pos,
            final BlockState state, final @Nullable Entity breaker);

    public static final IBlockBreakHandler DEFAULT = (final ServerLevel level,
            final BlockPos pos, final BlockState state, final @Nullable Entity breaker) -> {
        if (breaker instanceof final ServerPlayer player)
            player.gameMode.destroyBlock(pos);
        else
            level.destroyBlock(pos, true, breaker);
    };

    public static final IBlockBreakHandler NO_LOOT = (final ServerLevel level,
            final BlockPos pos, final BlockState state, final @Nullable Entity breaker) -> {
        state.spawnAfterBreak(level, pos, ItemStack.EMPTY, true);
        level.levelEvent(breaker instanceof final Player player ? player : null,
                LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
        level.setBlock(pos, state.getFluidState().createLegacyBlock(), Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(breaker, state));
    };

    public static IBlockBreakHandler loot(final LootParamsBuilderTransformer transformer) {
        return (final ServerLevel level, final BlockPos pos, final BlockState state,
                final @Nullable Entity breaker) -> {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            final ItemStack tool = breaker instanceof final LivingEntity livingEntity
                    ? livingEntity.getMainHandItem()
                    : ItemStack.EMPTY;
            final LootParams.Builder loot = transformer.apply(new LootParams.Builder(level)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                    .withParameter(LootContextParams.TOOL, tool)
                    .withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity)
                    .withOptionalParameter(LootContextParams.THIS_ENTITY, breaker),
                    level, pos, state, breaker);
            for (final ItemStack stack : state.getDrops(loot))
                Block.popResource(level, pos, stack);
            NO_LOOT.breakBlock(level, pos, state, breaker);
        };
    }

    public static IBlockBreakHandler explosion(final float radius) {
        return loot((loot, level, pos, state, breaker) -> loot
                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                .withOptionalParameter(LootContextParams.EXPLOSION_RADIUS, radius));
    }

    public static IBlockBreakHandler tool(final Item tool) {
        return loot((loot, level, pos, state, breaker) -> loot
                .withParameter(LootContextParams.TOOL, tool.getDefaultInstance()));
    }

    @FunctionalInterface
    public static interface LootParamsBuilderTransformer {

        public LootParams.Builder apply(final LootParams.Builder loot, final ServerLevel level,
                final BlockPos pos, final BlockState state, final @Nullable Entity breaker);
    }
}
