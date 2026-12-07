package com.aiclops.analysis;

import java.util.List;

/**
 * Result of analysing one log.
 *
 * @param source     where the log came from (file path or "pasted text")
 * @param totalLines number of lines read
 * @param findings   findings sorted from most to least severe
 */
public record AnalysisResult(String source, int totalLines, List<Finding> findings) {

    /** Highest severity found, or INFO when nothing was flagged. */
    public Severity overallSeverity() {
        return findings.stream()
                .map(f -> f.rule().severity())
                .max(Enum::compareTo)
                .orElse(Severity.INFO);
    }

    /** Number of log lines that matched any rule. */
    public int flaggedLineCount() {
        return findings.stream().mapToInt(f -> f.lines().size()).sum();
    }

    public boolean hasFindings() {
        return !findings.isEmpty();
    }
}
