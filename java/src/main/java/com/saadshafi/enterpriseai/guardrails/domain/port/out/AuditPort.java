package com.saadshafi.enterpriseai.guardrails.domain.port.out;

import com.saadshafi.enterpriseai.guardrails.domain.model.GuardrailRequest;
import com.saadshafi.enterpriseai.guardrails.domain.model.GuardrailResult;

/** Outbound port for the audit trail (log, database or event store). */
@FunctionalInterface
public interface AuditPort {

    void record(GuardrailRequest request, GuardrailResult result);
}
