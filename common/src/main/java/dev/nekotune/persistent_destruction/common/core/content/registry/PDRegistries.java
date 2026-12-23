package dev.nekotune.persistent_destruction.common.core.content.registry;

import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import dev.nekotune.persistent_destruction.common.core.definition.IDestructionAction;
import dev.nekotune.platform_api.api.Platform;
import net.minecraft.core.Registry;

public class PDRegistries {

    public static final Registry<IDestructionAction> DESTRUCTION_ACTIONS = Platform.get()
            .createRegistry(PersistentDestruction.MOD_ID, IDestructionAction.REGISTRY_KEY);

    private PDRegistries() {
    }
}
