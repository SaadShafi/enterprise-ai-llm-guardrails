package com.saadshafi.enterpriseai.guardrails.domain.guard;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Replaces personal data with typed placeholders. Card numbers must pass the Luhn check. */
public final class PiiRedactor implements GuardFilter {

    private static final Map<String, Pattern> PATTERNS = new LinkedHashMap<>();

    static {
        PATTERNS.put("EMAIL", Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.]+"));
        PATTERNS.put("IBAN", Pattern.compile("\\b[A-Z]{2}\\d{2}[A-Z0-9]{11,30}\\b"));
        PATTERNS.put("CNIC", Pattern.compile("\\b\\d{5}-\\d{7}-\\d\\b"));
        PATTERNS.put("PHONE", Pattern.compile("(?:\\+92|\\b0)3\\d{2}[- ]?\\d{7}\\b"));
        PATTERNS.put("CARD", Pattern.compile("\\b(?:\\d[ -]?){13,19}\\b"));
    }

    public record Result(String text, List<String> kinds) {
    }

    public Result redact(String input) {
        String text = input;
        List<String> kinds = new ArrayList<>();
        for (Map.Entry<String, Pattern> e : PATTERNS.entrySet()) {
            Matcher m = e.getValue().matcher(text);
            StringBuilder sb = new StringBuilder();
            while (m.find()) {
                boolean sensitive = !"CARD".equals(e.getKey()) || luhnValid(m.group());
                if (sensitive) {
                    kinds.add(e.getKey());
                }
                m.appendReplacement(sb, Matcher.quoteReplacement(sensitive ? "[" + e.getKey() + "]" : m.group()));
            }
            m.appendTail(sb);
            text = sb.toString();
        }
        return new Result(text, List.copyOf(kinds));
    }

    static boolean luhnValid(String number) {
        String digits = number.replaceAll("\\D", "");
        if (digits.length() < 13) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < digits.length(); i++) {
            int d = digits.charAt(digits.length() - 1 - i) - '0';
            if (i % 2 == 1) {
                d = d * 2 > 9 ? d * 2 - 9 : d * 2;
            }
            sum += d;
        }
        return sum % 10 == 0;
    }

    @Override
    public void apply(GuardContext context) {
        Result r = redact(context.text());
        context.redacted(r.text(), r.kinds());
    }
}
