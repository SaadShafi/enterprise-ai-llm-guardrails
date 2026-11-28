package com.saadshafi.enterpriseai.guardrails.domain.model;

import java.util.List;

/** Outcome returned to callers and written to the audit trail. */
public record GuardrailResult(
        String subjectId,
        double score,
        RiskLevel riskLevel,
        List<String> reasons,
        String modelVersion) {

    public GuardrailResult {
        reasons = reasons == null ? List.of() : List.copyOf(reasons);
    }
}
