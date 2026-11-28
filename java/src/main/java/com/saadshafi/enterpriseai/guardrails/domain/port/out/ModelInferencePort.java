package com.saadshafi.enterpriseai.guardrails.domain.port.out;

import com.saadshafi.enterpriseai.guardrails.domain.model.Prediction;
import com.saadshafi.enterpriseai.guardrails.domain.model.GuardrailRequest;

/** Outbound port (driven side): any model runtime (Python service, ONNX, DJL) can implement it. */
@FunctionalInterface
public interface ModelInferencePort {

    Prediction predict(GuardrailRequest request);
}
