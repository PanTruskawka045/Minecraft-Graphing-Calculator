package me.pan_truskawka045.calculator.network.connection;

import io.netty.buffer.ByteBuf;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.packet.serverbound.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class MinecraftPlayHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(MinecraftPlayHandler.class);

    private final MinecraftConnection connection;

    public void handlePlay(int packetId, ByteBuf packet) {
        switch (packetId) {
            case ProtocolRegistry.Play.SERVERBOUND_ACCEPT_TELEPORTATION -> {
                ServerBoundAcceptTeleportationPacket accepted = ServerBoundAcceptTeleportationPacket.deserialize(packet);
                LOGGER.debug("Teleport {} accepted by {}", accepted.teleportId(), playerName());
                if (accepted.teleportId() == 1) {
                    connection.sendInitialScene();
                }
            }
            case ProtocolRegistry.Play.SERVERBOUND_CHAT_COMMAND -> {
                ServerBoundChatCommandPacket chatCommand = ServerBoundChatCommandPacket.deserialize(packet);
                String command = chatCommand.command();
                connection.runtime.handleCommand("/" + command, connection.player);
            }
            case ProtocolRegistry.Play.SERVERBOUND_CHAT -> {
                ServerBoundChatPacket chat = ServerBoundChatPacket.deserialize(packet);
                LOGGER.info("Chat from {}: {}", playerName(), chat.message());
                connection.player.sendMessage("Chat is not broadcast by this graph server. Use /graph for controls.");
            }
            case ProtocolRegistry.Play.SERVERBOUND_CHUNK_BATCH_RECEIVED -> {
                ServerBoundChunkBatchReceivedPacket batch = ServerBoundChunkBatchReceivedPacket.deserialize(packet);
                LOGGER.debug("Client requested {} chunks per tick", batch.desiredChunksPerTick());
            }
            case ProtocolRegistry.Play.SERVERBOUND_PLAYER_LOADED -> {
                ServerBoundPlayerLoadedPacket.deserialize(packet);
                LOGGER.debug("Client finished player loading");
                connection.sendInitialScene();
            }
            case ProtocolRegistry.Play.SERVERBOUND_CUSTOM_CLICK_ACTION -> {
                ServerBoundCustomClickActionPacket customClickAction = ServerBoundCustomClickActionPacket.deserialize(packet);
                connection.runtime.handleDialogPayload(dialogPayload(customClickAction), connection.player);
            }
            case ProtocolRegistry.Play.SERVERBOUND_KEEP_ALIVE -> {
                ServerBoundKeepAlivePacket keepAlivePacket = ServerBoundKeepAlivePacket.deserialize(packet);
                if (connection.keepAlive.accept(keepAlivePacket.id())) {
                    LOGGER.debug("Play keep alive response {}", keepAlivePacket.id());
                } else {
                    LOGGER.warn("Unexpected play keep alive response {}", keepAlivePacket.id());
                }
            }
            case ProtocolRegistry.Play.SERVERBOUND_SWING -> {
                ServerBoundSwingPacket swing = ServerBoundSwingPacket.deserialize(packet);
                int action = swing.hand() == 0 ? 0 : 3;
                connection.runtime.broadcastPlayerAnimation(connection.player, action);
                LOGGER.trace("Swing animation from {} hand={} action={}", playerName(), swing.hand(), action);
            }
            default -> {
                if (ServerBoundMovePlayerPacket.isMovePlayerPacket(packetId)) {
                    handleMovePlayerPacket(packetId, packet);
                    connection.sendChunksAroundPlayer();
                }
            }
        }
    }

    private static Map<String, String> dialogPayload(ServerBoundCustomClickActionPacket packet) {
        Map<String, String> payload = new LinkedHashMap<>();
        String id = packet.id();
        payload.put("action", id.startsWith("minecraft:") ? id.substring("minecraft:".length()) : id);
        String equation = NbtCodec.stringValue(packet.payload(), "equation");
        if (equation != null) {
            payload.put("equation", equation);
        }
        Integer precision = NbtCodec.intLikeValue(packet.payload(), "precision");
        if (precision != null) {
            payload.put("precision", Integer.toString(precision));
        }
        String color = NbtCodec.stringValue(packet.payload(), "color");
        if (color != null) {
            payload.put("color", color);
        }
        return payload;
    }

    private void handleMovePlayerPacket(int packetId, ByteBuf packet) {
        ServerBoundMovePlayerPacket movePlayer = ServerBoundMovePlayerPacket.deserialize(packetId, packet,
                connection.playerX, connection.playerY, connection.playerZ, connection.playerYaw, connection.playerPitch);
        validatePlayerPose(movePlayer.x(), movePlayer.y(), movePlayer.z(), movePlayer.yaw(), movePlayer.pitch());
        connection.playerX = movePlayer.x();
        connection.playerY = movePlayer.y();
        connection.playerZ = movePlayer.z();
        connection.playerYaw = movePlayer.yaw();
        connection.playerPitch = movePlayer.pitch();
        connection.player.moveTo(connection.playerX, connection.playerY, connection.playerZ, connection.playerYaw, connection.playerPitch);
        connection.playerOnGround = movePlayer.onGround();
        connection.playerHorizontalCollision = movePlayer.horizontalCollision();
        connection.runtime.broadcastPlayerMoved(connection.player, connection.playerOnGround);
        LOGGER.trace("Move player {} pos=({}, {}, {}) rot=({}, {}) onGround={} horizontalCollision={}",
                playerName(), connection.playerX, connection.playerY, connection.playerZ, connection.playerYaw, connection.playerPitch,
                connection.playerOnGround, connection.playerHorizontalCollision);
    }

    private static void validatePlayerPose(double x, double y, double z, float yaw, float pitch) {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z) || !Float.isFinite(yaw) || !Float.isFinite(pitch)) {
            throw new IllegalArgumentException("Non-finite player movement");
        }
        if (Math.abs(x) > 3.0E7 || Math.abs(z) > 3.0E7 || y < -2048.0 || y > 2048.0) {
            throw new IllegalArgumentException("Player movement outside graph world bounds");
        }
    }

    private String playerName() {
        return connection.profile == null ? "unknown" : connection.profile.name();
    }
}
