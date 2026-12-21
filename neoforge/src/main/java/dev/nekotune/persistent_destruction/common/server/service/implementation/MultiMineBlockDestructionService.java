package dev.nekotune.persistent_destruction.common.server.service.implementation;

import java.util.Collection;
import java.util.List;

import javax.annotation.Nullable;

import atomicstryker.multimine.common.MultiMineServer;
import atomicstryker.multimine.common.PartiallyMinedBlock;
import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.persistent_destruction.mixin.multimine.common.MultiMineServerAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * The implementation of {@link IBlockDestructionService} which uses the
 * persistent block damage system from the MultiMine mod.
 */
public final class MultiMineBlockDestructionService implements IBlockDestructionService {

    private final Level level;

    public MultiMineBlockDestructionService(final Level level) {
        this.level = level;
    }

    private List<PartiallyMinedBlock> partiallyMinedBlocks() {
        final @Nullable MultiMineServer server = MultiMineServer.instance();
        return server == null ? List.of()
                : ((MultiMineServerAccessor) server).persistent_destruction$getPartiallyMinedBlocksListByDimension()
                        .getOrDefault(this.level.dimension(), List.of());
    }

    @Override
    public BlockDestructionData get(final BlockPos blockPos) {
        return this.partiallyMinedBlocks().stream()
                .filter(block -> block.getPos().equals(blockPos))
                .findFirst()
                .map(MultiMineBlockDestructionService::adaptPartiallyMinedBlock)
                .orElseGet(() -> new BlockDestructionData(blockPos, 0f));
    }

    @Override
    public Collection<BlockDestructionData> getDamaged() {
        return this.partiallyMinedBlocks().stream()
                .map(MultiMineBlockDestructionService::adaptPartiallyMinedBlock)
                .toList();
    }

    @Override
    public Level level() {
        return this.level;
    }

    private static BlockDestructionData adaptPartiallyMinedBlock(final PartiallyMinedBlock partiallyMinedBlock) {
        return new BlockDestructionData(partiallyMinedBlock.getPos(), partiallyMinedBlock.getProgress());
    }
}
