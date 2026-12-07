package me.pan_truskawka045.calculator.graph;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphSettingsTest {
    @TempDir
    Path tempDir;

    @Test
    void createsDefaultSettingsFileWhenMissing() throws Exception {
        Path settingsFile = tempDir.resolve("config").resolve("graph-settings.json");

        GraphSettings settings = GraphSettingsLoader.load(settingsFile);

        assertEquals(GraphSettings.defaults(), settings);
        assertTrue(Files.exists(settingsFile));
        assertTrue(Files.readString(settingsFile).contains("\"precision\""));
    }

    @Test
    void loadsSettingsFromJsonFile() throws Exception {
        Path settingsFile = tempDir.resolve("graph-settings.json");
        Files.writeString(settingsFile, """
            {
              "xMin": -2.0,
              "xMax": 2.0,
              "zMin": -3.0,
              "zMax": 3.0,
              "yMin": -4.0,
              "yMax": 4.0,
              "scale": 2.5,
              "precision": 12,
              "maxPrecision": 48,
              "maxTriangles": 1000,
              "maxDisplayEntities": 2000
            }
            """);

        GraphSettings settings = GraphSettingsLoader.load(settingsFile);

        assertEquals(2.5, settings.scale());
        assertEquals(12, settings.precision());
        assertEquals(48, settings.maxPrecision());
        assertEquals(2000, settings.maxDisplayEntities());
    }

    @Test
    void implicitDisplayBudgetCoversEverySliceOfTheTriangleBudget() {
        GraphSettings settings = new GraphSettings(-1, 1, -1, 1, -10, 10, 72, 96, 20_000);

        assertTrue(settings.maxDisplayEntities() >= settings.maxTriangles() * GraphRenderer.displaysPerRenderedTriangle());
    }

    @Test
    void rejectsInvalidRangesAndLimits() {
        assertThrows(IllegalArgumentException.class,
            () -> new GraphSettings(1, 1, -1, 1, -1, 1, 4, 16, 100));
        assertThrows(IllegalArgumentException.class,
            () -> new GraphSettings(-1, 1, -1, 1, -1, 1, 4, 1, 100));
        assertThrows(IllegalArgumentException.class,
            () -> new GraphSettings(-1, 1, -1, 1, -1, 1, 4, 16, 0));
    }
}
