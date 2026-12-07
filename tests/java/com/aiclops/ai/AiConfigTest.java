package com.aiclops.ai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiConfigTest {

    @Test
    void notConfiguredWithoutKey() {
        AiConfig c = AiConfig.load(Map.of(), null);
        assertFalse(c.isConfigured());
        assertEquals("anthropic", c.provider());
        assertEquals(AiConfig.DEFAULT_ANTHROPIC_MODEL, c.model());
    }

    @Test
    void environmentOverridesDotEnvFile(@TempDir Path dir) throws IOException {
        Path env = dir.resolve(".env");
        Files.writeString(env, "# comment\nAICLOPS_AI_API_KEY=from-file\nAICLOPS_AI_MODEL=\"file-model\"\n");
        AiConfig c = AiConfig.load(Map.of("AICLOPS_AI_MODEL", "env-model"), env);
        assertTrue(c.isConfigured());
        assertEquals("from-file", c.apiKey());
        assertEquals("env-model", c.model());
    }

    @Test
    void openAiProviderNeedsModel() {
        assertThrows(IllegalArgumentException.class, () -> AiConfig.fromValues(
                Map.of("AICLOPS_AI_PROVIDER", "openai", "AICLOPS_AI_API_KEY", "k")));
        AiConfig c = AiConfig.fromValues(Map.of("AICLOPS_AI_PROVIDER", "openai",
                "AICLOPS_AI_API_KEY", "k", "AICLOPS_AI_MODEL", "some-model"));
        assertEquals(AiConfig.DEFAULT_OPENAI_URL, c.baseUrl());
        assertNull(c.effort());
    }

    @Test
    void unknownProviderIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> AiConfig.fromValues(Map.of("AICLOPS_AI_PROVIDER", "other")));
    }

    @Test
    void toStringNeverShowsTheKey() {
        AiConfig c = AiConfig.fromValues(Map.of("AICLOPS_AI_API_KEY", "super-secret-value"));
        assertFalse(c.toString().contains("super-secret-value"));
    }

    @Test
    void parsesDotEnvLines() {
        Map<String, String> v = AiConfig.parseDotEnv(List.of("", "# x", "export A=1", "B = 'two'", "bad line"));
        assertEquals(Map.of("A", "1", "B", "two"), v);
    }
}
