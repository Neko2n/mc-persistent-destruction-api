package dev.nekotune.persistent_destruction.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

public final class ModMenuApiImpl implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return (final Screen modMenu) -> new ConfigurationScreen(PersistentDestruction.MOD_ID, modMenu);
    }
}
