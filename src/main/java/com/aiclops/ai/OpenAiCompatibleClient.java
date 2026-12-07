package com.aiclops.ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Calls any OpenAI-compatible "chat completions" endpoint (set AICLOPS_AI_BASE_URL and AICLOPS_AI_MODEL).
 * Only used when the user runs with --ai, has configured a key, and confirms sending.
 */
public final class OpenAiCompatibleClient implements AiClient {

    private final AiConfig config;
    private final HttpClient http;

    public OpenAiCompatibleClient(AiConfig config) {
        this.config = config;
        this.http = AiClient.newHttpClient();
    }

    @Override
    public AiResult explain(String systemPrompt, String userPrompt) throws AiException {
        HttpRequest request = HttpRequest.newBuilder(
                        URI.create(AiClient.trimSlash(config.baseUrl()) + "/chat/completions"))
                .timeout(Duration.ofSeconds(config.timeoutSeconds()))
                .header("content-type", "application/json")
                .header("authorization", "Bearer " + config.apiKey())
                .POST(HttpRequest.BodyPublishers.ofString(buildRequestBody(config.model(), systemPrompt, userPrompt)))
                .build();
        HttpResponse<String> response = AiClient.send(http, request);
        return parseResponse(response.statusCode(), response.body(), config.model());
    }

    static String buildRequestBody(String model, String systemPrompt, String userPrompt) {
        return "{\"model\":" + Json.quote(model)
                + ",\"messages\":[{\"role\":\"system\",\"content\":" + Json.quote(systemPrompt) + "},"
                + "{\"role\":\"user\",\"content\":" + Json.quote(userPrompt) + "}]}";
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
        List<Object> choices = Json.asList(root.get("choices"));
        if (choices.isEmpty()) {
            throw new AiException("The AI provider returned no answer.");
        }
        Map<String, Object> choice = Json.asObject(choices.get(0));
        String text = Json.asString(Json.asObject(choice.get("message")).get("content"));
        if (text == null || text.isBlank()) {
            throw new AiException("The AI provider returned no text.");
        }
        String model = Json.asString(root.get("model"));
        return new AiResult(text.strip(), AiConfig.PROVIDER_OPENAI, model != null ? model : requestedModel, false,
                "length".equals(choice.get("finish_reason")));
    }
}
