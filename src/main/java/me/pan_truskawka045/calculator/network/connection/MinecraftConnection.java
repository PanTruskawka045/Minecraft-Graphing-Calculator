package me.pan_truskawka045.calculator.network.connection;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.concurrent.ScheduledFuture;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.entity.EntityLocation;
import me.pan_truskawka045.calculator.entity.EntityTracker;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientboundCommonPackets;
import me.pan_truskawka045.calculator.network.registry.KnownPack;
import me.pan_truskawka045.calculator.network.registry.MinimalRegistryData;
import me.pan_truskawka045.calculator.network.scene.PlayerChunkTracker;
import me.pan_truskawka045.calculator.network.scene.PlayerSceneTracker;
import me.pan_truskawka045.calculator.network.scene.ScenePacketBuilder;
import me.pan_truskawka045.calculator.network.scene.SceneSender;
import me.pan_truskawka045.calculator.server.GraphRuntime;
import me.pan_truskawka045.calculator.server.SceneUpdate;
import me.pan_truskawka045.calculator.server.ServerConfig;
import org.joml.Vector3d;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;

public final class MinecraftConnection extends SimpleChannelInboundHandler<ByteBuf> {
    private static final Logger LOGGER = LoggerFactory.getLogger(MinecraftConnection.class);
    private static final long KEEP_ALIVE_INTERVAL_SECONDS = 1L;
    static final int GAME_EVENT_LEVEL_CHUNKS_LOAD_START = 13;
    static final double INITIAL_PLAYER_X = 0.0;
    static final double INITIAL_PLAYER_Y = 15.0;
    static final double INITIAL_PLAYER_Z = 0.0;
    static final float INITIAL_PLAYER_YAW = 180.0F;
    static final float INITIAL_PLAYER_PITCH = 25.0F;

    final ServerConfig config;
    final GraphRuntime runtime;
    private final boolean ownsRuntime;
    final SceneSender sceneSender = new SceneSender(128);
    final ScenePacketBuilder scenePacketBuilder = new ScenePacketBuilder();
    final int playerEntityId = EntityTracker.nextEntityId();
    final Player player = new Player(playerEntityId, this, new EntityLocation(new Vector3d(INITIAL_PLAYER_X, INITIAL_PLAYER_Y, INITIAL_PLAYER_Z),
            INITIAL_PLAYER_YAW, INITIAL_PLAYER_PITCH));
    final PlayerSceneTracker playerSceneTracker = new PlayerSceneTracker(playerEntityId);
    final PlayerChunkTracker playerChunkTracker;
    final KeepAliveState keepAlive = new KeepAliveState();
    private final MinecraftHandshakeStatusHandler handshakeStatusHandler = new MinecraftHandshakeStatusHandler(this);
    private final MinecraftLoginConfigurationHandler loginConfigurationHandler = new MinecraftLoginConfigurationHandler(this);
    private final MinecraftPlayHandler playHandler = new MinecraftPlayHandler(this);
    private final MinecraftWorldSender worldSender = new MinecraftWorldSender(this);
    ConnectionState state = ConnectionState.HANDSHAKE;
    LoginProfile profile;
    int clientProtocol = -1;
    private ScheduledFuture<?> keepAliveTask;
    boolean waitingForKnownPacks;
    private boolean countedOnline;
    boolean initialWorldSent;
    boolean initialSceneSent;
    double playerX = INITIAL_PLAYER_X;
    double playerY = INITIAL_PLAYER_Y;
    double playerZ = INITIAL_PLAYER_Z;
    float playerYaw = INITIAL_PLAYER_YAW;
    float playerPitch = INITIAL_PLAYER_PITCH;
    boolean playerOnGround;
    boolean playerHorizontalCollision;
    long inboundPacketsReceived;
    long outboundPacketsSent;
    long scenePacketsSent;


    public MinecraftConnection(ServerConfig config, GraphRuntime runtime) {
        this(config, runtime, false);
    }

    MinecraftConnection(ServerConfig config, GraphRuntime runtime, boolean ownsRuntime) {
        this.config = config;
        this.runtime = runtime;
        this.ownsRuntime = ownsRuntime;
        this.playerChunkTracker = new PlayerChunkTracker(configuredChunkRadius(config));
    }

