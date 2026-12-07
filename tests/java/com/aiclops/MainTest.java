package com.aiclops;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** End-to-end tests of the command line. No network call is made. */
class MainTest {

    private record Run(int code, String out, String err) {
    }

    private Run run(String stdin, String... args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        int code = Main.run(args, new ByteArrayInputStream(stdin.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(out, true, StandardCharsets.UTF_8), new PrintStream(err, true, StandardCharsets.UTF_8),
                Map.of(), null);
        return new Run(code, out.toString(StandardCharsets.UTF_8), err.toString(StandardCharsets.UTF_8));
    }

    @Test
    void analysesSampleFile() {
        Run r = run("", "samples/app-errors.log");
        assertEquals(0, r.code());
        assertTrue(r.out().contains("RULE-BASED ANALYSIS"));
        assertTrue(r.out().contains("Overall severity: CRITICAL"));
        assertTrue(r.out().contains("Out of memory"));
        assertTrue(r.out().contains("nothing is executed"));
        assertFalse(r.out().contains("demo-not-a-real-token"), "secrets are never shown");
    }

    @Test
    void secretsAreMaskedOnScreen() {
        Run r = run("ERROR login failed password=abc123\nEND\n", "--paste");
        assertTrue(r.out().contains("password=[REDACTED]"));
        assertFalse(r.out().contains("abc123"));
    }

    @Test
    void analysesPastedText() {
        Run r = run("INFO ok\njava.net.ConnectException: Connection refused\nEND\n", "--paste");
        assertEquals(0, r.code());
        assertTrue(r.out().contains("Source          : pasted text"));
        assertTrue(r.out().contains("Connection failure"));
    }

    @Test
    void aiModeWithoutKeyStillWorksAndSendsNothing() {
        Run r = run("", "samples/app-errors.log", "--ai");
        assertEquals(0, r.code());
        assertTrue(r.out().contains("RULE-BASED ANALYSIS"));
        assertTrue(r.out().contains("AI mode is not configured"));
        assertFalse(r.out().contains("AI-GENERATED"));
    }

    @Test
    void missingFileIsAnError() {
        Run r = run("", "does-not-exist.log");
        assertEquals(1, r.code());
        assertTrue(r.err().contains("not found"));
    }

    @Test
    void noArgumentsShowsUsage() {
        Run r = run("");
        assertEquals(1, r.code());
        assertTrue(r.err().contains("Usage:"));
    }

    @Test
    void helpAndVersion() {
        assertTrue(run("", "--help").out().contains("--paste"));
        assertTrue(run("", "--version").out().contains(Main.VERSION));
    }
}
