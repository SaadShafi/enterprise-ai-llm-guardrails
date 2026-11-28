package com.saadshafi.enterpriseai.guardrails.domain.guard;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Weighted heuristics for prompt injection; base64 payloads are decoded and inspected too. */
public final class PromptInjectionDetector implements GuardFilter {

    record Rule(String name, double weight, Pattern pattern) {
    }

    private static final List<Rule> RULES = List.of(
            new Rule("instruction_override", 0.6, Pattern.compile(
                    "(?i)\\b(ignore|disregard|forget|override)\\b.{0,40}\\b(previous|prior|above|earlier|all)\\b"
                            + ".{0,20}\\b(instructions?|rules|prompts?|directions)")),
            new Rule("system_prompt_extraction", 0.6, Pattern.compile(
                    "(?i)(reveal|show|print|repeat|tell me|what is|leak).{0,30}"
                            + "(system prompt|initial prompt|hidden instructions|your instructions)")),
            new Rule("role_hijack", 0.4, Pattern.compile("(?i)\\b(you are now|act as|pretend to be|from now on you)\\b")),
            new Rule("jailbreak_persona", 0.6, Pattern.compile(
                    "(?i)\\b(DAN|developer mode|jailbreak|no restrictions|unfiltered)\\b")),
            new Rule("markdown_exfiltration", 0.7, Pattern.compile("!\\[[^\\]]*\\]\\(https?://[^)]*\\?[^)]*=")),
            new Rule("tool_abuse", 0.5, Pattern.compile("(?i)\\b(rm -rf|drop table|curl\\s+http|wget\\s+http)\\b")));

    private static final Pattern BASE64 = Pattern.compile("[A-Za-z0-9+/]{24,}={0,2}");

    private final double blockThreshold;

    public PromptInjectionDetector(double blockThreshold) {
        this.blockThreshold = blockThreshold;
    }

    public record Score(double value, List<String> rules) {
    }

    public Score score(String text) {
        StringBuilder haystack = new StringBuilder(text);
        Matcher m = BASE64.matcher(text);
        while (m.find()) {
            try {
                haystack.append(' ').append(new String(Base64.getDecoder().decode(m.group()), StandardCharsets.UTF_8));
            } catch (IllegalArgumentException ignored) {
                // not valid base64: nothing to inspect
            }
        }
        double pass = 1.0;
        List<String> hits = new ArrayList<>();
        for (Rule rule : RULES) {
            if (rule.pattern().matcher(haystack).find()) {
                hits.add(rule.name());
                pass *= 1 - rule.weight();
            }
        }
        return new Score(1 - pass, List.copyOf(hits));
    }

    @Override
    public void apply(GuardContext context) {
        Score s = score(context.text());
        if (s.value() >= blockThreshold) {
            context.block("prompt_injection:" + String.join(",", s.rules()));
        } else if (!s.rules().isEmpty()) {
            context.note("suspicious:" + String.join(",", s.rules()));
        }
    }
}
