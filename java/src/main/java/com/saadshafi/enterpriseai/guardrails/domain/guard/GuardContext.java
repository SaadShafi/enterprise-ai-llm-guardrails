package com.saadshafi.enterpriseai.guardrails.domain.guard;

import java.util.ArrayList;
import java.util.List;

/** Mutable state passed along the guard chain for one request. */
public final class GuardContext {

    public enum Decision { ALLOW, REDACT, BLOCK }

    private final String clientId;
    private String text;
    private Decision decision = Decision.ALLOW;
    private final List<String> reasons = new ArrayList<>();
    private final List<String> piiFound = new ArrayList<>();

    public GuardContext(String clientId, String text) {
        if (clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException("clientId is required");
        }
        this.clientId = clientId;
        this.text = text == null ? "" : text;
    }

    public void block(String reason) {
        decision = Decision.BLOCK;
        reasons.add(reason);
    }

    public void redacted(String newText, List<String> kinds) {
        text = newText;
        piiFound.addAll(kinds);
        if (decision == Decision.ALLOW && !kinds.isEmpty()) {
            decision = Decision.REDACT;
        }
    }

    public void note(String reason) {
        reasons.add(reason);
    }

    public boolean blocked() {
        return decision == Decision.BLOCK;
    }

    public String clientId() {
        return clientId;
    }

    public String text() {
        return text;
    }

    public Decision decision() {
        return decision;
    }

    public List<String> reasons() {
        return List.copyOf(reasons);
    }

    public List<String> piiFound() {
        return List.copyOf(piiFound);
    }
}
