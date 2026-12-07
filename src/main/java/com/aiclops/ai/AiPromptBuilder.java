package com.aiclops.ai;

import com.aiclops.analysis.AnalysisResult;
import com.aiclops.analysis.Finding;
import com.aiclops.analysis.LogLine;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Builds the text sent to the AI provider. Only lines already flagged by the rules are sent
 * (never the whole log), they are limited in number and length, and secrets are masked.
 */
public final class AiPromptBuilder {

    public static final int MAX_LINES = 30;
    public static final int MAX_LINES_PER_FINDING = 5;
    public static final int MAX_LINE_CHARS = 300;

    public static final String SYSTEM_PROMPT = """
            You help an operator understand an application log. You receive log lines that a \
            rule-based analyzer already flagged, plus the rule categories. Explain the most likely \
            root cause in plain English, then list up to five safe, read-only troubleshooting checks. \
            Do not suggest destructive commands. Do not claim anything the lines do not support; say \
            when you are unsure. Keep the answer under 200 words and use plain text (no tables).""";

    private AiPromptBuilder() {
    }

    /** Picks up to 5 lines per finding (max 30 in total), sorted by line number, redacted and shortened. */
    public static List<LogLine> selectLines(AnalysisResult result) {
        List<LogLine> selected = new ArrayList<>();
        for (Finding finding : result.findings()) {
            for (LogLine line : finding.lines().stream().limit(MAX_LINES_PER_FINDING).toList()) {
                if (selected.size() >= MAX_LINES) {
                    break;
                }
                selected.add(new LogLine(line.number(), prepare(line.text())));
            }
        }
        selected.sort(Comparator.comparingInt(LogLine::number));
        return selected;
    }

    public static String buildUserPrompt(AnalysisResult result, List<LogLine> selectedLines) {
        StringBuilder b = new StringBuilder();
        b.append("Rule-based findings (overall severity ").append(result.overallSeverity()).append("):\n");
        for (Finding f : result.findings()) {
            b.append("- ").append(f.rule().severity()).append(": ").append(f.rule().title())
                    .append(" (").append(f.lines().size()).append(" line(s))\n");
        }
        b.append("\nFlagged log lines (secrets masked):\n");
        for (LogLine line : selectedLines) {
            b.append('L').append(line.number()).append(": ").append(line.text()).append('\n');
        }
        return b.toString();
    }

    static String prepare(String text) {
        String clean = Redactor.redact(text.strip());
        return clean.length() <= MAX_LINE_CHARS ? clean : clean.substring(0, MAX_LINE_CHARS) + "...";
    }
}
