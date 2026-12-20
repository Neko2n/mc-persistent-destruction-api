package dev.nekotune.persistent_destruction.common.server;

import dev.nekotune.persistent_destruction.common.server.network.PDServerNetworkHandler;

public interface PersistentDestructionServer {

    public static void init() {
        PDServerNetworkHandler.registerPayloadHandlers();
    }
}
