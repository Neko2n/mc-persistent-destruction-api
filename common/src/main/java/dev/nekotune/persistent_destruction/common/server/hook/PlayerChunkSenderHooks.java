package dev.nekotune.persistent_destruction.common.server.hook;

import dev.nekotune.persistent_destruction.common.server.extension.PDServerLevel_;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import dev.nekotune.persistent_destruction.common.server.service.IWriteableBlockDestructionService;
import dev.nekotune.persistent_destruction.mixin.minecraft.common.PlayerChunkSenderMixin;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.chunk.LevelChunk;

public final class PlayerChunkSenderHooks {

    /**
     * @see PlayerChunkSenderMixin#persistent_destruction$hookSendChunk
     */
    public static void onSendChunk(final ServerGamePacketListenerImpl packetListener,
            final ServerLevel level, final LevelChunk chunk) {
        final IBlockDestructionService blockDestruction = PDServerLevel_.get(level).blockDestruction();
        if (blockDestruction instanceof final IWriteableBlockDestructionService writeable)
            writeable.syncChunk(packetListener.player, chunk.getPos());
    }

    private PlayerChunkSenderHooks() {
    }
}
