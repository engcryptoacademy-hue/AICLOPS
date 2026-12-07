package com.aiclops.ai;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RedactorTest {

    @Test
    void masksKeyValueSecrets() {
        String r = Redactor.redact("login failed password=Hunter2 token: abc123 api_key=\"xyz\"");
        assertFalse(r.contains("Hunter2"));
        assertFalse(r.contains("abc123"));
        assertFalse(r.contains("xyz"));
        assertTrue(r.contains("password=[REDACTED]"));
    }

    @Test
    void masksBearerTokensKeysAndEmails() {
        String r = Redactor.redact("Authorization header Bearer eyJhbGciOi.payload.sig from bob@example.com "
                + "key AKIAIOSFODNN7EXAMPLE sk-abcdefghijklmnopqrstu");
        assertFalse(r.contains("eyJhbGciOi"));
        assertFalse(r.contains("bob@example.com"));
        assertFalse(r.contains("AKIAIOSFODNN7EXAMPLE"));
        assertFalse(r.contains("sk-abcdefghijklmnopqrstu"));
    }

    @Test
    void leavesNormalTextUnchanged() {
        String line = "ERROR java.net.ConnectException: Connection refused to 10.0.0.5:8080";
        assertEquals(line, Redactor.redact(line));
    }
}
