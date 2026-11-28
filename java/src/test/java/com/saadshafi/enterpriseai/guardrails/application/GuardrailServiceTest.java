package com.saadshafi.enterpriseai.guardrails.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.saadshafi.enterpriseai.guardrails.domain.model.Prediction;
import com.saadshafi.enterpriseai.guardrails.domain.model.RiskLevel;
import com.saadshafi.enterpriseai.guardrails.domain.model.GuardrailRequest;
import com.saadshafi.enterpriseai.guardrails.domain.model.GuardrailResult;
import com.saadshafi.enterpriseai.guardrails.domain.policy.RiskPolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GuardrailServiceTest {

    private final List<GuardrailResult> audited = new ArrayList<>();

    private GuardrailService serviceReturning(double score) {
        return new GuardrailService(
                request -> new Prediction(score, List.of("feature_a"), "test-1"),
                (request, result) -> audited.add(result),
                new RiskPolicy(0.5, 0.8));
    }

    @Test
    void classifiesHighScoresAsHighRiskAndAuditsTheDecision() {
        GuardrailResult result = serviceReturning(0.93).analyze(new GuardrailRequest("abc-123", Map.of("amount", 950.0)));

        assertThat(result.riskLevel()).isEqualTo(RiskLevel.HIGH);
        assertThat(result.modelVersion()).isEqualTo("test-1");
        assertThat(audited).containsExactly(result);
    }

    @Test
    void classifiesLowScoresAsLowRisk() {
        GuardrailResult result = serviceReturning(0.1).analyze(new GuardrailRequest("abc-123", Map.of()));

        assertThat(result.riskLevel()).isEqualTo(RiskLevel.LOW);
    }
}
