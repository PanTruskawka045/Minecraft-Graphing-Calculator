package me.pan_truskawka045.calculator.server;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.chat.CommandDispatcher;
import me.pan_truskawka045.calculator.chat.CommandResult;
import me.pan_truskawka045.calculator.dialog.DialogResponse;
import me.pan_truskawka045.calculator.dialog.DialogResponseParser;
import me.pan_truskawka045.calculator.dialog.DialogService;
import me.pan_truskawka045.calculator.dialog.EquationDialog;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.entity.EntityIdAllocator;
import me.pan_truskawka045.calculator.entity.EntityTracker;
import me.pan_truskawka045.calculator.graph.*;
import me.pan_truskawka045.calculator.math.EquationException;
import me.pan_truskawka045.calculator.network.Player;
import me.pan_truskawka045.calculator.network.ScenePacketBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public final class GraphRuntime implements AutoCloseable {
    private static final Logger LOGGER = LoggerFactory.getLogger(GraphRuntime.class);

    private final ServerConfig config;
    private final Path statePath;
    private final GraphSettings settings;
    private final GraphState state;
    private final EntityTracker tracker;
    private final GraphRenderer renderer;
    private final CommandDispatcher commandDispatcher;
    private final DialogService dialogService;
    private final ScenePacketBuilder scenePacketBuilder = new ScenePacketBuilder();
    private final ExecutorService renderExecutor;
    private final AtomicBoolean closed = new AtomicBoolean();
    private final CopyOnWriteArrayList<Player> players = new CopyOnWriteArrayList<>();
    private final SceneUpdateQueue sceneUpdateQueue = new SceneUpdateQueue();

    public GraphRuntime(ServerConfig config) {
        this(config, Path.of("data/graph-state.json"));
    }

    public GraphRuntime(ServerConfig config, Path statePath) {
        this(config, statePath, settingsFromConfig(config));
    }

    public GraphRuntime(ServerConfig config, GraphSettings settings) {
        this(config, Path.of("data/graph-state.json"), settings);
    }

    public GraphRuntime(ServerConfig config, Path statePath, GraphSettings settings) {
        this.config = config;
        this.statePath = statePath;
        this.settings = settings;
        this.state = GraphState.load(statePath, config.getDefaultEquation(), settings.precision());
        this.tracker = new EntityTracker();
        this.renderer = new GraphRenderer(new EntityIdAllocator(), tracker);
        this.commandDispatcher = new CommandDispatcher(state, config.getDefaultEquation(), settings.precision(),
                settings.xMin(), settings.xMax(), settings.zMin(), settings.zMax(), settings.yMin(), settings.yMax());
        this.dialogService = new DialogService(config, state);
        this.renderExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread thread = new Thread(r, "graph-renderer");
            thread.setDaemon(true);
            return thread;
        });
    }

    public synchronized void initializeScene() {
        if (state.axisEntityIds().isEmpty()) {
            renderer.renderAxes(state, settings);
        }
        if (state.surfaceEntityIds().isEmpty()) {
            try {
                GraphMesh mesh = renderer.renderEquation(state, state.equation(), withPrecision(state.precision()));
                logRenderStats("Initialized graph scene", state.equation(), state.precision(), mesh);
            } catch (EquationException e) {
                LOGGER.warn("Stored equation is invalid, falling back to default: {}", e.getMessage());
                GraphMesh mesh = renderer.renderEquation(state, config.getDefaultEquation(), settings);
                logRenderStats("Initialized fallback graph scene", state.equation(), state.precision(), mesh);
            }
        }
    }

    public synchronized CommandResult handleCommand(String rawCommand) {
        CommandResult result;
        try {
            result = commandDispatcher.dispatch(rawCommand);
        } catch (RuntimeException e) {
            return CommandResult.message("Command failed: " + e.getMessage());
        }
        if (!result.handled()) {
            return result;
        }
        if (result.openDialog()) {
            EquationDialog dialog = currentEquationDialog();
            return CommandResult.dialog("Opening graph dialog: " + dialog.equationInitialValue() + " @ " + dialog.precisionInitialValue());
        }
        if (result.clearSurface()) {
            List<Integer> removedIds = state.surfaceEntityIds();
            renderer.clearSurface(state);
            queueSceneUpdate(removedIds, List.of());
        } else if (result.resetGraph()) {
            try {
                renderEquationAndQueueUpdateWithTimeout(result.equation(), result.precision());
                return CommandResult.sceneChanged(result.message());
            } catch (RuntimeException e) {
                return CommandResult.dialog("Reset failed: " + e.getMessage());
            }
        } else if (result.equation() != null) {
            try {
                renderEquationAndQueueUpdateWithTimeout(result.equation(), result.precision());
                return CommandResult.sceneChanged(renderedMessage(state.equation(), result.precision()));
            } catch (RuntimeException e) {
                return CommandResult.dialog("Invalid equation: " + e.getMessage());
            }
        } else if (isDebugTriangleCommand(rawCommand)) {
            List<Integer> removedIds = state.surfaceEntityIds();
            List<Entity> displays = renderer.renderDebugTriangle(state, settings);
            LOGGER.info("Rendered debug triangle: displayEntities={}", displays.size());
            queueSceneUpdate(removedIds, state.surfaceEntityIds());
            return CommandResult.sceneChanged("Debug triangle rendered");
        }
        persistQuietly();
        return result;
    }

    public synchronized EquationDialog currentEquationDialog() {
        return dialogService.equationDialog();
    }

    public synchronized CommandResult handleDialogPayload(java.util.Map<String, String> payload) {
        try {
            DialogResponse response = DialogResponseParser.parse(payload);
            if (response instanceof DialogResponse.Cancel) {
                return CommandResult.message("Graph update cancelled");
            }
            DialogResponse.Submit submit = (DialogResponse.Submit) response;
            renderEquationAndQueueUpdateWithTimeout(submit.equation(), submit.precision(), submit.color());
            return CommandResult.sceneChanged(renderedMessage(submit.equation(), submit.precision()));
        } catch (RuntimeException e) {
            return CommandResult.dialog("Invalid dialog response: " + e.getMessage());
        }
    }

    public synchronized GraphMesh renderEquation(String expression, int precision) {
        GraphMesh mesh = renderer.renderEquation(state, expression, withPrecision(precision));
        logRenderStats("Rendered graph scene", state.equation(), state.precision(), mesh);
        persistQuietly();
        return mesh;
    }

    public synchronized List<ByteBuf> drainSceneUpdatePackets() {
        SceneUpdate update = drainSceneUpdate();
        List<ByteBuf> packets = new ArrayList<>();
        if (!update.removedEntityIds().isEmpty()) {
            packets.add(scenePacketBuilder.removePacket(update.removedEntityIds()));
        }
        packets.addAll(scenePacketBuilder.spawnPackets(update.addedEntities()));
        return packets;
    }

    public synchronized SceneUpdate drainSceneUpdate() {
        return sceneUpdateQueue.drain();
    }

    public CompletableFuture<GraphMesh> renderEquationAsync(String expression, int precision) {
        return CompletableFuture.supplyAsync(() -> renderEquation(expression, precision), renderExecutor);
    }

    public synchronized List<Entity> currentSceneEntities() {
        return renderer.rerenderForPlayer(state);
    }

    public synchronized List<ByteBuf> currentScenePackets() {
        return scenePacketBuilder.spawnPackets(currentSceneEntities());
    }

    public int playerJoined(Player player) {
        if (players.addIfAbsent(player)) {
            return players.size();
        }
        return players.size();
    }

    public int playerLeft(Player player) {
        players.remove(player);
        return players.size();
    }

    public int onlinePlayerCount() {
        return players.size();
    }

    public List<Player> players() {
        return List.copyOf(players);
    }

    public void broadcastPlayerJoined(Player joined, List<Player> existingPlayers) {
        for (Player existing : existingPlayers) {
            joined.showPlayer(existing);
            existing.showPlayer(joined);
        }
        broadcastColoredMessage(joined.name() + " joined the server", 0x57E389);
    }

    public void broadcastPlayerLeft(Player left) {
        for (Player player : players) {
            player.hidePlayer(left);
        }
        broadcastColoredMessage(left.name() + " left the server", 0xFF7B72);
    }

    public void broadcastPlayerMoved(Player moved, boolean onGround) {
        for (Player player : players) {
            player.syncPlayerPosition(moved, onGround);
        }
    }

    public void broadcastPlayerAnimation(Player animated, int action) {
        for (Player player : players) {
            player.syncPlayerAnimation(animated, action);
        }
    }

    public void broadcastGraphChanged(Player actor, SceneUpdate update, String detail) {
        String message = actor.name() + " changed the graph";
        if (detail != null && !detail.isBlank()) {
            message += ": " + detail;
        }
        for (Player player : players) {
            player.sendColoredMessage(message, 0x33D17A);
            if (update.isEmpty()) {
                player.refreshCurrentScene();
            } else {
                player.refreshScene(update);
            }
        }
    }

    private void broadcastColoredMessage(String message, int rgb) {
        for (Player player : players) {
            player.sendColoredMessage(message, rgb);
        }
    }

    public boolean isClosed() {
        return closed.get();
    }

    private GraphMesh renderEquationAndQueueUpdateWithTimeout(String expression, int precision) {
        return renderEquationAndQueueUpdateWithTimeout(expression, precision, state.graphColor());
    }

    private GraphMesh renderEquationAndQueueUpdateWithTimeout(String expression, int precision, GraphColor color) {
        List<Integer> removedIds = state.surfaceEntityIds();
        Future<RenderedGraph> future = renderExecutor.submit(() -> renderDetached(expression, precision, color));
        try {
            RenderedGraph rendered = future.get(config.getRenderTimeoutMillis(), TimeUnit.MILLISECONDS);
            commitRenderedGraph(rendered);
            GraphMesh mesh = rendered.mesh();
            logRenderStats("Rendered graph scene", state.equation(), state.precision(), mesh);
            queueSceneUpdate(removedIds, state.surfaceEntityIds());
            return mesh;
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new IllegalStateException("Rendering timed out after " + config.getRenderTimeoutMillis() + " ms", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Rendering interrupted", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException("Rendering failed", cause);
        }
    }

    private RenderedGraph renderDetached(String expression, int precision, GraphColor color) {
        GraphState detachedState = new GraphState(state.equation(), state.precision(), state.graphColor());
        EntityTracker detachedTracker = new EntityTracker();
        GraphRenderer detachedRenderer = new GraphRenderer(new EntityIdAllocator(), detachedTracker);
        GraphMesh mesh = detachedRenderer.renderEquation(detachedState, expression, withPrecision(precision), color);
        return new RenderedGraph(
                detachedState.equation(),
                detachedState.precision(),
                detachedState.graphColor(),
                mesh,
                detachedTracker.entities().stream().toList()
        );
    }

    private void commitRenderedGraph(RenderedGraph rendered) {
        tracker.replaceSurface(rendered.surfaceEntities(), state.surfaceEntityIds());
        state.update(rendered.equation(), rendered.precision(), rendered.color());
        state.replaceSurfaceEntityIds(rendered.surfaceEntities().stream().map(Entity::entityId).toList());
        persistQuietly();
    }

    private void queueSceneUpdate(List<Integer> removedIds, List<Integer> addedIds) {
        sceneUpdateQueue.queue(removedIds, addedIds, tracker.entities());
    }

    public GraphState state() {
        return state;
    }

    public EntityTracker tracker() {
        return tracker;
    }

    private GraphSettings withPrecision(int precision) {
        return new GraphSettings(settings.xMin(), settings.xMax(), settings.zMin(), settings.zMax(), settings.yMin(), settings.yMax(),
                settings.scale(), precision, settings.maxPrecision(), settings.maxTriangles(), settings.maxDisplayEntities());
    }

    private static GraphSettings settingsFromConfig(ServerConfig config) {
        return new GraphSettings(config.getXMin(), config.getXMax(), config.getZMin(), config.getZMax(), config.getYMin(), config.getYMax(),
                config.getScale(), config.getDefaultPrecision(), config.getMaxPrecision(), config.getMaxTriangles(), config.getMaxDisplayEntities());
    }

    private static boolean isDebugTriangleCommand(String rawCommand) {
        String command = rawCommand.startsWith("/") ? rawCommand.substring(1) : rawCommand;
        return command.trim().equalsIgnoreCase("graph debug triangle");
    }

    private String renderedMessage(String expression, int requestedPrecision) {
        String message = "Graph rendered: " + expression + " at precision " + state.precision();
        if (requestedPrecision != state.precision()) {
            message += " (requested " + requestedPrecision + ", limited to " + state.precision() + ")";
        }
        return message;
    }

    private void logRenderStats(String action, String expression, int precision, GraphMesh mesh) {
        LOGGER.info("{}: equation='{}', precision={}, points={}, triangles={}, displayEntities={}",
                action, expression, precision, precision * precision, mesh.triangles().size(), state.surfaceEntityIds().size());
    }

    private void persistQuietly() {
        try {
            state.save(statePath);
        } catch (IOException e) {
            LOGGER.warn("Failed to save graph state to {}: {}", statePath, e.toString());
        }
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            renderExecutor.shutdownNow();
        }
    }

    private record RenderedGraph(String equation, int precision, GraphColor color, GraphMesh mesh,
                                 List<Entity> surfaceEntities) {
    }
}
