package dev.nekotune.persistent_destruction.common.core.content;

import java.util.Collection;

import javax.annotation.Nullable;

import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import dev.nekotune.persistent_destruction.common.core.IBlockBreakHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public interface IDestructionAction {

    public static final ResourceKey<Registry<IDestructionAction>> REGISTRY_KEY = ResourceKey.createRegistryKey(
            ResourceLocation.fromNamespaceAndPath(PersistentDestruction.MOD_ID, "destruction_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, IDestructionAction> STREAM_CODEC = ByteBufCodecs
            .registry(REGISTRY_KEY);

    /**
     * Simulates the destruction action on the given block.
     * 
     * @param blockPos The block position being targeted
     * @param actor    The entity to treat as the executor of the action, or null if
     *                 no entity is responsible.
     * @return The destruction to apply to the level, represented by a collection of
     *         destruction data objects.
     */
    public Collection<BlockDestructionData> simulate(final BlockPos blockPos,
            final @Nullable Entity actor);

    /**
     * Checks whether or not the destruction action may be executed by the given
     * actor on the given block position.
     * 
     * @param blockPos The block position being targeted
     * @param actor    The entity to treat as the executor of the action, or null if
     *                 no entity is responsible.
     * @return Whether the given actor can execute this action at the given block
     *         position.
     */
    public boolean validate(final BlockPos blockPos,
            final @Nullable Entity actor);

    /**
     * @return The number of ticks a player must wait between actions.
     */
    public int rateLimitTicks();

    /**
     * @return How to handle when blocks break as a result of this action.
     */
    public default IBlockBreakHandler blockBreakHandler() {
        return IBlockBreakHandler.DEFAULT;
    }
}