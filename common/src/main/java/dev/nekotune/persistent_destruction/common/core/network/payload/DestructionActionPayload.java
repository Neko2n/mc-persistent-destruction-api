package dev.nekotune.persistent_destruction.common.core.network.payload;

import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import dev.nekotune.persistent_destruction.common.core.definition.IDestructionAction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record DestructionActionPayload(IDestructionAction action,
        BlockPos blockPos,
        int predictionSequence) implements CustomPacketPayload {

    public static final Type<DestructionActionPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PersistentDestruction.MOD_ID,
                    "destruction_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DestructionActionPayload> STREAM_CODEC = StreamCodec
            .composite(
                    IDestructionAction.STREAM_CODEC, DestructionActionPayload::action,
                    BlockPos.STREAM_CODEC, DestructionActionPayload::blockPos,
                    ByteBufCodecs.INT, DestructionActionPayload::predictionSequence,
                    DestructionActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
