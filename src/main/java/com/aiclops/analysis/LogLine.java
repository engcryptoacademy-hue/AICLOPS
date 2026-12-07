package com.aiclops.analysis;

/** One line of the log together with its 1-based line number. */
public record LogLine(int number, String text) {
}