    private static int configuredChunkRadius(ServerConfig config) {
        return Math.max(1, config.getViewDistance());
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        runtime.initializeScene();
        player.attach(ctx);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ByteBuf packet) {
        int packetId = VarIntCodec.read(packet);
        inboundPacketsReceived++;
        try {
            switch (state) {
                case HANDSHAKE -> handshakeStatusHandler.handleHandshake(ctx, packetId, packet);
                case STATUS -> handshakeStatusHandler.handleStatus(ctx, packetId, packet);
                case LOGIN -> loginConfigurationHandler.handleLogin(ctx, packetId, packet);
                case CONFIGURATION -> loginConfigurationHandler.handleConfiguration(ctx, packetId, packet);
                case PLAY -> playHandler.handlePlay(ctx, packetId, packet);
                default -> LOGGER.warn("Unhandled packet id {} in state {}", packetId, state);
            }
        } catch (RuntimeException e) {
            LOGGER.warn("Disconnecting after malformed packet id {} in state {}: {}", packetId, state, e.getMessage());
            ctx.close();
        }
    }

    void sendPlayBootstrap(ChannelHandlerContext ctx) {
        worldSender.sendPlayBootstrap(ctx);
    }

    void sendInitialScene(ChannelHandlerContext ctx) {
        worldSender.sendInitialScene(ctx);
    }

    int sendTrackedScene(ChannelHandlerContext ctx, Collection<? extends Entity> entities) {
        return worldSender.sendTrackedScene(ctx, entities);
    }

    void sendSharedSceneUpdate(ChannelHandlerContext ctx, SceneUpdate update) {
        worldSender.sendSharedSceneUpdate(ctx, update);
    }

    void sendSharedCurrentScene(ChannelHandlerContext ctx) {
        worldSender.sendSharedCurrentScene(ctx);
    }

    void sendChunksAroundPlayer(ChannelHandlerContext ctx) {
        worldSender.sendChunksAroundPlayer(ctx);
    }

    void scheduleKeepAlive(ChannelHandlerContext ctx) {
        if (keepAliveTask != null && !keepAliveTask.isDone()) {
            return;
        }
        keepAliveTask = ctx.executor().schedule(() -> tickKeepAlive(ctx), KEEP_ALIVE_INTERVAL_SECONDS, TimeUnit.SECONDS);
    }

    private void tickKeepAlive(ChannelHandlerContext ctx) {
        keepAliveTask = null;
        if (!ctx.channel().isActive() || !isKeepAliveState()) {
            return;
        }
        if (keepAlive.timedOut()) {
            LOGGER.warn("Disconnecting {} after keep alive timeout", profile == null ? "unknown" : profile.name());
            disconnectForKeepAliveTimeout(ctx);
            return;
        }
        if (!keepAlive.awaitingResponse()) {
            sendKeepAlive(ctx);
        }
        scheduleKeepAlive(ctx);
    }

    private boolean isKeepAliveState() {
        return state == ConnectionState.PLAY;
    }

    void sendKeepAlive(ChannelHandlerContext ctx) {
        long id = keepAlive.createId();
        keepAlive.markSent(id);
        if (state == ConnectionState.CONFIGURATION) {
            writeRawPacket(ctx, ClientboundCommonPackets.configurationKeepAlive(id));
        } else if (state == ConnectionState.PLAY) {
            writeRawPacket(ctx, ClientboundCommonPackets.playKeepAlive(id));
        }
    }

    void sendSelectKnownPacks(ChannelHandlerContext ctx) {
        waitingForKnownPacks = true;
        writeRawPacket(ctx, ClientboundCommonPackets.selectKnownPacks(java.util.List.of(KnownPack.vanillaCore(ServerConfig.MINECRAFT_VERSION))));
    }

    void sendMinimalRegistryData(ChannelHandlerContext ctx) {
        int count = 0;
        for (ByteBuf registryPacket : MinimalRegistryData.encodedPackets()) {
            writeRawPacket(ctx, registryPacket);
            count++;
        }
        LOGGER.info("Sent {} minimal registry data packets", count);
    }

