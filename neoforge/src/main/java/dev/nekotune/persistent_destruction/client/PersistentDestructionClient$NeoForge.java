package dev.nekotune.persistent_destruction.client;

import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = PersistentDestruction.MOD_ID, dist = Dist.CLIENT)
public class PersistentDestructionClient$NeoForge {

    public PersistentDestructionClient$NeoForge(final IEventBus eventBus, final ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        PersistentDestructionClient.init();
    }
}
