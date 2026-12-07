package com.aiclops.analysis;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogAnalyzerTest {

    private final LogAnalyzer analyzer = new LogAnalyzer();

    private Map<String, Finding> byId(AnalysisResult result) {
        return result.findings().stream().collect(Collectors.toMap(f -> f.rule().id(), Function.identity()));
    }

    @Test
    void detectsOutOfMemoryAsCritical() {
        AnalysisResult r = analyzer.analyze("t", List.of(
                "INFO starting",
                "java.lang.OutOfMemoryError: Java heap space"));
        Finding f = byId(r).get("OUT_OF_MEMORY");
        assertEquals(Severity.CRITICAL, f.rule().severity());
        assertEquals(2, f.lines().get(0).number());
        assertEquals(Severity.CRITICAL, r.overallSeverity());
    }

    @Test
    void detectsConnectionAndPermissionProblems() {
        AnalysisResult r = analyzer.analyze("t", List.of(
                "java.net.ConnectException: Connection refused",
                "open /var/app/x.csv: Permission denied"));
        Map<String, Finding> f = byId(r);
        assertTrue(f.containsKey("CONNECTION_FAILURE"));
        assertTrue(f.containsKey("PERMISSION_DENIED"));
    }

    @Test
    void specificRuleWinsOverGenericErrorLevel() {
        AnalysisResult r = analyzer.analyze("t", List.of(
                "2026-12-01 ERROR java.net.SocketTimeoutException: Read timed out"));
        assertEquals(1, r.findings().size());
        assertEquals("TIMEOUT", r.findings().get(0).rule().id());
    }

    @Test
    void plainErrorLineFallsBackToErrorLevelRule() {
        AnalysisResult r = analyzer.analyze("t", List.of("2026-12-01 ERROR Payment request failed"));
        assertEquals("ERROR_LEVEL", r.findings().get(0).rule().id());
        assertEquals(Severity.MEDIUM, r.overallSeverity());
    }

    @Test
    void warningsAreLowSeverity() {
        AnalysisResult r = analyzer.analyze("t", List.of("WARN disk usage at 91%"));
        assertEquals("WARNING", r.findings().get(0).rule().id());
        assertEquals(Severity.LOW, r.overallSeverity());
    }

    @Test
    void lowercaseWordErrorIsNotFlagged() {
        AnalysisResult r = analyzer.analyze("t", List.of("INFO Error rate in the last hour: 0", "INFO no error found"));
        assertFalse(r.hasFindings());
        assertEquals(Severity.INFO, r.overallSeverity());
    }

    @Test
    void findingsAreSortedMostSevereFirst() {
        AnalysisResult r = analyzer.analyze("t", List.of(
                "WARN something",
                "ERROR plain error",
                "java.lang.OutOfMemoryError"));
        assertEquals(Severity.CRITICAL, r.findings().get(0).rule().severity());
        assertEquals(Severity.LOW, r.findings().get(r.findings().size() - 1).rule().severity());
    }

    @Test
    void blankLinesAreIgnoredButCounted() {
        AnalysisResult r = analyzer.analyze("t", List.of("", "   ", "ERROR x"));
        assertEquals(3, r.totalLines());
        assertEquals(1, r.flaggedLineCount());
        assertEquals(3, r.findings().get(0).lines().get(0).number());
    }

    @Test
    void sampleApplicationLogProducesExpectedCategories() throws IOException {
        AnalysisResult r = analyzer.analyze("app", LogLoader.fromFile(Path.of("samples/app-errors.log")));
        Map<String, Finding> f = byId(r);
        for (String id : List.of("OUT_OF_MEMORY", "FATAL", "CONNECTION_FAILURE", "TIMEOUT", "PERMISSION_DENIED",
                "NULL_POINTER", "AUTH_FAILURE", "ERROR_LEVEL", "WARNING")) {
            assertTrue(f.containsKey(id), "missing " + id);
        }
        assertEquals(22, r.totalLines());
        assertEquals(Severity.CRITICAL, r.overallSeverity());
        assertEquals(3, f.get("ERROR_LEVEL").lines().size());
    }

    @Test
    void sampleServerLogProducesExpectedCategories() throws IOException {
        AnalysisResult r = analyzer.analyze("srv", LogLoader.fromFile(Path.of("samples/server-issues.log")));
        Map<String, Finding> f = byId(r);
        for (String id : List.of("PORT_IN_USE", "DISK_FULL", "FILE_NOT_FOUND", "DATABASE", "CLASS_NOT_FOUND",
                "WARNING")) {
            assertTrue(f.containsKey(id), "missing " + id);
        }
    }

    @Test
    void cleanSampleHasNoFindings() throws IOException {
        AnalysisResult r = analyzer.analyze("clean", LogLoader.fromFile(Path.of("samples/clean.log")));
        assertFalse(r.hasFindings());
    }
}
