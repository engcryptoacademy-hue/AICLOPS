package com.aiclops.ai;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests request building and response parsing offline. No network call is made. */
class AiClientParsingTest {

    private final AiConfig anthropic = AiConfig.fromValues(Map.of("AICLOPS_AI_API_KEY", "test-key"));

    @Test
    void anthropicRequestBodyIsValidJsonWithExpectedFields() {
        String body = AnthropicClient.buildRequestBody(anthropic, "system \"rules\"", "user\nlines");
        Map<String, Object> m = Json.asObject(Json.parse(body));
        assertEquals("claude-opus-5-5", m.get("model"));
        assertEquals("default", m.get("fallbacks"));
        assertEquals("low", Json.asObject(m.get("output_config")).get("effort"));
        assertEquals("system \"rules\"", m.get("system"));
        assertFalse(body.contains("test-key"), "the key goes in a header, never in the body");
    }

    @Test
    void anthropicResponseTextBlocksAreJoinedAndThinkingSkipped() throws AiException {
        String body = "{\"model\":\"claude-opus-5-5\",\"stop_reason\":\"end_turn\",\"content\":["
                + "{\"type\":\"thinking\",\"thinking\":\"\"},"
                + "{\"type\":\"text\",\"text\":\"Likely cause: \"},"
                + "{\"type\":\"text\",\"text\":\"the heap is too small.\"}]}";
        AiResult r = AnthropicClient.parseResponse(200, body, "claude-opus-5-5");
        assertEquals("Likely cause: the heap is too small.", r.text());
        assertFalse(r.refused());
        assertFalse(r.truncated());
    }

    @Test
    void anthropicRefusalIsReported() throws AiException {
        AiResult r = AnthropicClient.parseResponse(200,
                "{\"stop_reason\":\"refusal\",\"content\":[]}", "claude-opus-5-5");
        assertTrue(r.refused());
    }

    @Test
    void anthropicHttpErrorBecomesException() {
        AiException e = assertThrows(AiException.class, () -> AnthropicClient.parseResponse(401,
                "{\"type\":\"error\",\"error\":{\"type\":\"authentication_error\",\"message\":\"invalid x-api-key\"}}",
                "m"));
        assertTrue(e.getMessage().contains("401"));
    }

    @Test
    void openAiCompatibleResponseIsParsed() throws AiException {
        String body = "{\"model\":\"m1\",\"choices\":[{\"finish_reason\":\"stop\","
                + "\"message\":{\"role\":\"assistant\",\"content\":\"Check the port.\"}}]}";
        AiResult r = OpenAiCompatibleClient.parseResponse(200, body, "m1");
        assertEquals("Check the port.", r.text());
        assertEquals("openai", r.provider());
    }

    @Test
    void openAiRequestBodyIsValidJson() {
        Map<String, Object> m = Json.asObject(Json.parse(
                OpenAiCompatibleClient.buildRequestBody("m1", "sys", "user")));
        assertEquals("m1", m.get("model"));
        assertEquals(2, Json.asList(m.get("messages")).size());
    }
}
