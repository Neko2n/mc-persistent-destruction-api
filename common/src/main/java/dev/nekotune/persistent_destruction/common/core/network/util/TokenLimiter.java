package dev.nekotune.persistent_destruction.common.core.network.util;

public final class TokenLimiter {

    private static final double BURST = 3D;

    private double tokens = BURST;
    private long lastTick;

    public TokenLimiter(final long now) {
        this.lastTick = now;
    }

    public boolean tryConsume(final long now, final int rateLimitTicks) {
        final double refillPerTick = 1D / Math.max(1, rateLimitTicks);
        this.tokens = Math.min(BURST, this.tokens + (now - this.lastTick) * refillPerTick);
        this.lastTick = now;
        if (this.tokens < 1D)
            return false;
        this.tokens -= 1D;
        return true;
    }
}