package dev.nekotune.persistent_destruction;

import dev.nekotune.persistent_destruction.common.PDConfigSpec;
import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.neoforged.fml.config.ModConfig;

public class PersistentDestruction$Fabric implements ModInitializer {

    @Override
    public void onInitialize() {
        NeoForgeConfigRegistry.INSTANCE.register(PersistentDestruction.MOD_ID, ModConfig.Type.COMMON, PDConfigSpec.SPEC);
        PersistentDestruction.init();
    }
}
