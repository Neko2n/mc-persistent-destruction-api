package dev.nekotune.persistent_destruction.common.core.network;

import dev.nekotune.persistent_destruction.common.core.network.payload.BlockDestructionBroadcastPayload;
import dev.nekotune.persistent_destruction.common.core.network.payload.DestructionActionPayload;
import dev.nekotune.platform_api.api.Platform;
import dev.nekotune.platform_api.common.core.IPlatformNetwork;

public final class PDNetworkRegistry {

    public static void registerPayloads() {
        final IPlatformNetwork network = Platform.get().network();

        network.register$S2C(BlockDestructionBroadcastPayload.TYPE, BlockDestructionBroadcastPayload.STREAM_CODEC);
        
        network.register$C2S(DestructionActionPayload.TYPE, DestructionActionPayload.STREAM_CODEC);
    }

    private PDNetworkRegistry() {
    }
}
