package com.aiclops;

import com.aiclops.ai.AiClient;
import com.aiclops.ai.AiConfig;
import com.aiclops.ai.AiException;
import com.aiclops.ai.AiPromptBuilder;
import com.aiclops.ai.AiResult;
import com.aiclops.analysis.AnalysisResult;
import com.aiclops.analysis.LogAnalyzer;
import com.aiclops.analysis.LogLine;
import com.aiclops.analysis.LogLoader;
import com.aiclops.report.ReportPrinter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** AICLOPS command-line entry point. */
public final class Main {

    public static final String VERSION = "1.0.0";

    private Main() {
    }

    public static void main(String[] args) {
        int exitCode = run(args, System.in, System.out, System.err, System.getenv(), Path.of(".env"));
        System.exit(exitCode);
    }

    /** Runs the program. Returns 0 on success, 1 on an input/usage error. */
    public static int run(String[] args, InputStream in, PrintStream out, PrintStream err,
                          Map<String, String> environment, Path dotEnvFile) {
        Options options;
        try {
            options = Options.parse(args);
        } catch (IllegalArgumentException e) {
            err.println("Error: " + e.getMessage());
            err.println();
            err.print(Options.USAGE);
            return 1;
        }
        if (options.help()) {
            out.print(Options.USAGE);
            return 0;
        }
        if (options.version()) {
            out.println("AICLOPS " + VERSION + " (Java " + System.getProperty("java.version") + ")");
            return 0;
        }

        BufferedReader stdin = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        List<String> lines;
        String source;
        try {
            if (options.paste()) {
                out.println("Paste the log text, then type END on its own line and press Enter:");
                lines = LogLoader.fromReader(stdin);
                source = "pasted text";
            } else {
                if (!Files.isRegularFile(options.file())) {
                    err.println("Error: log file not found: " + options.file());
                    return 1;
                }
                lines = LogLoader.fromFile(options.file());
                source = options.file().toString();
            }
        } catch (IOException e) {
            err.println("Error: could not read the log: " + e.getMessage());
            return 1;
        }

        AnalysisResult result = new LogAnalyzer().analyze(source, lines);
        out.print(ReportPrinter.format(result, options.maxLines(), options.ai()));

        if (options.ai()) {
            runAiAnalysis(result, options, stdin, out, environment, dotEnvFile);
        }
        out.flush();
        return 0;
    }

    /** Optional AI step. Any problem here is reported, and the rule-based result above stays valid. */
    private static void runAiAnalysis(AnalysisResult result, Options options, BufferedReader stdin,
                                      PrintStream out, Map<String, String> environment, Path dotEnvFile) {
        out.println();
        out.println(ReportPrinter.section("AI-ASSISTED ANALYSIS (optional)"));

        AiConfig config;
        try {
            config = AiConfig.load(environment, dotEnvFile);
        } catch (IllegalArgumentException e) {
            out.println("AI settings problem: " + e.getMessage());
            out.println("The rule-based analysis above is complete.");
            return;
        }
        if (!config.isConfigured()) {
            out.println("AI mode is not configured (AICLOPS_AI_API_KEY is not set), so nothing was sent.");
            out.println("The rule-based analysis above is complete. See README.md > Optional AI mode.");
            return;
        }
        if (!result.hasFindings()) {
            out.println("No flagged lines, so there is nothing to send to the AI provider.");
            return;
        }

        List<LogLine> selected = AiPromptBuilder.selectLines(result);
        out.println("Provider: " + config.provider() + "   Model: " + config.model());
        out.println("Only these " + selected.size() + " flagged line(s) would be sent (secrets and e-mails masked):");
        for (LogLine line : selected) {
            out.println("  L" + line.number() + ": " + line.text());
        }

        if (!options.yes()) {
            out.print("Send these lines to the AI provider? This may use paid API credits. [y/N]: ");
            out.flush();
            String answer;
            try {
                answer = stdin.readLine();
            } catch (IOException e) {
                answer = null;
            }
            String a = answer == null ? "" : answer.strip().toLowerCase(Locale.ROOT);
            if (!a.equals("y") && !a.equals("yes")) {
                out.println();
                out.println("Cancelled. Nothing was sent.");
                return;
            }
        }

        out.println("Contacting " + config.provider() + " ...");
        try {
            AiResult ai = AiClient.create(config)
                    .explain(AiPromptBuilder.SYSTEM_PROMPT, AiPromptBuilder.buildUserPrompt(result, selected));
            if (ai.refused()) {
                out.println("The AI provider declined to answer for this input. Use the rule-based analysis above.");
                return;
            }
            out.println("[AI-GENERATED by " + ai.provider() + " / " + ai.model()
                    + " - may be wrong, verify before acting; nothing is executed]");
            out.println();
            out.println(ai.text());
            if (ai.truncated()) {
                out.println("(The answer was cut short by the token limit.)");
            }
        } catch (AiException e) {
            out.println("AI request failed: " + e.getMessage());
            out.println("The rule-based analysis above is still valid.");
        }
    }
}
