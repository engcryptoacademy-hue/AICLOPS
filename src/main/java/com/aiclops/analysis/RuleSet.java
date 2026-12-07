package com.aiclops.analysis;

import java.util.List;
import java.util.regex.Pattern;

/**
 * The built-in detection rules.
 *
 * Order matters: each log line is assigned to the FIRST rule that matches,
 * so specific problems (out of memory, connection refused, ...) come before
 * the generic ones (any Exception, any ERROR line, warnings).
 */
public final class RuleSet {

    private RuleSet() {
    }

    public static List<Rule> defaultRules() {
        return List.of(
                rule("OUT_OF_MEMORY", "Out of memory", Severity.CRITICAL, true,
                        "OutOfMemoryError|Java heap space|GC overhead limit exceeded|Cannot allocate memory|Metaspace",
                        "The Java process ran out of memory. The application usually becomes unstable or stops "
                                + "after this error.",
                        "Check the configured maximum heap size (-Xmx) and the memory available on the machine.",
                        "Look at what the application was doing just before the error (large import, big request).",
                        "Check for data that keeps growing in memory (caches, lists that are never cleared).",
                        "Review memory usage over time with a monitoring tool before simply raising -Xmx."),

                rule("DISK_FULL", "Disk full", Severity.CRITICAL, true,
                        "No space left on device|Disk quota exceeded|not enough space on the disk",
                        "A write failed because the disk or partition is full.",
                        "Check free disk space (Linux: df -h, Windows: File Explorer > This PC).",
                        "Find large or growing folders such as old logs, temp files or uploads.",
                        "Check whether log rotation is configured."),

                rule("STACK_OVERFLOW", "Stack overflow", Severity.HIGH, true,
                        "StackOverflowError",
                        "A method called itself (directly or indirectly) too many times, usually endless recursion.",
                        "Read the repeated frames in the stack trace to find the recursive method.",
                        "Check the stop condition of the recursion."),

                rule("DATABASE", "Database error", Severity.HIGH, true,
                        "SQLException|SQLSTATE|deadlock|Too many connections|could not connect to (the )?(database|server)"
                                + "|Communications link failure",
                        "The application had a problem talking to its database.",
                        "Check that the database server is running and reachable from this machine.",
                        "Check the connection settings (host, port, database name, user).",
                        "Check the database connection limit and the application's connection pool size."),

                rule("TIMEOUT", "Timeout", Severity.MEDIUM, true,
                        "timed out|TimeoutException|SocketTimeoutException|Read timeout|deadline exceeded",
                        "An operation took longer than its time limit, often a slow or overloaded remote service.",
                        "Check whether the remote service is slow or overloaded at that time.",
                        "Compare the configured timeout with the normal response time.",
                        "Check the network path between the two machines."),

                rule("PORT_IN_USE", "Port already in use", Severity.HIGH, true,
                        "Address already in use|BindException",
                        "The application could not start listening because another process already uses the port.",
                        "Find which process uses the port (Linux: ss -ltnp, Windows: netstat -ano).",
                        "Check whether an older copy of the application is still running.",
                        "Change the configured port if the conflict is expected."),

                rule("CONNECTION_FAILURE", "Connection failure", Severity.HIGH, true,
                        "Connection refused|ConnectException|Connection reset|UnknownHostException|No route to host"
                                + "|Network is unreachable|Name or service not known|Broken pipe",
                        "The application could not reach another service over the network.",
                        "Check that the target service is running and listening on the expected port.",
                        "Check the host name / IP address and port in the configuration.",
                        "Check firewalls or cloud security groups between the two machines.",
                        "Test basic connectivity (for example: ping, or curl to the service URL)."),

                rule("PERMISSION_DENIED", "Permission denied", Severity.HIGH, true,
                        "Permission denied|AccessDeniedException|Access is denied|Operation not permitted|EACCES"
                                + "|403 Forbidden",
                        "The application tried to access a file or resource without the required permission.",
                        "Check which user the application runs as.",
                        "Check the owner and permissions of the file or folder (Linux: ls -l).",
                        "Grant only the minimum permission needed; avoid running the application as root/admin."),

                rule("AUTH_FAILURE", "Authentication failure", Severity.MEDIUM, true,
                        "authentication failed|Unauthorized|invalid credentials|login failed|bad credentials",
                        "A login or credential check failed.",
                        "Check that the configured credentials are current (without printing them in logs).",
                        "Check for repeated failures from the same address, which may indicate an attack.",
                        "Check whether the account is locked or expired."),

                rule("FILE_NOT_FOUND", "File not found", Severity.MEDIUM, true,
                        "FileNotFoundException|NoSuchFileException|No such file or directory|ENOENT",
                        "The application expected a file or folder that does not exist.",
                        "Check the path in the configuration and the current working directory.",
                        "Check that the file was deployed together with the application."),

                rule("NULL_POINTER", "Null pointer", Severity.HIGH, false,
                        "NullPointerException",
                        "The code used a value that was null. This is usually a programming bug or missing input.",
                        "Open the first 'at' line of the stack trace to find the exact source line.",
                        "Check which input or configuration value was missing.",
                        "Add validation for the missing value."),

                rule("CLASS_NOT_FOUND", "Missing class / library", Severity.HIGH, false,
                        "ClassNotFoundException|NoClassDefFoundError|UnsatisfiedLinkError",
                        "A required class or library was not found when the application ran.",
                        "Check that the dependency is included in the build or on the classpath.",
                        "Check that the Java version and library versions match the build."),

                rule("FATAL", "Fatal error", Severity.CRITICAL, false,
                        "\\bFATAL\\b|\\bSEVERE\\b|\\bpanic:",
                        "The log reports a fatal condition. The application or a component may have stopped.",
                        "Check whether the application process is still running.",
                        "Read the lines just before this message to find the original cause."),

                rule("GENERIC_EXCEPTION", "Other exception", Severity.MEDIUM, false,
                        // e.g. IllegalStateException, IOError, "Exception in thread"; plain "Error" is not matched
                        "\\b\\w+(Exception|Error)\\b|\\bException\\b",
                        "An exception or error class was reported that does not match a more specific rule.",
                        "Read the exception message and the first lines of the stack trace.",
                        "Search the project documentation for this exception name."),

                rule("ERROR_LEVEL", "Error message", Severity.MEDIUM, false,
                        "\\bERROR\\b",
                        "A line logged at ERROR level without a more specific known pattern.",
                        "Read the full message and the lines around it for context.",
                        "Check whether the same error repeats and when it started."),

                rule("WARNING", "Warning", Severity.LOW, false,
                        "\\bWARN(ING)?\\b",
                        "A warning: not a failure yet, but it may point to a problem that grows over time.",
                        "Check whether the warning repeats often or appears just before errors.")
        );
    }

    private static Rule rule(String id, String title, Severity severity, boolean ignoreCase, String regex,
                             String explanation, String... checks) {
        int flags = ignoreCase ? Pattern.CASE_INSENSITIVE : 0;
        return new Rule(id, title, severity, Pattern.compile(regex, flags), explanation, List.of(checks));
    }
}
