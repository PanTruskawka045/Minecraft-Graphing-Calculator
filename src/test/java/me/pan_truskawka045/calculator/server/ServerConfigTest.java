package me.pan_truskawka045.calculator.server;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import me.pan_truskawka045.calculator.graph.GraphRenderer;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServerConfigTest {
    @TempDir
    Path tempDir;

    @Test
    void createsDefaultConfigFileWhenMissing() throws Exception {
        Path configFile = tempDir.resolve("config").resolve("server.json");

        ServerConfig config = ServerConfig.load(configFile);

        assertEquals("0.0.0.0", config.getHost());
        assertEquals(25565, config.getPort());
        assertEquals("sin(x) * cos(z)", config.getDefaultEquation());
        int maxGridTriangles = 2 * (config.getMaxPrecision() - 1) * (config.getMaxPrecision() - 1);
        assertTrue(config.getMaxDisplayEntities() >= maxGridTriangles * GraphRenderer.displaysPerRenderedTriangle());
        assertTrue(Files.exists(configFile));
        String json = Files.readString(configFile);
        assertFalse(json.contains("protocolVersion"));
        assertFalse(json.contains("minecraftVersion"));
        assertEquals(32, ServerConfig.load(configFile).getDefaultPrecision());
    }

    @Test
    void loadsRenderTimeoutMillisFromConfigFile() throws Exception {
        Path configFile = tempDir.resolve("server.json");
        Files.writeString(configFile, """
            {
              "renderTimeoutMillis": 1234,
              "scale": 2.5
            }
            """);

        ServerConfig config = ServerConfig.load(configFile);

        assertEquals(1234, config.getRenderTimeoutMillis());
        assertEquals(2.5, config.getScale());
    }

    @Test
    void loadsJsonEscapesAndExponentNumbersFromConfigFile() throws Exception {
        Path configFile = tempDir.resolve("server.json");
        Files.writeString(configFile, """
            {
              "worldName": "graph\\u005fworld",
              "scale": 1.5e1
            }
            """);

        ServerConfig config = ServerConfig.load(configFile);

        assertEquals("graph_world", config.getWorldName());
        assertEquals(15.0, config.getScale());
    }

    @Test
    void rejectsInvalidConfigFileValues() throws Exception {
        Path configFile = tempDir.resolve("server.json");
        Files.writeString(configFile, """
            {
              "port": 70000
            }
            """);

        assertThrows(IllegalArgumentException.class, () -> ServerConfig.load(configFile));
    }

    @Test
    void rejectsInvalidDefaultEquation() throws Exception {
        Path configFile = tempDir.resolve("server.json");
        Files.writeString(configFile, """
            {
              "defaultEquation": "sin(x, z)"
            }
            """);

        assertThrows(IllegalArgumentException.class, () -> ServerConfig.load(configFile));
    }

    @Test
    void manualValidateRejectsInvalidValues() {
        ServerConfig config = new ServerConfig("127.0.0.1", -1, 4, 4, "graph_world",
            "sin(x) * cos(z)", -10, 10, -10, 10, -10, 10, 1.0, 32, 96, 20_000, 60_000, 2_000, false);

        assertThrows(IllegalArgumentException.class, config::validate);
    }
}
