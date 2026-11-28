package com.saadshafi.enterpriseai.guardrails.domain.guard;

import java.util.Locale;

/** Checks model output: no system-prompt leakage and no unredacted PII reaching the user. */
public final class OutputGuard implements GuardFilter {

    private final String systemPrompt;
    private final PiiRedactor redactor = new PiiRedactor();

    public OutputGuard(String systemPrompt) {
        this.systemPrompt = systemPrompt == null ? "" : systemPrompt.toLowerCase(Locale.ROOT);
    }

    @Override
    public void apply(GuardContext context) {
        String lower = context.text().toLowerCase(Locale.ROOT);
        if (systemPrompt.length() >= 20 && lower.contains(systemPrompt.substring(0, 20))) {
            context.block("system_prompt_leak");
            return;
        }
        PiiRedactor.Result r = redactor.redact(context.text());
        context.redacted(r.text(), r.kinds());
    }
}
