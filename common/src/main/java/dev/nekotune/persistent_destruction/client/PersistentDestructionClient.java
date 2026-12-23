package dev.nekotune.persistent_destruction.client;

import java.util.Collection;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import dev.nekotune.persistent_destruction.client.extension.PDLevelRenderer_;
import dev.nekotune.persistent_destruction.client.network.PDClientNetworkHandler;
import dev.nekotune.persistent_destruction.common.PersistentDestruction;
import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import dev.nekotune.persistent_destruction.common.core.definition.IDestructionAction;
import dev.nekotune.persistent_destruction.common.core.network.payload.DestructionActionPayload;
import dev.nekotune.persistent_destruction.common.core.network.util.TokenLimiter;
import dev.nekotune.persistent_destruction.mixin.minecraft.client.ClientLevelAccessor;
import dev.nekotune.persistent_destruction.mixin.minecraft.client.ClientLevelMixin;
import dev.nekotune.persistent_destruction.mixin.minecraft.client.MinecraftMixin;
import dev.nekotune.persistent_destruction.mixin.minecraft.client.MultiPlayerGameModeAccessor;
import dev.nekotune.platform_api.api.Platform;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

public final class PersistentDestructionClient {

    private static final CompletableFuture<Void> MOD_LOADED = new CompletableFuture<>();

    private static final Long2ObjectMap<Long2ObjectMap<BlockDestructionData>> BLOCK_DESTRUCTION = new Long2ObjectOpenHashMap<>();
    private static final HashMap<IDestructionAction, TokenLimiter> RATE_LIMITERS = new HashMap<>();
    private static final Long2IntMap PENDING_PREDICTIONS = new Long2IntOpenHashMap();
    private static final Long2ObjectMap<BlockDestructionData> DEFERRED_SERVER_STATE = new Long2ObjectOpenHashMap<>();

    public static CompletionStage<Void> onModLoaded() {
        return MOD_LOADED.minimalCompletionStage();
    }

    /**
     * Get the local destruction data for the given block.
     * 
     * @param pos The block to get the destruction of
     * @return The local destruction data for the given block
     * @apiNote Shorthand for
     *          {@link PersistentDestructionClient#getBlockDestruction}
     */
    public static BlockDestructionData getBlockDestruction(final BlockPos pos) {
        return BLOCK_DESTRUCTION.getOrDefault(ChunkPos.asLong(pos), Long2ObjectMaps.emptyMap())
                .getOrDefault(pos.asLong(), new BlockDestructionData(pos, 0f));
    }

    /**
     * Executes a destruction action on the given block position.
     * 
     * @param action The destruction action to execute
     * @param pos    The position of the block to use the action on
     */
    public static void localPlayerUseDestructionAction(final IDestructionAction action,
            final BlockPos pos) {
        final Minecraft mc = Minecraft.getInstance();
        final @Nullable ClientLevel level = mc.level;
        final @Nullable LocalPlayer player = mc.player;
        if (level == null || player == null || !action.validate(pos, player))
            return;

        // Rate limit
        final long now = level.getGameTime();
        final TokenLimiter rateLimiter = RATE_LIMITERS.computeIfAbsent(action, $ -> new TokenLimiter(now));
        if (!rateLimiter.tryConsume(now, action.rateLimitTicks())) {
            PersistentDestruction.LOG.warn("Attempted action of type {} was rate-limited; this should never happen",
                    action.getClass().getName());
            return;
        }

        final Collection<BlockDestructionData> destruction = action.simulate(pos, player);
        final int predictionSequence = predict(level, predictionHandler -> {
            destruction.forEach(d -> {
                final float totalDamage = getBlockDestruction(d.pos()).damage() + d.damage();
                final var added = new BlockDestructionData(d.pos(), totalDamage);
                setBlockDestruction(added, predictionHandler);
            });
        });
        final var payload = new DestructionActionPayload(action, pos, predictionSequence);
        Platform.get().network().sendToServer(payload);
    }

    private static int predict(final ClientLevel level,
            final Consumer<BlockStatePredictionHandler> predicted) {
        final BlockStatePredictionHandler levelPredictionHandler = ((ClientLevelAccessor) level)
                .persistent_destruction$getBlockStatePredictionHandler();
        if (levelPredictionHandler.isPredicting()) {
            predicted.accept(levelPredictionHandler);
            return levelPredictionHandler.currentSequence();
        }
        try (BlockStatePredictionHandler blockPredictionHandler = levelPredictionHandler.startPredicting()) {
            predicted.accept(blockPredictionHandler);
            return blockPredictionHandler.currentSequence();
        }
    }

    /**
     * Syncs local destruction data with the given destruction data.
     * 
     * @param destruction The destruction data to sync
     * @apiNote This should only be called in server-to-client payload handlers. For
     *          adding destruction predictively, see
     *          {@link PersistentDestructionClient#addBlockDestructionPredictive}.
     */
    public static void syncBlockDestruction(final BlockDestructionData destruction) {
        final long blockIndex = destruction.pos().asLong();
        if (PENDING_PREDICTIONS.containsKey(blockIndex)) {
            DEFERRED_SERVER_STATE.put(blockIndex, destruction);
            return;
        }
        setBlockDestruction(destruction, null);
    }

