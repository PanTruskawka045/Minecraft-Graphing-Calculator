package me.pan_truskawka045.calculator.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import me.pan_truskawka045.calculator.chat.CommandResult;
import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.entity.TextDisplayEntity;
import me.pan_truskawka045.calculator.graph.GraphColor;
import me.pan_truskawka045.calculator.graph.GraphRenderer;
import me.pan_truskawka045.calculator.math.EquationParser;
import me.pan_truskawka045.calculator.network.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.VarIntCodec;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphRuntimeTest {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @TempDir
    Path tempDir;

    @Test
    void initializesSharedSceneAndPersistsState() throws Exception {
        Path stateFile = tempDir.resolve("graph-state.json");
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), stateFile);

        runtime.initializeScene();

        assertFalse(runtime.state().axisEntityIds().isEmpty());
        assertFalse(runtime.state().surfaceEntityIds().isEmpty());
        assertEquals(runtime.currentSceneEntities().size() * 2, runtime.currentScenePackets().size());

        runtime.renderEquation("x + z", 8);

        assertTrue(Files.exists(stateFile));
        String json = Files.readString(stateFile);
        PersistedState persisted = OBJECT_MAPPER.readValue(json, PersistedState.class);
        assertEquals("x + z", persisted.equation());
        assertEquals(8, persisted.precision());
        assertEquals(GraphColor.defaultColor().hex(), persisted.color());
    }

    @Test
    void clearCommandRemovesSurfaceEntitiesButKeepsAxes() {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.initializeScene();
        int axisCount = runtime.state().axisEntityIds().size();

        CommandResult result = runtime.handleCommand("/graph clear");

        assertTrue(result.clearSurface());
        assertEquals(axisCount, runtime.state().axisEntityIds().size());
        assertEquals(0, runtime.state().surfaceEntityIds().size());
        assertEquals(axisCount, runtime.tracker().entities().size());
        List<ByteBuf> packets = runtime.drainSceneUpdatePackets();
        assertEquals(1, packets.size());
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_REMOVE_ENTITIES, VarIntCodec.read(packets.getFirst()));
    }

    @Test
    void resetCommandRebuildsDefaultSurface() {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.initializeScene();
        runtime.handleCommand("/graph clear");

        runtime.handleCommand("/graph reset");

        assertEquals(ServerConfig.defaults().getDefaultEquation(), runtime.state().equation());
        assertEquals(ServerConfig.defaults().getDefaultPrecision(), runtime.state().precision());
        assertFalse(runtime.state().surfaceEntityIds().isEmpty());
    }

    @Test
    void resetCommandPersistsDefaultEquationAndPrecision() {
        Path stateFile = tempDir.resolve("graph-state.json");
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), stateFile);
        runtime.initializeScene();
        runtime.renderEquation("x + z", 8);

        runtime.handleCommand("/graph reset");

        GraphRuntime loaded = new GraphRuntime(ServerConfig.defaults(), stateFile);
        assertEquals(ServerConfig.defaults().getDefaultEquation(), loaded.state().equation());
        assertEquals(ServerConfig.defaults().getDefaultPrecision(), loaded.state().precision());
        runtime.close();
        loaded.close();
    }

    @Test
    void renderEquationAsyncRunsOnWorkerAndUpdatesState() throws Exception {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.initializeScene();
        String testThread = Thread.currentThread().getName();

        String renderThread = runtime.renderEquationAsync("x^2 + z^2", 6)
            .thenApply(mesh -> Thread.currentThread().getName() + ":" + mesh.triangles().size())
            .get(5, TimeUnit.SECONDS);

        assertFalse(renderThread.startsWith(testThread + ":"));
        assertEquals("x^2 + z^2", runtime.state().equation());
        assertEquals(6, runtime.state().precision());
        runtime.close();
    }

    @Test
    void currentDialogUsesPreviousEquationAndPrecision() {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.renderEquation("x + z", 10);

        var dialog = runtime.currentEquationDialog();

        assertEquals("x + z", dialog.equationInitialValue());
        assertEquals(10, dialog.precisionInitialValue());
        assertEquals(GraphColor.defaultColor().id(), dialog.colorInitialValue());
    }

    @Test
    void dialogSubmitUpdatesGraphButInvalidSubmitKeepsPreviousGraph() {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.initializeScene();
        runtime.handleDialogPayload(Map.of("action", "graph_submit", "equation", "x + z", "precision", "10"));
        int oldSurfaceCount = runtime.state().surfaceEntityIds().size();

        CommandResult invalid = runtime.handleDialogPayload(Map.of("action", "graph_submit", "equation", "sin(x, z)", "precision", "12"));

        assertTrue(invalid.openDialog());
        assertEquals("x + z", runtime.state().equation());
        assertEquals(10, runtime.state().precision());
        assertEquals(oldSurfaceCount, runtime.state().surfaceEntityIds().size());
    }

    @Test
    void dialogSubmitUpdatesGraphColor() {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.initializeScene();

        CommandResult result = runtime.handleDialogPayload(Map.of(
            "action", "graph_submit",
            "equation", "x + z",
            "precision", "10",
            "color", "red"
        ));

        assertTrue(result.sceneChanged());
        assertEquals(GraphColor.RED, runtime.state().graphColor());
        TextDisplayEntity surfaceDisplay = runtime.tracker().entities().stream()
            .filter(entity -> runtime.state().surfaceEntityIds().contains(entity.entityId()))
            .filter(TextDisplayEntity.class::isInstance)
            .map(TextDisplayEntity.class::cast)
            .findFirst()
            .orElseThrow();
        int rgb = surfaceDisplay.backgroundArgb() & 0xFFFFFF;
        assertTrue(((rgb >> 16) & 0xFF) > ((rgb >> 8) & 0xFF));
        assertTrue(((rgb >> 16) & 0xFF) > (rgb & 0xFF));
    }

    @Test
    void malformedDialogPayloadReopensDialogWithoutChangingGraph() {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.initializeScene();
        runtime.handleDialogPayload(Map.of("action", "graph_submit", "equation", "x + z", "precision", "10"));
        int oldSurfaceCount = runtime.state().surfaceEntityIds().size();
        runtime.drainSceneUpdatePackets();

        CommandResult result = runtime.handleDialogPayload(Map.of("action", "unexpected_action"));

        assertTrue(result.openDialog());
        assertTrue(result.message().contains("Unsupported dialog action"));
        assertEquals("x + z", runtime.state().equation());
        assertEquals(10, runtime.state().precision());
        assertEquals(oldSurfaceCount, runtime.state().surfaceEntityIds().size());
        assertTrue(runtime.drainSceneUpdatePackets().isEmpty());
    }

    @Test
    void dialogSubmitWarnsWhenPrecisionIsLimited() {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.initializeScene();

        CommandResult result = runtime.handleDialogPayload(Map.of("action", "graph_submit", "equation", "x + z", "precision", "999"));

        assertTrue(result.sceneChanged());
        assertEquals(ServerConfig.defaults().getMaxPrecision(), runtime.state().precision());
        assertTrue(result.message().contains("requested 999"));
        assertTrue(result.message().contains("limited to " + ServerConfig.defaults().getMaxPrecision()));
    }

    @Test
    void dialogCancelDoesNotChangeGraph() {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.renderEquation("x + z", 10);

        CommandResult result = runtime.handleDialogPayload(Map.of("action", "graph_cancel"));

        assertFalse(result.openDialog());
        assertEquals("x + z", runtime.state().equation());
        assertEquals(10, runtime.state().precision());
    }

    @Test
    void graphSetCommandRendersEquationFallback() {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.initializeScene();

        CommandResult result = runtime.handleCommand("/graph set 9 x + z");

        assertFalse(result.openDialog());
        assertEquals("x + z", runtime.state().equation());
        assertEquals(9, runtime.state().precision());
        List<ByteBuf> packets = runtime.drainSceneUpdatePackets();
        assertFalse(packets.isEmpty());
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_REMOVE_ENTITIES, VarIntCodec.read(packets.getFirst()));
    }

    @Test
    void badGraphSetCommandReturnsFeedbackWithoutChangingGraph() {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.initializeScene();
        runtime.handleCommand("/graph set 8 x + z");
        int oldSurfaceCount = runtime.state().surfaceEntityIds().size();
        runtime.drainSceneUpdatePackets();

        CommandResult result = runtime.handleCommand("/graph set high x + z");

        assertFalse(result.handled());
        assertEquals("Precision must be an integer", result.message());
        assertEquals("x + z", runtime.state().equation());
        assertEquals(8, runtime.state().precision());
        assertEquals(oldSurfaceCount, runtime.state().surfaceEntityIds().size());
        assertTrue(runtime.drainSceneUpdatePackets().isEmpty());
    }

    @Test
    void infoCommandReportsConfiguredRanges() {
        ServerConfig config = new ServerConfig("127.0.0.1", 25565, 4, 4, "graph_world",
            "sin(x) * cos(z)", -2.0, 3.0, -4.0, 5.0, -6.0, 7.0, 1.0, 12, 96, 20_000, 60_000, 2_000, false);
        GraphRuntime runtime = new GraphRuntime(config, tempDir.resolve("graph-state.json"));

        CommandResult result = runtime.handleCommand("/graph info");

        assertEquals("Equation: sin(x) * cos(z), precision: 12, xRange: [-2.0, 3.0], zRange: [-4.0, 5.0], yRange: [-6.0, 7.0]",
            result.message());
    }

    @Test
    void graphSetCommandWarnsWhenPrecisionIsLimited() {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.initializeScene();

        CommandResult result = runtime.handleCommand("/graph set 999 x + z");

        assertTrue(result.sceneChanged());
        assertEquals(ServerConfig.defaults().getMaxPrecision(), runtime.state().precision());
        assertTrue(result.message().contains("requested 999"));
        assertTrue(result.message().contains("limited to " + ServerConfig.defaults().getMaxPrecision()));
    }

    @Test
    void overlongGraphSetCommandKeepsPreviousGraph() {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.initializeScene();
        runtime.handleCommand("/graph set 8 x + z");
        int oldSurfaceCount = runtime.state().surfaceEntityIds().size();
        runtime.drainSceneUpdatePackets();

        CommandResult result = runtime.handleCommand("/graph set 8 " + "x".repeat(EquationParser.MAX_EXPRESSION_LENGTH + 1));

        assertTrue(result.openDialog());
        assertEquals("x + z", runtime.state().equation());
        assertEquals(8, runtime.state().precision());
        assertEquals(oldSurfaceCount, runtime.state().surfaceEntityIds().size());
        assertTrue(runtime.drainSceneUpdatePackets().isEmpty());
    }

    @Test
    void debugTriangleCommandReplacesSurfaceWithSingleTriangleSlices() {
        GraphRuntime runtime = new GraphRuntime(ServerConfig.defaults(), tempDir.resolve("graph-state.json"));
        runtime.initializeScene();
        runtime.drainSceneUpdatePackets();

        CommandResult result = runtime.handleCommand("/graph debug triangle");

        assertTrue(result.sceneChanged());
        assertEquals("Debug triangle rendered", result.message());
        assertEquals(GraphRenderer.displaysPerRenderedTriangle(), runtime.state().surfaceEntityIds().size());
        List<ByteBuf> packets = runtime.drainSceneUpdatePackets();
        assertFalse(packets.isEmpty());
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_REMOVE_ENTITIES, VarIntCodec.read(packets.getFirst()));
    }

    @Test
    void renderTimeoutKeepsPreviousGraphAndQueuesNoSceneUpdate() {
        ServerConfig timeoutConfig = new ServerConfig("127.0.0.1", 25565, 4, 4, "graph_world",
            "sin(x) * cos(z)", -10, 10, -10, 10, -10, 10, 1.0, 32, 512, 20_000, 60_000, 1, false);
        GraphRuntime runtime = new GraphRuntime(timeoutConfig, tempDir.resolve("graph-state.json"));
        runtime.initializeScene();
        runtime.renderEquation("x + z", 8);
        int oldSurfaceCount = runtime.state().surfaceEntityIds().size();
        runtime.drainSceneUpdatePackets();

        CommandResult result = runtime.handleCommand("/graph set 512 x + z");

        assertTrue(result.openDialog());
        assertTrue(result.message().contains("timed out"));
        assertEquals("x + z", runtime.state().equation());
        assertEquals(8, runtime.state().precision());
        assertEquals(oldSurfaceCount, runtime.state().surfaceEntityIds().size());
        assertTrue(runtime.drainSceneUpdatePackets().isEmpty());
        runtime.close();
    }

    private record PersistedState(String equation, int precision, String color) {
    }
}
