package dev.nekotune.persistent_destruction.client.network;

import dev.nekotune.persistent_destruction.common.core.network.payload.BlockDestructionBroadcastPayload;
import dev.nekotune.platform_api.api.Platform;
import dev.nekotune.platform_api.common.core.IPlatformNetwork;

public final class PDClientNetworkHandler {

    public static void registerPayloadHandlers() {
        final IPlatformNetwork network = Platform.get().network();

        network.handle$S2C(BlockDestructionBroadcastPayload.TYPE, new BlockDestructionBroadcastPayloadHandler());
    }

    private PDClientNetworkHandler() {
    }
}