    void sendMinimalConfiguration(ChannelHandlerContext ctx) {
        if (waitingForKnownPacks) {
            LOGGER.debug("Deferring finish configuration until select_known_packs response");
            return;
        }
        writeRawPacket(ctx, ClientboundCommonPackets.updateTags());
        writePacket(ctx, ProtocolRegistry.Configuration.CLIENTBOUND_FINISH_CONFIGURATION, out -> {
        });
    }

    void loginDisconnect(ChannelHandlerContext ctx, String message) {
        writePacket(ctx, ProtocolRegistry.Login.CLIENTBOUND_LOGIN_DISCONNECT, out -> PacketCodec.writeString(out, "{\"text\":\"" + jsonEscape(message) + "\"}"));
        ctx.close();
    }

    void playDisconnect(ChannelHandlerContext ctx, String message) {
        writePacket(ctx, ProtocolRegistry.Play.CLIENTBOUND_DISCONNECT, out -> PacketCodec.writeString(out, "{\"text\":\"" + jsonEscape(message) + "\"}"));
        ctx.close();
    }

    private void configurationDisconnect(ChannelHandlerContext ctx, String message) {
        writePacket(ctx, ProtocolRegistry.Configuration.CLIENTBOUND_DISCONNECT, out -> PacketCodec.writeString(out, "{\"text\":\"" + jsonEscape(message) + "\"}"));
        ctx.close();
    }

    private void disconnectForKeepAliveTimeout(ChannelHandlerContext ctx) {
        if (state == ConnectionState.CONFIGURATION) {
            configurationDisconnect(ctx, "Timed out");
        } else if (state == ConnectionState.PLAY) {
            playDisconnect(ctx, "Timed out");
        } else {
            ctx.close();
        }
    }

    String statusJson() {
        return """
                {"version":{"name":"%s","protocol":%d},"players":{"max":8,"online":%d},"description":{"text":"Minecraft Graph Server"},"enforcesSecureChat":false}
                """.formatted(ServerConfig.MINECRAFT_VERSION, ServerConfig.PROTOCOL_VERSION, runtime.onlinePlayerCount()).trim();
    }

    void markOnline() {
        if (!countedOnline) {
            List<Player> existingPlayers = runtime.players();
            countedOnline = true;
            int online = runtime.playerJoined(player);
            runtime.broadcastPlayerJoined(player, existingPlayers);
            LOGGER.info("{} entered play; online players={}", profile == null ? "unknown" : profile.name(), online);
        }
    }

    private void markOffline() {
        if (countedOnline) {
            countedOnline = false;
            int online = runtime.playerLeft(player);
            runtime.broadcastPlayerLeft(player);
            LOGGER.info("{} disconnected; online players={}", profile == null ? "unknown" : profile.name(), online);
        }
    }

    String packetDebugReport() {
        return "Packet debug: inbound=" + inboundPacketsReceived
               + ", outbound=" + outboundPacketsSent
               + ", scenePackets=" + scenePacketsSent
               + ", visibleEntities=" + playerSceneTracker.visibleCount()
               + ", axisEntities=" + runtime.state().axisEntityIds().size()
               + ", surfaceEntities=" + runtime.state().surfaceEntityIds().size();
    }

    void writePacket(ChannelHandlerContext ctx, int packetId, PacketWriter writer) {
        ByteBuf out = Unpooled.buffer();
        VarIntCodec.write(out, packetId);
        writer.write(out);
        outboundPacketsSent++;
        ctx.writeAndFlush(out);
    }

    void writeRawPacket(ChannelHandlerContext ctx, ByteBuf packet) {
        outboundPacketsSent++;
        ctx.writeAndFlush(packet);
    }

    void queueRawPacket(ChannelHandlerContext ctx, ByteBuf packet) {
        outboundPacketsSent++;
        ctx.write(packet);
    }

    private static String jsonEscape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        LOGGER.warn("Connection error: {}", cause.toString());
        ctx.close();
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        if (keepAliveTask != null) {
            keepAliveTask.cancel(false);
            keepAliveTask = null;
        }
        markOffline();
        player.detach();
        playerSceneTracker.clear();
        playerChunkTracker.clear();
        if (ownsRuntime) {
            runtime.close();
        }
    }

    interface PacketWriter {
        void write(ByteBuf out);
    }
}
