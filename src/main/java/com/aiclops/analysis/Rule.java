package com.aiclops.analysis;

import java.util.List;
import java.util.regex.Pattern;

/**
 * A transparent detection rule: if the pattern is found in a log line,
 * the line belongs to this category.
 *
 * @param id          short identifier, e.g. OUT_OF_MEMORY
 * @param title       human readable category name
 * @param severity    how serious this category usually is
 * @param pattern     regular expression searched in each line
 * @param explanation short plain-English explanation
 * @param checks      safe troubleshooting checks (shown only, never executed)
 */
public record Rule(String id, String title, Severity severity, Pattern pattern,
                   String explanation, List<String> checks) {

    public boolean matches(String line) {
        return pattern.matcher(line).find();
    }
}
