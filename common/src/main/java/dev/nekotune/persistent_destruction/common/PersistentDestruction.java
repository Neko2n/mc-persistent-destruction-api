package dev.nekotune.persistent_destruction.common;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import dev.nekotune.persistent_destruction.common.core.network.PDNetworkRegistry;
import dev.nekotune.persistent_destruction.common.server.PersistentDestructionServer;

public final class PersistentDestruction {
    public static final String MOD_ID = "persistent_destruction";
    public static final String MOD_NAME = "Persistent Destruction API";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);

    private static final CompletableFuture<Void> MOD_LOADED = new CompletableFuture<>();

    public static CompletionStage<Void> onModLoaded() {
        return MOD_LOADED.minimalCompletionStage();
    }

    public static void init() {
        PDNetworkRegistry.registerPayloads();
        PersistentDestructionServer.init();

        MOD_LOADED.complete(null);
    }

    private PersistentDestruction() {
    }
}
