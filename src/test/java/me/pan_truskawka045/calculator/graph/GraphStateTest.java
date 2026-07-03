package me.pan_truskawka045.calculator.graph;

import me.pan_truskawka045.calculator.math.EquationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GraphStateTest {
    @TempDir
    Path tempDir;

    @Test
    void badEquationDoesNotOverwriteLastValidState() {
        GraphState state = new GraphState("x + z", 16);

        assertThrows(EquationException.class, () -> state.update("sin(x, z)", 32));

        assertEquals("x + z", state.equation());
        assertEquals(16, state.precision());
    }

    @Test
    void persistsEquationAndPrecision() throws Exception {
        Path file = tempDir.resolve("graph-state.json");
        GraphState state = new GraphState("sin(x)", 24, GraphColor.PURPLE);
        state.save(file);

        GraphState loaded = GraphState.load(file, "x", 8);

        assertEquals("sin(x)", loaded.equation());
        assertEquals(24, loaded.precision());
        assertEquals(GraphColor.PURPLE, loaded.graphColor());
    }

    @Test
    void loadsEscapedEquationString() throws Exception {
        Path file = tempDir.resolve("graph-state.json");
        Files.writeString(file, """
            {
              "equation": "x \\u002b z",
              "precision": 12,
              "color": "%s"
            }
            """.formatted(GraphColor.ORANGE.hex()));

        GraphState loaded = GraphState.load(file, "x", 8);

        assertEquals("x + z", loaded.equation());
        assertEquals(12, loaded.precision());
        assertEquals(GraphColor.ORANGE, loaded.graphColor());
    }

    @Test
    void badStoredColorFallsBackWithoutLosingEquation() throws Exception {
        Path file = tempDir.resolve("graph-state.json");
        Files.writeString(file, """
            {
              "equation": "x + z",
              "precision": 12,
              "color": "#123456"
            }
            """);

        GraphState loaded = GraphState.load(file, "x", 8);

        assertEquals("x + z", loaded.equation());
        assertEquals(12, loaded.precision());
        assertEquals(GraphColor.defaultColor(), loaded.graphColor());
    }


    @Test
    void saveSupportsPathWithoutParentDirectory() throws Exception {
        Path cwd = Path.of("").toAbsolutePath();
        Path file = cwd.resolve("graph-state-parentless-test.json");
        try {
            GraphState state = new GraphState("x + z", 16);

            state.save(Path.of("graph-state-parentless-test.json"));

            assertEquals("x + z", GraphState.load(file, "x", 8).equation());
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
