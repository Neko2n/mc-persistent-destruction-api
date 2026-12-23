package dev.nekotune.persistent_destruction.common.core.network.payload;

import java.util.Collection;
import java.util.HashSet;

import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record BlockDestructionBroadcastPayload(
        Collection<BlockDestructionData> destruction) implements CustomPacketPayload {

    public static final Type<BlockDestructionBroadcastPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PersistentDestruction.MOD_ID,
                    "block_destruction_broadcast"));

    public static final StreamCodec<ByteBuf, BlockDestructionBroadcastPayload> STREAM_CODEC = StreamCodec
            .composite(
                    ByteBufCodecs.collection(HashSet::new,
                            BlockDestructionData.STREAM_CODEC),
                    BlockDestructionBroadcastPayload::destruction,
                    BlockDestructionBroadcastPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}