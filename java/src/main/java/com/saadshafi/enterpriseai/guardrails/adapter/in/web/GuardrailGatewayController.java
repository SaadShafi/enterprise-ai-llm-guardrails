package com.saadshafi.enterpriseai.guardrails.adapter.in.web;

import com.saadshafi.enterpriseai.guardrails.domain.guard.GuardChain;
import com.saadshafi.enterpriseai.guardrails.domain.guard.GuardContext;
import com.saadshafi.enterpriseai.guardrails.domain.guard.OutputGuard;
import com.saadshafi.enterpriseai.guardrails.domain.guard.PiiRedactor;
import com.saadshafi.enterpriseai.guardrails.domain.guard.PromptInjectionDetector;
import com.saadshafi.enterpriseai.guardrails.domain.guard.RateLimiter;
import com.saadshafi.enterpriseai.guardrails.domain.guard.TokenBudget;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Clock;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** The gateway API. The client identity used for budgets and limits comes from the JWT. */
@RestController
@RequestMapping("/api/v1/guardrails")
public class GuardrailGatewayController {

    private static final Logger AUDIT = LoggerFactory.getLogger("AUDIT");

    private final GuardChain inputChain;
    private final GuardChain outputChain;

    public GuardrailGatewayController(@Value("${guardrails.system-prompt:You are a helpful banking assistant.}")
            String systemPrompt) {
        Clock clock = Clock.systemUTC();
        this.inputChain = new GuardChain(List.of(
                new RateLimiter(20, 1, clock),
                new TokenBudget(200_000, clock),
                new PromptInjectionDetector(0.5),
                new PiiRedactor()));
        this.outputChain = new GuardChain(List.of(new OutputGuard(systemPrompt)));
    }

    @PostMapping("/input")
    public Verdict input(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TextRequest body) {
        return audit("input", inputChain.run(new GuardContext(jwt.getSubject(), body.text())));
    }

    @PostMapping("/output")
    public Verdict output(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody TextRequest body) {
        return audit("output", outputChain.run(new GuardContext(jwt.getSubject(), body.text())));
    }

    private static Verdict audit(String stage, GuardContext ctx) {
        AUDIT.info("guardrail stage={} client={} decision={} reasons={} pii={}", stage, ctx.clientId(),
                ctx.decision(), ctx.reasons(), ctx.piiFound());
        return new Verdict(ctx.decision().name(), ctx.blocked() ? "" : ctx.text(), ctx.reasons(), ctx.piiFound());
    }

    public record TextRequest(@NotNull @Size(max = 20_000) String text) {
    }

    public record Verdict(String decision, String text, List<String> reasons, List<String> piiFound) {
    }
}