    private static void setBlockDestruction(final BlockDestructionData destruction,
            final @Nullable BlockStatePredictionHandler predictionHandler) {
        final BlockPos pos = destruction.pos();
        final Minecraft mc = Minecraft.getInstance();

        // If the block isn't currently loaded by the client, skip it
        final @Nullable ClientLevel level = mc.level;
        if (level == null || !level.isLoaded(pos))
            return;

        final long chunkIndex = ChunkPos.asLong(pos);
        final long blockIndex = pos.asLong();
        final boolean predictive;
        if (predictionHandler != null) {
            PENDING_PREDICTIONS.put(blockIndex, predictionHandler.currentSequence());
            predictive = true;
        } else {
            predictive = false;
        }

        // Prioritize destruction from active mining
        float damage = destruction.damage();
        final @Nullable MultiPlayerGameMode gameMode = mc.gameMode;
        if (gameMode != null
                && gameMode.isDestroying()
                && (predictive || !destruction.isBroken())) {
            final var accessor = (MultiPlayerGameModeAccessor) gameMode;
            if (accessor.persistent_destruction$getDestroyBlockPos().equals(pos)) {
                damage = Math.max(accessor.persistent_destruction$getDestroyProgress(), damage);
                accessor.persistent_destruction$setDestroyProgress(damage);
            }
        }
        final BlockDestructionData updated = new BlockDestructionData(pos, damage);

        // If the block should not have cracks, remove the local destruction data
        final PDLevelRenderer_ renderer = PDLevelRenderer_.get(mc.levelRenderer);
        if (updated.isBroken() || !updated.isDamaged()) {
            final @Nullable Long2ObjectMap<BlockDestructionData> chunkDestruction = BLOCK_DESTRUCTION.get(chunkIndex);
            if (chunkDestruction != null) {
                chunkDestruction.remove(blockIndex);
                if (chunkDestruction.isEmpty())
                    BLOCK_DESTRUCTION.remove(chunkIndex);
            }
            renderer.clearRenderedBlockDestruction(pos);
        } else {

            // Otherwise, if the block should have cracks, store the destruction data
            BLOCK_DESTRUCTION.computeIfAbsent(chunkIndex, $ -> new Long2ObjectOpenHashMap<>())
                    .put(blockIndex, updated);
            if (level.getBlockState(pos).isAir()) {
                renderer.clearRenderedBlockDestruction(pos);
            } else {
                renderer.setRenderedBlockDestructionStage(pos, updated.stage());
            }
        }

        // Predict block breaking
        if (updated.isBroken() && predictive)
            predictBlockBreak(pos);
    }

    private static void predictBlockBreak(final BlockPos pos) {
        final Minecraft mc = Minecraft.getInstance();
        final @Nullable MultiPlayerGameMode gameMode = mc.gameMode;
        final @Nullable ClientLevel level = mc.level;
        if (gameMode == null || level == null || !level.isLoaded(pos))
            return;
        final var gameModeAccessor = (MultiPlayerGameModeAccessor) gameMode;
        if (gameMode.isDestroying()
                && gameModeAccessor.persistent_destruction$getDestroyBlockPos().equals(pos))
            return;
        if (level.getBlockState(pos).isAir())
            return;
        gameMode.destroyBlock(pos);
    }

    /**
     * @see ClientLevelMixin#persistent_destruction$hookHandleBlockChangedAck
     */
    public static void onHandleBlockChangedAck(final int sequence) {
        final ObjectIterator<Long2IntMap.Entry> iterator = PENDING_PREDICTIONS
                .long2IntEntrySet()
                .iterator();
        while (iterator.hasNext()) {
            final Long2IntMap.Entry entry = iterator.next();
            final int pendingSequence = entry.getIntValue();
            if (pendingSequence > sequence)
                continue;
            final long blockIndex = entry.getLongKey();
            iterator.remove();
            final @Nullable BlockDestructionData deferred = DEFERRED_SERVER_STATE.remove(blockIndex);
            if (deferred != null) {
                setBlockDestruction(deferred, null);
            }
        }
    }

    /**
     * @see MinecraftMixin#persistent_destruction$hookSetLevel
     */
    public static void onSetLevel(final ClientLevel level,
            final ReceivingLevelScreen.Reason reason) {
        BLOCK_DESTRUCTION.clear();
        RATE_LIMITERS.clear();
        PENDING_PREDICTIONS.clear();
        DEFERRED_SERVER_STATE.clear();
    }

    public static void init() {
        PDClientNetworkHandler.registerPayloadHandlers();

        // Clear destruction data in chunks when they unload
        Platform.get().events().onChunkUnloadEvent().subscribe(payload -> {
            if (payload.level().isClientSide())
                BLOCK_DESTRUCTION.remove(payload.chunk().getPos().toLong());
        });

        MOD_LOADED.complete(null);
    }

    private PersistentDestructionClient() {
    }
}
