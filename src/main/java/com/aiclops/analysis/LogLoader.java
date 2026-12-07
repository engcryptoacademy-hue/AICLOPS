package com.aiclops.analysis;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Reads log text from a file or from pasted input. */
public final class LogLoader {

    /** A line containing only this word ends pasted input. */
    public static final String END_MARKER = "END";

    private LogLoader() {
    }

    public static List<String> fromFile(Path file) throws IOException {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            // Not valid UTF-8 (e.g. an old Windows log): fall back to a byte-safe charset.
            return Files.readAllLines(file, StandardCharsets.ISO_8859_1);
        }
    }

    /** Reads lines until end of input or a line containing only END. */
    public static List<String> fromReader(BufferedReader reader) throws IOException {
        List<String> lines = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.strip().equals(END_MARKER)) {
                break;
            }
            lines.add(line);
        }
        return lines;
    }
}
