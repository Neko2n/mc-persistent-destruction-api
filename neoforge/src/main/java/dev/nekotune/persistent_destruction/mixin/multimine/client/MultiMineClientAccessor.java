package dev.nekotune.persistent_destruction.mixin.multimine.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import atomicstryker.multimine.client.MultiMineClient;
import atomicstryker.multimine.common.PartiallyMinedBlock;

@Mixin(value = MultiMineClient.class, remap = false)
public interface MultiMineClientAccessor {

    @Accessor(value = "partiallyMinedBlocksArray")
    public PartiallyMinedBlock[] persistent_destruction$getPartiallyMinedBlocksArray();
}
