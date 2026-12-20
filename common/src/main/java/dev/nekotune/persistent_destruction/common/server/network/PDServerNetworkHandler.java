package dev.nekotune.persistent_destruction.common.server.network;

import java.util.WeakHashMap;
import java.util.function.BiConsumer;

import dev.nekotune.platform_api.api.Platform;
import dev.nekotune.platform_api.common.core.IPlatformNetwork;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class PDServerNetworkHandler {

    public static void registerPayloadHandlers() {
        final IPlatformNetwork network = Platform.get().network();
    }

    private PDServerNetworkHandler() {
    }

    public static final class RateLimiter {

        private final WeakHashMap<ServerPlayer, Integer> lastCallTicks = new WeakHashMap<>();
        private final int maxRateTicks;

        public RateLimiter(final int maxRateTicks) {
            this.maxRateTicks = maxRateTicks;
        }

        public boolean pcall(final ServerPlayer liable, final Runnable runnable) {
            final int lastCallTick = lastCallTicks.getOrDefault(liable, 0);
            final int now = liable.server.getTickCount();
            if (now - lastCallTick < this.maxRateTicks)
                return false;
            lastCallTicks.put(liable, now);
            runnable.run();
            return true;
        }
    }

    @FunctionalInterface
    public static interface PayloadHandler<T extends CustomPacketPayload> extends BiConsumer<T, ServerPlayer> {

        public void accept(final T payload, final ServerPlayer sender);
    }
}
