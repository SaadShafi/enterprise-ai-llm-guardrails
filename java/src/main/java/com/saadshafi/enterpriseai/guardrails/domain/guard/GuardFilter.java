package com.saadshafi.enterpriseai.guardrails.domain.guard;

/** One link of the guardrail chain. Filters run in order and stop once a request is blocked. */
@FunctionalInterface
public interface GuardFilter {

    void apply(GuardContext context);
}
