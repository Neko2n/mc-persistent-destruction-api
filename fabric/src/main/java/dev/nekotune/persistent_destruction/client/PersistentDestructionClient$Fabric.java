package dev.nekotune.persistent_destruction.client;

import net.fabricmc.api.ClientModInitializer;

public class PersistentDestructionClient$Fabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        PersistentDestructionClient.init();
    }
}
