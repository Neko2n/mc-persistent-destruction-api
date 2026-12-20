package dev.nekotune.persistent_destruction.mixin.multimine.common;

import java.util.HashMap;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import atomicstryker.multimine.common.MultiMineServer;
import atomicstryker.multimine.common.PartiallyMinedBlock;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

@Mixin(value = MultiMineServer.class, remap = false)
public interface MultiMineServerAccessor {

    @Accessor(value = "partiallyMinedBlocksListByDimension")
    public HashMap<ResourceKey<Level>, List<PartiallyMinedBlock>> persistent_destruction$getPartiallyMinedBlocksListByDimension();
}
