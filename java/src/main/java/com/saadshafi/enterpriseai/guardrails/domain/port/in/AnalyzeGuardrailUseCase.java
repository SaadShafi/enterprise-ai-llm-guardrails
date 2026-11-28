package com.saadshafi.enterpriseai.guardrails.domain.port.in;

import com.saadshafi.enterpriseai.guardrails.domain.model.GuardrailRequest;
import com.saadshafi.enterpriseai.guardrails.domain.model.GuardrailResult;

/** Inbound port (driving side): what the outside world can ask this service to do. */
public interface AnalyzeGuardrailUseCase {

    GuardrailResult analyze(GuardrailRequest request);
}
