package me.pan_truskawka045.calculator.dialog;

import me.pan_truskawka045.calculator.graph.GraphColor;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DialogResponseParserTest {
    @Test
    void parsesSubmitPayload() {
        DialogResponse response = DialogResponseParser.parse(Map.of(
            "action", "graph_submit",
            "equation", "sin(x)",
            "precision", "16",
            "color", "red"
        ));

        DialogResponse.Submit submit = assertInstanceOf(DialogResponse.Submit.class, response);
        assertEquals("sin(x)", submit.equation());
        assertEquals(16, submit.precision());
        assertEquals(GraphColor.RED, submit.color());
    }

    @Test
    void parsesCancelPayload() {
        assertInstanceOf(DialogResponse.Cancel.class, DialogResponseParser.parse(Map.of("action", "graph_cancel")));
    }

    @Test
    void rejectsBadPrecision() {
        assertThrows(IllegalArgumentException.class, () -> DialogResponseParser.parse(Map.of(
            "action", "graph_submit",
            "equation", "x",
            "precision", "high"
        )));
    }

    @Test
    void rejectsUnsupportedColor() {
        assertThrows(IllegalArgumentException.class, () -> DialogResponseParser.parse(Map.of(
            "action", "graph_submit",
            "equation", "x",
            "precision", "16",
            "color", "unknown"
        )));
    }
}
