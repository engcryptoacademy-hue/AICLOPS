package com.aiclops.ai;

import java.util.regex.Pattern;

/**
 * Masks values that should never leave the machine (passwords, tokens, keys, e-mail addresses)
 * before any log text is sent to an AI provider.
 */
public final class Redactor {

    private static final Pattern KEY_VALUE_SECRET = Pattern.compile(
            "(?i)\\b(password|passwd|pwd|secret|token|api[_-]?key|access[_-]?key|private[_-]?key|authorization)"
                    + "(\\s*[=:]\\s*)(\"?)[^\\s,;\"']+");
    private static final Pattern BEARER = Pattern.compile("(?i)\\bBearer\\s+[A-Za-z0-9._~+/=-]+");
    private static final Pattern AWS_ACCESS_KEY = Pattern.compile("\\b(AKIA|ASIA)[0-9A-Z]{16}\\b");
    private static final Pattern API_KEY_PREFIX = Pattern.compile("\\bsk-[A-Za-z0-9_-]{16,}");
    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");

    private Redactor() {
    }

    public static String redact(String text) {
        String r = KEY_VALUE_SECRET.matcher(text).replaceAll("$1$2$3[REDACTED]");
        r = BEARER.matcher(r).replaceAll("Bearer [REDACTED]");
        r = AWS_ACCESS_KEY.matcher(r).replaceAll("[REDACTED_AWS_KEY]");
        r = API_KEY_PREFIX.matcher(r).replaceAll("[REDACTED_API_KEY]");
        r = EMAIL.matcher(r).replaceAll("[EMAIL]");
        return r;
    }
}
