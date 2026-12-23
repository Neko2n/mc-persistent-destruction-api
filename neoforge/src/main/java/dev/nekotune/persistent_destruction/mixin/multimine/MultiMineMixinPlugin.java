package dev.nekotune.persistent_destruction.mixin.multimine;

import dev.nekotune.persistent_destruction.common.PersistentDestruction$NeoForge;
import dev.nekotune.persistent_destruction.mixin.plugin.AbstractConditionalMixinPlugin;
import net.neoforged.fml.loading.LoadingModList;

public final class MultiMineMixinPlugin extends AbstractConditionalMixinPlugin {

    @Override
    public boolean condition() {
        return LoadingModList.get().getModFileById(PersistentDestruction$NeoForge.Dependencies.MULTI_MINE.modId()) != null;
    }
}
