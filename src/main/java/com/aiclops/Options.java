package com.aiclops;

import java.nio.file.Path;

/** Command-line options. */
public record Options(Path file, boolean paste, boolean ai, boolean yes, int maxLines,
                      boolean help, boolean version) {

    public static final int DEFAULT_MAX_LINES = 5;

    public static final String USAGE = """
            Usage:
              java -jar aiclops.jar [options] <log-file>
              java -jar aiclops.jar [options] --paste

            Options:
              --paste          Read pasted log text. Finish with a line containing only END
                               (or Ctrl+Z then Enter on Windows, Ctrl+D on Linux).
              --ai             Optional: also ask an AI provider to explain the flagged lines.
                               Needs AICLOPS_AI_API_KEY; shows what will be sent and asks first.
              --yes            With --ai: do not ask for confirmation before sending.
              --max-lines N    Example lines shown per issue (default 5).
              --help           Show this help.
              --version        Show the version.

            Examples:
              java -jar target/aiclops.jar samples/app-errors.log
              java -jar target/aiclops.jar --paste
            """;

    public static Options parse(String[] args) {
        Path file = null;
        boolean paste = false;
        boolean ai = false;
        boolean yes = false;
        boolean help = false;
        boolean version = false;
        int maxLines = DEFAULT_MAX_LINES;

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--paste", "-" -> paste = true;
                case "--ai" -> ai = true;
                case "--yes", "-y" -> yes = true;
                case "--help", "-h" -> help = true;
                case "--version", "-v" -> version = true;
                case "--max-lines" -> {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("--max-lines needs a number");
                    }
                    try {
                        maxLines = Integer.parseInt(args[++i]);
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("--max-lines needs a number");
                    }
                    if (maxLines < 1) {
                        throw new IllegalArgumentException("--max-lines must be at least 1");
                    }
                }
                default -> {
                    if (arg.startsWith("-")) {
                        throw new IllegalArgumentException("Unknown option: " + arg);
                    }
                    if (file != null) {
                        throw new IllegalArgumentException("Only one log file can be analysed at a time");
                    }
                    file = Path.of(arg);
                }
            }
        }

        if (!help && !version) {
            if (file == null && !paste) {
                throw new IllegalArgumentException("Give a log file or use --paste");
            }
            if (file != null && paste) {
                throw new IllegalArgumentException("Use either a log file or --paste, not both");
            }
        }
        return new Options(file, paste, ai, yes, maxLines, help, version);
    }
}
