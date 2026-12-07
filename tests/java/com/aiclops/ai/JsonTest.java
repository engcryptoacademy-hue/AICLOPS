package com.aiclops.ai;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonTest {

    @Test
    void quoteAndParseRoundTrip() {
        String text = "line \"one\"\n\ttab \\ back \u0001 é";
        assertEquals(text, Json.parse(Json.quote(text)));
    }

    @Test
    void parsesNestedStructures() {
        Object v = Json.parse("{\"a\": [1, 2.5, true, null, {\"b\": \"c\\u0041\"}], \"e\": {}}");
        Map<String, Object> m = Json.asObject(v);
        List<Object> a = Json.asList(m.get("a"));
        assertEquals(1L, a.get(0));
        assertEquals(2.5, a.get(1));
        assertEquals(true, a.get(2));
        assertNull(a.get(3));
        assertEquals("cA", Json.asObject(a.get(4)).get("b"));
    }

    @Test
    void rejectsInvalidJson() {
        assertThrows(IllegalArgumentException.class, () -> Json.parse("{\"a\": }"));
        assertThrows(IllegalArgumentException.class, () -> Json.parse("[1, 2"));
    }
}
