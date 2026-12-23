package dev.nekotune.persistent_destruction.common.server.network;

import java.util.function.BiConsumer;

import dev.nekotune.persistent_destruction.common.core.network.payload.DestructionActionPayload;
import dev.nekotune.platform_api.api.Platform;
import dev.nekotune.platform_api.common.core.IPlatformNetwork;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class PDServerNetworkHandler {

    public static void registerPayloadHandlers() {
        final IPlatformNetwork network = Platform.get().network();
        network.handle$C2S(DestructionActionPayload.TYPE, new DestructionActionPayloadHandler());
    }

    private PDServerNetworkHandler() {
    }

    @FunctionalInterface
    public static interface PayloadHandler<T extends CustomPacketPayload> extends BiConsumer<T, ServerPlayer> {

        public void accept(final T payload, final ServerPlayer sender);
    }
}
