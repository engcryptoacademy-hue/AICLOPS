package com.aiclops.analysis;

import java.util.List;

/** All log lines that matched one rule. */
public record Finding(Rule rule, List<LogLine> lines) {
}
