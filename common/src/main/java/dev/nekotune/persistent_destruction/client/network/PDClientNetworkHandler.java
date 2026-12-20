package dev.nekotune.persistent_destruction.client.network;

import javax.annotation.Nullable;

import dev.nekotune.persistent_destruction.client.extension.PDLevelRenderer_;
import dev.nekotune.persistent_destruction.common.server.service.implementation.PDBlockDestructionService.BlockDestructionBroadcastPayload;
import dev.nekotune.platform_api.api.Platform;
import dev.nekotune.platform_api.common.core.IPlatformNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;

public final class PDClientNetworkHandler {

    public static void registerPayloadHandlers() {
        final IPlatformNetwork network = Platform.get().network();

        network.handle$S2C(BlockDestructionBroadcastPayload.TYPE,
                PDClientNetworkHandler::handleBlockDestructionBroadcastPayload);
    }

    private static void handleBlockDestructionBroadcastPayload(final BlockDestructionBroadcastPayload payload) {
        final PDLevelRenderer_ renderer = PDLevelRenderer_.get(Minecraft.getInstance().levelRenderer);
        if (!renderer.useCustomBlockDestructionRenderer())
            return;
        if (payload.stage() < 0) {
            renderer.clearBlockDestruction(payload.pos());
            return;
        }
        final @Nullable MultiPlayerGameMode gameMode = Minecraft.getInstance().gameMode;
        if (gameMode != null && gameMode.isDestroying())
            renderer.raisePredictiveDestroyingProgress(gameMode, payload.pos(), payload.stage());
        renderer.setBlockDestruction(payload.pos(), Math.min(payload.stage(), 9));
    }

    private PDClientNetworkHandler() {
    }
}
