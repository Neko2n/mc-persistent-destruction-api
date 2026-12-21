package dev.nekotune.persistent_destruction.common.core;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record BlockDestructionData(BlockPos pos, float damage) {

    public static final StreamCodec<ByteBuf, BlockDestructionData> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BlockDestructionData::pos,
            ByteBufCodecs.FLOAT, BlockDestructionData::damage,
            BlockDestructionData::new);

    public BlockDestructionData {
        pos = pos.immutable();
        damage = Math.clamp(damage, 0f, 1f);
    }

    public boolean isBroken() {
        return this.damage() == 1f;
    }

    public boolean isDamaged() {
        return this.damage() > 0f;
    }

    public int stage() {
        if (!this.isDamaged())
            return -1;
        if (this.isBroken())
            return 10;
        return (int) (this.damage() * 10f);
    }
}