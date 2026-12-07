package com.aiclops.ai;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** An AI provider that can explain flagged log lines. */
public interface AiClient {

    AiResult explain(String systemPrompt, String userPrompt) throws AiException;

    static AiClient create(AiConfig config) {
        return switch (config.provider()) {
            case AiConfig.PROVIDER_ANTHROPIC -> new AnthropicClient(config);
            case AiConfig.PROVIDER_OPENAI -> new OpenAiCompatibleClient(config);
            default -> throw new IllegalArgumentException("Unknown provider: " + config.provider());
        };
    }

    static HttpClient newHttpClient() {
        return HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
    }

    /** Sends the request and converts network problems into an AiException. */
    static HttpResponse<String> send(HttpClient http, HttpRequest request) throws AiException {
        try {
            return http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new AiException("Could not reach the AI provider (" + e.getClass().getSimpleName() + ").");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AiException("The AI request was interrupted.");
        }
    }

    static String trimSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
