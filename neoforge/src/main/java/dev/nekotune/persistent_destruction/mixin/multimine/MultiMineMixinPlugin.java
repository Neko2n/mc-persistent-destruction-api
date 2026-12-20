package dev.nekotune.persistent_destruction.mixin.multimine;

import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import dev.nekotune.persistent_destruction.mixin.plugin.AbstractConditionalMixinPlugin;
import net.neoforged.fml.loading.LoadingModList;

public final class MultiMineMixinPlugin extends AbstractConditionalMixinPlugin {

    @Override
    public boolean condition() {
        return LoadingModList.get().getModFileById(PersistentDestruction.Dependencies.MULTI_MINE.modId()) != null;
    }
}
