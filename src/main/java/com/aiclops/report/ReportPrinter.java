package com.aiclops.report;

import com.aiclops.Main;
import com.aiclops.ai.Redactor;
import com.aiclops.analysis.AnalysisResult;
import com.aiclops.analysis.Finding;
import com.aiclops.analysis.LogLine;

import java.util.ArrayList;
import java.util.List;

/** Formats the rule-based analysis as plain text for the terminal. */
public final class ReportPrinter {

    public static final String RULE = "=".repeat(70);
    private static final int MAX_SHOWN_LINE_LENGTH = 110;
    private static final int WRAP_WIDTH = 66;

    private ReportPrinter() {
    }

    public static String format(AnalysisResult result, int maxLinesPerIssue, boolean aiRequested) {
        StringBuilder out = new StringBuilder();
        out.append(RULE).append('\n');
        out.append(" AICLOPS - AI-Assisted Application Log Analyzer  v").append(Main.VERSION).append('\n');
        out.append(RULE).append('\n');
        out.append("Source          : ").append(result.source()).append('\n');
        out.append("Lines analyzed  : ").append(result.totalLines()).append('\n');
        out.append("Flagged lines   : ").append(result.flaggedLineCount()).append('\n');
        out.append("Issue categories: ").append(result.findings().size()).append('\n');
        out.append("Overall severity: ").append(result.overallSeverity()).append('\n');
        out.append('\n');
        out.append(section("RULE-BASED ANALYSIS (local rules, no AI)")).append('\n');

        if (!result.hasFindings()) {
            out.append('\n');
            out.append("No known error patterns were found. Based on the local rules the log looks clean.\n");
            return out.toString();
        }

        int index = 1;
        for (Finding finding : result.findings()) {
            out.append('\n');
            out.append('[').append(index++).append("] ")
                    .append(finding.rule().severity()).append(" | ")
                    .append(finding.rule().title()).append(" | ")
                    .append(finding.lines().size()).append(" line(s)\n");

            out.append("    Lines:\n");
            List<LogLine> lines = finding.lines();
            int shown = Math.min(lines.size(), maxLinesPerIssue);
            for (int i = 0; i < shown; i++) {
                LogLine line = lines.get(i);
                // Secrets are masked on screen too, so screenshots and recordings never show them.
                out.append("      L").append(line.number()).append("  ")
                        .append(shorten(Redactor.redact(line.text().strip()))).append('\n');
            }
            if (lines.size() > shown) {
                out.append("      ... and ").append(lines.size() - shown).append(" more line(s)\n");
            }

            out.append("    Explanation:\n");
            for (String part : wrap(finding.rule().explanation(), WRAP_WIDTH)) {
                out.append("      ").append(part).append('\n');
            }

            out.append("    Suggested checks (review manually - nothing is executed):\n");
            for (String check : finding.rule().checks()) {
                List<String> wrapped = wrap(check, WRAP_WIDTH - 2);
                out.append("      - ").append(wrapped.get(0)).append('\n');
                for (int i = 1; i < wrapped.size(); i++) {
                    out.append("        ").append(wrapped.get(i)).append('\n');
                }
            }
        }

        if (!aiRequested) {
            out.append('\n');
            out.append("Tip: add --ai for an optional AI-assisted explanation (needs an API key, asks before sending).\n");
        }
        return out.toString();
    }

    public static String section(String title) {
        String head = "--- " + title + " ";
        return head + "-".repeat(Math.max(3, RULE.length() - head.length()));
    }

    static String shorten(String text) {
        if (text.length() <= MAX_SHOWN_LINE_LENGTH) {
            return text;
        }
        return text.substring(0, MAX_SHOWN_LINE_LENGTH - 3) + "...";
    }

    /** Simple word wrap. */
    public static List<String> wrap(String text, int width) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : text.strip().split("\\s+")) {
            if (current.length() > 0 && current.length() + 1 + word.length() > width) {
                result.add(current.toString());
                current.setLength(0);
            }
            if (current.length() > 0) {
                current.append(' ');
            }
            current.append(word);
        }
        if (current.length() > 0 || result.isEmpty()) {
            result.add(current.toString());
        }
        return result;
    }
}
