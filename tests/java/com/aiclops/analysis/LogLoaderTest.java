package com.aiclops.analysis;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LogLoaderTest {

    @Test
    void pastedInputStopsAtEndMarker() throws IOException {
        BufferedReader in = new BufferedReader(new StringReader("line one\nERROR two\nEND\nnot read\n"));
        assertEquals(List.of("line one", "ERROR two"), LogLoader.fromReader(in));
    }

    @Test
    void pastedInputStopsAtEndOfStream() throws IOException {
        BufferedReader in = new BufferedReader(new StringReader("a\nb"));
        assertEquals(List.of("a", "b"), LogLoader.fromReader(in));
    }

    @Test
    void readsUtf8File(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("x.log");
        Files.writeString(file, "INFO ok\r\nERROR failed\r\n", StandardCharsets.UTF_8);
        assertEquals(List.of("INFO ok", "ERROR failed"), LogLoader.fromFile(file));
    }

    @Test
    void readsNonUtf8FileWithoutCrashing(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("latin1.log");
        Files.write(file, new byte[]{'E', 'R', 'R', 'O', 'R', ' ', (byte) 0xE9, '\n'});
        assertEquals(1, LogLoader.fromFile(file).size());
    }
}
