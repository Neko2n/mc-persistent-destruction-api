package dev.nekotune.persistent_destruction.common.server.network;

import java.util.Collection;
import java.util.HashMap;
import java.util.WeakHashMap;

import dev.nekotune.persistent_destruction.common.core.BlockDestructionData;
import dev.nekotune.persistent_destruction.common.core.content.IDestructionAction;
import dev.nekotune.persistent_destruction.common.core.network.payload.DestructionActionPayload;
import dev.nekotune.persistent_destruction.common.core.network.util.TokenLimiter;
import dev.nekotune.persistent_destruction.common.server.extension.PDServerLevel_;
import dev.nekotune.persistent_destruction.common.server.network.PDServerNetworkHandler.PayloadHandler;
import dev.nekotune.persistent_destruction.common.server.service.IBlockDestructionService;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

public class DestructionActionPayloadHandler implements PayloadHandler<DestructionActionPayload> {

    private final WeakHashMap<ServerPlayer, HashMap<IDestructionAction, TokenLimiter>> rateLimiters = new WeakHashMap<>();

    @Override
    public void accept(final DestructionActionPayload payload, final ServerPlayer sender) {
        this.tryAction(payload.action(), payload.blockPos(), sender);

        // Acknowledge the client's block state prediction
        final int sequence = payload.predictionSequence();
        if (sequence >= 0)
            sender.connection.ackBlockChangesUpTo(sequence);
    }

    private void tryAction(final IDestructionAction action, final BlockPos blockPos,
            final ServerPlayer sender) {

        // Rate limit
        final int now = sender.server.getTickCount();
        final TokenLimiter rateLimiter = this.rateLimiters
                .computeIfAbsent(sender, $ -> new HashMap<>())
                .computeIfAbsent(action, $ -> new TokenLimiter(now));
        if (!rateLimiter.tryConsume(now, action.rateLimitTicks()))
            return;

        final Collection<BlockDestructionData> destruction = action.simulate(blockPos, sender);
        final PDServerLevel_ pdServerLevel = PDServerLevel_.get(sender.serverLevel());
        final IBlockDestructionService levelDestruction = pdServerLevel.blockDestruction();
        if (action.validate(blockPos, sender)) {
            levelDestruction.add(sender, destruction, action.blockBreakHandler());
        }
    }
}
