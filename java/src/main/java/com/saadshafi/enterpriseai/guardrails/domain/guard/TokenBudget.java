package com.saadshafi.enterpriseai.guardrails.domain.guard;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Per-client daily token budget (unbounded consumption is an OWASP LLM risk). */
public final class TokenBudget implements GuardFilter {

    private record Usage(LocalDate day, long tokens) {
    }

    private final long dailyLimit;
    private final Clock clock;
    private final Map<String, Usage> usage = new ConcurrentHashMap<>();

    public TokenBudget(long dailyLimit, Clock clock) {
        if (dailyLimit <= 0) {
            throw new IllegalArgumentException("dailyLimit must be positive");
        }
        this.dailyLimit = dailyLimit;
        this.clock = clock;
    }

    /** Rough, model-independent estimate: about four characters per token. */
    public static long estimateTokens(String text) {
        return Math.max(1, (text.length() + 3) / 4);
    }

    @Override
    public void apply(GuardContext context) {
        long needed = estimateTokens(context.text());
        LocalDate today = LocalDate.now(clock);
        boolean[] allowed = new boolean[1];
        usage.compute(context.clientId(), (k, u) -> {
            Usage current = u == null || !u.day().equals(today) ? new Usage(today, 0) : u;
            allowed[0] = current.tokens() + needed <= dailyLimit;
            return allowed[0] ? new Usage(today, current.tokens() + needed) : current;
        });
        if (!allowed[0]) {
            context.block("token_budget_exceeded");
        }
    }

    public long used(String clientId) {
        Usage u = usage.get(clientId);
        return u == null || !u.day().equals(LocalDate.now(clock)) ? 0 : u.tokens();
    }
}
