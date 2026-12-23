package dev.nekotune.persistent_destruction.common.server;

import dev.nekotune.persistent_destruction.common.server.extension.PDServerLevel_;
import dev.nekotune.persistent_destruction.common.server.network.PDServerNetworkHandler;
import dev.nekotune.platform_api.api.Platform;
import net.minecraft.server.level.ServerLevel;

public final class PersistentDestructionServer {

    public static void init() {
        PDServerNetworkHandler.registerPayloadHandlers();

        Platform.get().events().onChunkUnloadEvent().subscribe(payload -> {
            if (payload.level() instanceof final ServerLevel serverLevel) {
                final PDServerLevel_ pdServerLevel = PDServerLevel_.get(serverLevel);
                pdServerLevel.onChunkUnload(payload.chunk());
            }
        });
    }

    private PersistentDestructionServer() {
    }
}
