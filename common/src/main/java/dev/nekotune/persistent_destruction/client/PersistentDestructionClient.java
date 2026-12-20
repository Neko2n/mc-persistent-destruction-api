package dev.nekotune.persistent_destruction.client;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

import dev.nekotune.persistent_destruction.client.network.PDClientNetworkHandler;

public final class PersistentDestructionClient {

    private static final CompletableFuture<Void> MOD_LOADED = new CompletableFuture<>();

    public static CompletionStage<Void> onModLoaded() {
        return MOD_LOADED.minimalCompletionStage();
    }

    public static void init() {
        PDClientNetworkHandler.registerPayloadHandlers();

        MOD_LOADED.complete(null);
    }

    private PersistentDestructionClient() {
    }
}
