package dev.nekotune.persistent_destruction.mixin.minecraft.client;

import java.util.SortedSet;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.server.level.BlockDestructionProgress;

@Mixin(value = LevelRenderer.class)
public interface LevelRendererAccessor {

    @Accessor(value = "destructionProgress")
    public Long2ObjectMap<SortedSet<BlockDestructionProgress>> persistent_destruction$getDestructionProgress();
}
