package dev.nekotune.persistent_destruction;

import dev.nekotune.persistent_destruction.common.PDConfigSpec;
import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import dev.nekotune.persistent_destruction.common.api.PersistentDestructionAPI;
import dev.nekotune.persistent_destruction.common.server.service.implementation.MultiMineBlockDestructionService;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(PersistentDestruction.MOD_ID)
public class PersistentDestruction$NeoForge {

    public PersistentDestruction$NeoForge(final IEventBus eventBus, final ModContainer container) {
        if (PersistentDestruction.Dependencies.MULTI_MINE.isLoaded()) {
            PersistentDestructionAPI.useDestructionService(MultiMineBlockDestructionService::new);
        }
        container.registerConfig(ModConfig.Type.COMMON, PDConfigSpec.SPEC);
        PersistentDestruction.init();
    }
}
