package dev.nekotune.persistent_destruction.common.server.service;

import net.minecraft.world.level.chunk.ChunkAccess;

public interface IChunkAware {

    public void onChunkLoad(final ChunkAccess chunk);
    
    public void onChunkUnload(final ChunkAccess chunk);
}
