package dev.nekotune.persistent_destruction.common;

import java.util.Set;

import dev.nekotune.platform_api.api.ModDependency;
import dev.nekotune.platform_api.common.core.Enums.Loader;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(PersistentDestruction.MOD_ID)
public class PersistentDestruction$NeoForge {

    public PersistentDestruction$NeoForge(final IEventBus eventBus, final ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, PDConfigSpec.SPEC);
        PersistentDestruction.init();
        
        if (Dependencies.MULTI_MINE.isLoaded()) {
            PersistentDestruction.LOG.warn("MultiMine detected running alongside {}. MultiMine is replaced by {}'s systems. Do not report issues to MultiMine.",
                    PersistentDestruction.MOD_NAME,
                    PersistentDestruction.MOD_NAME);
            PersistentDestructionConfig.enableDefaultPersistentDestruction();
        }
    }

    public static final class Dependencies {

        public static final ModDependency MULTI_MINE = new ModDependency(
                "multimine", Set.of(Loader.NEOFORGE));

        private Dependencies() {
        }
    }
}
