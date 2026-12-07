package com.aiclops.ai;

import com.aiclops.analysis.AnalysisResult;
import com.aiclops.analysis.LogAnalyzer;
import com.aiclops.analysis.LogLine;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiPromptBuilderTest {

    @Test
    void onlyFlaggedLinesAreSelectedAndSecretsMasked() {
        AnalysisResult r = new LogAnalyzer().analyze("t", List.of(
                "INFO user profile loaded for alice@example.com",
                "ERROR Authentication failed password=Secret123",
                "INFO done"));
        List<LogLine> selected = AiPromptBuilder.selectLines(r);
        assertEquals(1, selected.size());
        assertEquals(2, selected.get(0).number());
        assertFalse(selected.get(0).text().contains("Secret123"));

        String prompt = AiPromptBuilder.buildUserPrompt(r, selected);
        assertFalse(prompt.contains("alice@example.com"), "unflagged lines must not be sent");
        assertTrue(prompt.contains("Authentication failure"));
    }

    @Test
    void numberOfLinesIsLimited() {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            lines.add("ERROR failure number " + i);
        }
        AnalysisResult r = new LogAnalyzer().analyze("t", lines);
        assertEquals(AiPromptBuilder.MAX_LINES_PER_FINDING, AiPromptBuilder.selectLines(r).size());
    }

    @Test
    void longLinesAreShortened() {
        String longLine = "ERROR " + "x".repeat(1000);
        AnalysisResult r = new LogAnalyzer().analyze("t", List.of(longLine));
        String sent = AiPromptBuilder.selectLines(r).get(0).text();
        assertEquals(AiPromptBuilder.MAX_LINE_CHARS + 3, sent.length());
    }
}
