package com.aiclops.ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.Set;

/**
 * Calls the Anthropic Messages API (POST /v1/messages) with Java's built-in HTTP client.
 * Only used when the user runs with --ai, has configured a key, and confirms sending.
 */
public final class AnthropicClient implements AiClient {

    static final String API_VERSION = "2026-10-21";
    static final String FALLBACK_BETA = "server-side-fallback-2026-07-01";
    static final int MAX_TOKENS = 4000;

    /** Models that accept the server-side refusal fallback ("fallbacks": "default"). */
    private static final Set<String> FALLBACK_MODELS = Set.of(
            "claude-opus-5-5", "claude-opus-5", "claude-sonnet-5-5", "claude-fable-5-1", "claude-fable-5-2");

    private final AiConfig config;
    private final HttpClient http;

    public AnthropicClient(AiConfig config) {
        this.config = config;
        this.http = AiClient.newHttpClient();
    }

    @Override
    public AiResult explain(String systemPrompt, String userPrompt) throws AiException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(
                        URI.create(AiClient.trimSlash(config.baseUrl()) + "/v1/messages"))
                .timeout(Duration.ofSeconds(config.timeoutSeconds()))
                .header("content-type", "application/json")
                .header("x-api-key", config.apiKey())
                .header("anthropic-version", API_VERSION);
        if (usesFallbacks(config.model())) {
            builder.header("anthropic-beta", FALLBACK_BETA);
        }
        HttpRequest request = builder
                .POST(HttpRequest.BodyPublishers.ofString(buildRequestBody(config, systemPrompt, userPrompt)))
                .build();

        HttpResponse<String> response = AiClient.send(http, request);
        return parseResponse(response.statusCode(), response.body(), config.model());
    }

    static boolean usesFallbacks(String model) {
        return FALLBACK_MODELS.contains(model);
    }

    static String buildRequestBody(AiConfig config, String systemPrompt, String userPrompt) {
        StringBuilder b = new StringBuilder("{");
        b.append("\"model\":").append(Json.quote(config.model()));
        b.append(",\"max_tokens\":").append(MAX_TOKENS);
        if (config.effort() != null) {
            b.append(",\"output_config\":{\"effort\":").append(Json.quote(config.effort())).append('}');
        }
        if (usesFallbacks(config.model())) {
            b.append(",\"fallbacks\":\"default\"");
        }
        b.append(",\"system\":").append(Json.quote(systemPrompt));
        b.append(",\"messages\":[{\"role\":\"user\",\"content\":").append(Json.quote(userPrompt)).append("}]");
        return b.append('}').toString();
    }

    static AiResult parseResponse(int status, String body, String requestedModel) throws AiException {
        Map<String, Object> root;
        try {
            root = Json.asObject(Json.parse(body));
        } catch (RuntimeException e) {
            throw new AiException("Could not read the AI provider response (HTTP " + status + ").");
        }
        if (status != 200) {
            String message = Json.asString(Json.asObject(root.get("error")).get("message"));
            throw new AiException("AI provider returned HTTP " + status + (message != null ? ": " + message : "."));
        }

        String stopReason = Json.asString(root.get("stop_reason"));
        String model = Json.asString(root.get("model"));
        if (model == null) {
            model = requestedModel;
        }
        if ("refusal".equals(stopReason)) {
            return new AiResult("", AiConfig.PROVIDER_ANTHROPIC, model, true, false);
        }

        // The answer is the concatenation of all "text" blocks (thinking blocks are skipped).
        StringBuilder text = new StringBuilder();
        for (Object block : Json.asList(root.get("content"))) {
            Map<String, Object> b = Json.asObject(block);
            if ("text".equals(b.get("type")) && b.get("text") instanceof String t) {
                text.append(t);
            }
        }
        if (text.isEmpty()) {
            throw new AiException("The AI provider returned no text (stop reason: " + stopReason + ").");
        }
        return new AiResult(text.toString().strip(), AiConfig.PROVIDER_ANTHROPIC, model, false,
                "max_tokens".equals(stopReason));
    }
}
