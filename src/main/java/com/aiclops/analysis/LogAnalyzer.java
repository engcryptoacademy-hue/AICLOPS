package com.aiclops.analysis;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Applies the rules to each log line and groups the matches into findings. */
public final class LogAnalyzer {

    private final List<Rule> rules;

    public LogAnalyzer() {
        this(RuleSet.defaultRules());
    }

    public LogAnalyzer(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }

    public AnalysisResult analyze(String source, List<String> lines) {
        Map<Rule, List<LogLine>> matches = new LinkedHashMap<>();

        for (int i = 0; i < lines.size(); i++) {
            String text = lines.get(i);
            if (text == null || text.isBlank()) {
                continue;
            }
            for (Rule rule : rules) {
                if (rule.matches(text)) {
                    matches.computeIfAbsent(rule, r -> new ArrayList<>()).add(new LogLine(i + 1, text));
                    break; // first matching rule wins
                }
            }
        }

        List<Finding> findings = matches.entrySet().stream()
                .map(e -> new Finding(e.getKey(), List.copyOf(e.getValue())))
                .sorted(Comparator.comparing((Finding f) -> f.rule().severity()).reversed()
                        .thenComparingInt(f -> f.lines().get(0).number()))
                .toList();

        return new AnalysisResult(source, lines.size(), findings);
    }
}
