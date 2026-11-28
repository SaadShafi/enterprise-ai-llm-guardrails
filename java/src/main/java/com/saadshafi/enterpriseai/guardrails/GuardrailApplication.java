package com.saadshafi.enterpriseai.guardrails;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Entry point of the LLM Evaluation and Guardrails Platform enterprise service.
 *
 * <p>Hexagonal architecture: {@code domain} (pure Java), {@code application} (use cases)
 * and {@code adapter} (web, ML client, audit), wired together in {@code config}.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class GuardrailApplication {

    public static void main(String[] args) {
        SpringApplication.run(GuardrailApplication.class, args);
    }
}
