package com.saadshafi.enterpriseai.guardrails.config;

import com.saadshafi.enterpriseai.guardrails.application.GuardrailService;
import com.saadshafi.enterpriseai.guardrails.domain.policy.RiskPolicy;
import com.saadshafi.enterpriseai.guardrails.domain.port.in.AnalyzeGuardrailUseCase;
import com.saadshafi.enterpriseai.guardrails.domain.port.out.AuditPort;
import com.saadshafi.enterpriseai.guardrails.domain.port.out.ModelInferencePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Composition root: wires framework-free use cases to their adapters. */
@Configuration
public class UseCaseConfig {

    @Bean
    RiskPolicy riskPolicy(
            @Value("${risk.medium-threshold:0.5}") double medium,
            @Value("${risk.high-threshold:0.8}") double high) {
        return new RiskPolicy(medium, high);
    }

    @Bean
    AnalyzeGuardrailUseCase analyzeGuardrailUseCase(ModelInferencePort inference, AuditPort audit, RiskPolicy policy) {
        return new GuardrailService(inference, audit, policy);
    }
}
