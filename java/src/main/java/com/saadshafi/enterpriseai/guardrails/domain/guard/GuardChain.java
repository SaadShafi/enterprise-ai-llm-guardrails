package com.saadshafi.enterpriseai.guardrails.domain.guard;

import java.util.List;

/** Chain of Responsibility over guard filters. */
public final class GuardChain {

    private final List<GuardFilter> filters;

    public GuardChain(List<GuardFilter> filters) {
        this.filters = List.copyOf(filters);
    }

    public GuardContext run(GuardContext context) {
        for (GuardFilter filter : filters) {
            if (context.blocked()) {
                break;
            }
            filter.apply(context);
        }
        return context;
    }
}
