package com.saadshafi.enterpriseai.guardrails.application;

import com.saadshafi.enterpriseai.guardrails.domain.model.Prediction;
import com.saadshafi.enterpriseai.guardrails.domain.model.GuardrailRequest;
import com.saadshafi.enterpriseai.guardrails.domain.model.GuardrailResult;
import com.saadshafi.enterpriseai.guardrails.domain.policy.RiskPolicy;
import com.saadshafi.enterpriseai.guardrails.domain.port.in.AnalyzeGuardrailUseCase;
import com.saadshafi.enterpriseai.guardrails.domain.port.out.AuditPort;
import com.saadshafi.enterpriseai.guardrails.domain.port.out.ModelInferencePort;
import java.util.Objects;

/**
 * Application service (use case). Framework-free: it only knows ports, which keeps it
 * testable without Spring and lets adapters be swapped (Adapter + Strategy patterns).
 */
public final class GuardrailService implements AnalyzeGuardrailUseCase {

    private final ModelInferencePort inference;
    private final AuditPort audit;
    private final RiskPolicy policy;

    public GuardrailService(ModelInferencePort inference, AuditPort audit, RiskPolicy policy) {
        this.inference = Objects.requireNonNull(inference);
        this.audit = Objects.requireNonNull(audit);
        this.policy = Objects.requireNonNull(policy);
    }

    @Override
    public GuardrailResult analyze(GuardrailRequest request) {
        Prediction prediction = inference.predict(request);
        GuardrailResult result = new GuardrailResult(
                request.subjectId(),
                prediction.score(),
                policy.classify(prediction.score()),
                prediction.reasons(),
                prediction.modelVersion());
        audit.record(request, result);
        return result;
    }
}
