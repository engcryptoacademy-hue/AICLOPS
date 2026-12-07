package com.aiclops.ai;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Optional AI settings, read from environment variables or a local .env file
 * (environment variables win). Nothing here is required for the rule-based analysis.
 *
 * <pre>
 * AICLOPS_AI_PROVIDER         anthropic (default) | openai  (any OpenAI-compatible endpoint)
 * AICLOPS_AI_API_KEY          the provider API key - keep it local, never commit it
 * AICLOPS_AI_MODEL            model name (default for anthropic: claude-opus-5-5; required for openai)
 * AICLOPS_AI_BASE_URL         optional custom endpoint
 * AICLOPS_AI_EFFORT           anthropic only: low (default) | medium | high | none
 * AICLOPS_AI_TIMEOUT_SECONDS  default 60
 * </pre>
 */
public record AiConfig(String provider, String apiKey, String model, String baseUrl, String effort,
                       int timeoutSeconds) {

    public static final String PROVIDER_ANTHROPIC = "anthropic";
    public static final String PROVIDER_OPENAI = "openai";
    public static final String DEFAULT_ANTHROPIC_MODEL = "claude-opus-5-5";
    public static final String DEFAULT_ANTHROPIC_URL = "https://api.anthropic.com";
    public static final String DEFAULT_OPENAI_URL = "https://api.openai.com/v1";

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank();
    }

    /** Loads settings: values from the .env file first, then environment variables override them. */
    public static AiConfig load(Map<String, String> environment, Path dotEnvFile) {
        Map<String, String> values = new HashMap<>(readDotEnv(dotEnvFile));
        environment.forEach((key, value) -> {
            if (key.startsWith("AICLOPS_") && value != null && !value.isBlank()) {
                values.put(key, value);
            }
        });
        return fromValues(values);
    }

    static AiConfig fromValues(Map<String, String> v) {
        String provider = v.getOrDefault("AICLOPS_AI_PROVIDER", PROVIDER_ANTHROPIC).strip().toLowerCase(Locale.ROOT);
        if (!provider.equals(PROVIDER_ANTHROPIC) && !provider.equals(PROVIDER_OPENAI)) {
            throw new IllegalArgumentException("Unknown AICLOPS_AI_PROVIDER '" + provider
                    + "'. Use 'anthropic' or 'openai'.");
        }
        boolean anthropic = provider.equals(PROVIDER_ANTHROPIC);

        String apiKey = blankToNull(v.get("AICLOPS_AI_API_KEY"));
        String model = blankToNull(v.get("AICLOPS_AI_MODEL"));
        if (model == null && anthropic) {
            model = DEFAULT_ANTHROPIC_MODEL;
        }
        String baseUrl = blankToNull(v.get("AICLOPS_AI_BASE_URL"));
        if (baseUrl == null) {
            baseUrl = anthropic ? DEFAULT_ANTHROPIC_URL : DEFAULT_OPENAI_URL;
        }
        String effort = blankToNull(v.get("AICLOPS_AI_EFFORT"));
        if (effort == null && anthropic) {
            effort = "low";
        }
        if ("none".equalsIgnoreCase(effort)) {
            effort = null;
        }
        int timeout = 60;
        String t = blankToNull(v.get("AICLOPS_AI_TIMEOUT_SECONDS"));
        if (t != null) {
            try {
                timeout = Math.max(5, Integer.parseInt(t.strip()));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("AICLOPS_AI_TIMEOUT_SECONDS must be a number.");
            }
        }
        if (apiKey != null && model == null) {
            throw new IllegalArgumentException("AICLOPS_AI_MODEL must be set when AICLOPS_AI_PROVIDER=openai.");
        }
        return new AiConfig(provider, apiKey, model, baseUrl, effort, timeout);
    }

    static Map<String, String> readDotEnv(Path file) {
        if (file == null || !Files.isRegularFile(file)) {
            return Map.of();
        }
        try {
            return parseDotEnv(Files.readAllLines(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            return Map.of();
        }
    }

    /** Parses simple KEY=VALUE lines; ignores blank lines and # comments. */
    public static Map<String, String> parseDotEnv(List<String> lines) {
        Map<String, String> values = new LinkedHashMap<>();
        for (String raw : lines) {
            String line = raw.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.startsWith("export ")) {
                line = line.substring(7).strip();
            }
            int eq = line.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = line.substring(0, eq).strip();
            String value = line.substring(eq + 1).strip();
            if (value.length() >= 2 && (value.startsWith("\"") && value.endsWith("\"")
                    || value.startsWith("'") && value.endsWith("'"))) {
                value = value.substring(1, value.length() - 1);
            }
            values.put(key, value);
        }
        return values;
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.strip();
    }

    /** Never prints the API key. */
    @Override
    public String toString() {
        return "AiConfig[provider=" + provider + ", model=" + model + ", baseUrl=" + baseUrl
                + ", apiKey=" + (isConfigured() ? "****" : "(not set)") + "]";
    }
}
