package com.saadshafi.enterpriseai.guardrails.domain.guard;

import java.time.Clock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Token-bucket rate limiter per client (thread-safe via atomic compute). */
public final class RateLimiter implements GuardFilter {

    private record Bucket(double tokens, long updatedMillis) {
    }

    private final double capacity;
    private final double refillPerSecond;
    private final Clock clock;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public RateLimiter(double capacity, double refillPerSecond, Clock clock) {
        if (capacity < 1 || refillPerSecond <= 0) {
            throw new IllegalArgumentException("invalid rate limit");
        }
        this.capacity = capacity;
        this.refillPerSecond = refillPerSecond;
        this.clock = clock;
    }

    public boolean tryAcquire(String clientId) {
        long now = clock.millis();
        boolean[] allowed = new boolean[1];
        buckets.compute(clientId, (k, b) -> {
            double tokens = b == null ? capacity
                    : Math.min(capacity, b.tokens() + (now - b.updatedMillis()) / 1000.0 * refillPerSecond);
            allowed[0] = tokens >= 1;
            return new Bucket(allowed[0] ? tokens - 1 : tokens, now);
        });
        return allowed[0];
    }

    @Override
    public void apply(GuardContext context) {
        if (!tryAcquire(context.clientId())) {
            context.block("rate_limited");
        }
    }
}
