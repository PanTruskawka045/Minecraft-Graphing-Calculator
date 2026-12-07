package me.pan_truskawka045.calculator.network.connection;

import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.network.packet.CommandNode;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundChunkBatchFinishedPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundChunkBatchStartPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundCommandsPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundDefaultSpawnPositionPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundEmptyLevelChunkWithLightPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundGameEventPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundLoginPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundPlayerAbilitiesPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundPlayerInfoUpdatePacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundPlayerPositionPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundSetChunkCacheCenterPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundSetChunkCacheRadiusPacket;
import me.pan_truskawka045.calculator.network.packet.payload.CommonPlayerSpawnInfo;
import me.pan_truskawka045.calculator.network.packet.payload.EmptyChunkPayload;
import me.pan_truskawka045.calculator.network.packet.payload.GlobalPosition;
import me.pan_truskawka045.calculator.network.registry.BlockStateIds;
import me.pan_truskawka045.calculator.network.scene.ChunkPos;
import me.pan_truskawka045.calculator.network.scene.PlayerChunkTracker;
import me.pan_truskawka045.calculator.server.SceneUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
final class MinecraftWorldSender {
    private static final Logger LOGGER = LoggerFactory.getLogger(MinecraftWorldSender.class);

    private final MinecraftConnection connection;
    private final EmptyChunkPayload emptyChunk = new EmptyChunkPayload(24, Map.of(4, new long[37]), BlockStateIds.AIR, 57,
            BitSet.valueOf(new long[]{(1L << 26) - 1}));

    public void sendPlayBootstrap() {
        connection.player.sendPacket(new ClientBoundLoginPacket(connection.playerEntityId, false, List.of("minecraft:overworld"),
                8, Math.max(1, connection.config.getViewDistance()), Math.max(1, connection.config.getSimulationDistance()),
                false, true, false,
                new CommonPlayerSpawnInfo(0, "minecraft:overworld", 0L, 1, -1, false, true, null, 0, 63), false));
        connection.player.sendPacket(new ClientBoundPlayerAbilitiesPacket(0x01 | 0x02 | 0x04 | 0x08, 0.05F, 0.1F));
        connection.player.sendPacket(new ClientBoundPlayerPositionPacket(1,
                MinecraftConnection.INITIAL_PLAYER_X, MinecraftConnection.INITIAL_PLAYER_Y, MinecraftConnection.INITIAL_PLAYER_Z,
                0.0, 0.0, 0.0, MinecraftConnection.INITIAL_PLAYER_YAW, MinecraftConnection.INITIAL_PLAYER_PITCH, 0));
        connection.player.sendPacket(new ClientBoundDefaultSpawnPositionPacket(
                new GlobalPosition("minecraft:overworld", (int) MinecraftConnection.INITIAL_PLAYER_X,
                        (int) MinecraftConnection.INITIAL_PLAYER_Y, (int) MinecraftConnection.INITIAL_PLAYER_Z),
                MinecraftConnection.INITIAL_PLAYER_YAW,
                MinecraftConnection.INITIAL_PLAYER_PITCH)
        );

        if (connection.profile != null) {
            connection.player.sendPacket(new ClientBoundPlayerInfoUpdatePacket(0xFF, List.of(
                    new ClientBoundPlayerInfoUpdatePacket.Entry(connection.profile, null, 1, true, 0, null, 0, true))));
        }
        connection.player.sendPacket(new ClientBoundCommandsPacket(new CommandNode[]{
                CommandNode.root(1),
                CommandNode.literal("graph", true, 2, 3, 4, 5, 8),
                CommandNode.literal("clear", true),
                CommandNode.literal("reset", true),
                CommandNode.literal("info", true),
                CommandNode.literal("set", false, 6),
                CommandNode.integerArgument("precision", false, 7),
                CommandNode.greedyStringArgument("equation", true),
                CommandNode.literal("debug", false, 9, 10, 11),
                CommandNode.literal("triangle", true),
                CommandNode.literal("axes", true),
                CommandNode.literal("packets", true)
        }, 0));
        sendInitialWorld();
        connection.sendKeepAlive();
        LOGGER.info("Sent play bootstrap and initial world");
    }

    public void sendInitialScene() {
        if (!connection.initialWorldSent || connection.initialSceneSent) {
            return;
        }
        connection.player.sendMessage("Graph scene loaded");
        int sent = sendTrackedScene(connection.runtime.currentSceneEntities());
        connection.initialSceneSent = true;
        LOGGER.info("Sent initial scene, {} scene packets", sent);
    }

    public int sendTrackedScene(Collection<? extends Entity> entities) {
        List<Entity> toSpawn = connection.playerSceneTracker.untracked(entities);
        List<ClientBoundPacket> packets = connection.scenePacketBuilder.spawnPackets(toSpawn);
        packets.forEach(connection.player::sendPacket);
        int sent = packets.size();
        connection.scenePacketsSent += sent;
        connection.playerSceneTracker.markSpawned(toSpawn);
        return sent;
    }

    public int sendTrackedSceneUpdate(SceneUpdate update) {
        List<ClientBoundPacket> packets = new ArrayList<>();
        List<Integer> removed = connection.playerSceneTracker.visibleRemoved(update.removedEntityIds());
        if (!removed.isEmpty()) {
            packets.add(connection.scenePacketBuilder.removePacket(removed));
        }
        List<Entity> toSpawn = connection.playerSceneTracker.untracked(update.addedEntities());
        packets.addAll(connection.scenePacketBuilder.spawnPackets(toSpawn));
        packets.forEach(connection.player::sendPacket);
        int sent = packets.size();
        connection.scenePacketsSent += sent;
        connection.playerSceneTracker.markRemoved(removed);
        connection.playerSceneTracker.markSpawned(toSpawn);
        return sent;
    }

    public void sendSharedSceneUpdate(SceneUpdate update) {
        int sent = sendTrackedSceneUpdate(update);
        LOGGER.debug("Sent {} shared scene update packets to {}", sent, connection.player.name());
    }

    public void sendSharedCurrentScene() {
        int sent = sendTrackedScene(connection.runtime.currentSceneEntities());
        LOGGER.debug("Sent {} shared current scene packets to {}", sent, connection.player.name());
    }

    public void sendChunksAroundPlayer() {
        if (!connection.initialWorldSent) {
            return;
        }
        PlayerChunkTracker.ChunkUpdate update = connection.playerChunkTracker.moveCenterToBlock(connection.playerX, connection.playerZ);
        if (update.isEmpty()) {
            return;
        }
        if (update.centerChanged()) {
            connection.player.sendPacket(new ClientBoundSetChunkCacheCenterPacket(update.center().x(), update.center().z()));
        }
        sendChunkBatch(update.missingChunks());
        LOGGER.debug("Sent {} new empty chunks around player chunk {},{}",
                update.missingChunks().size(), update.center().x(), update.center().z());
    }

    private void sendInitialWorld() {
        connection.player.sendPacket(new ClientBoundGameEventPacket(MinecraftConnection.GAME_EVENT_LEVEL_CHUNKS_LOAD_START, 0.0F));
        int chunks = sendInitialChunks();
        connection.initialWorldSent = true;
        LOGGER.info("Sent initial world, {} empty chunks", chunks);
    }

    private int sendInitialChunks() {
        PlayerChunkTracker.ChunkUpdate update = connection.playerChunkTracker.moveCenterToBlock(connection.playerX, connection.playerZ);
        if (update.isEmpty()) {
            return 0;
        }
        connection.player.sendPacket(new ClientBoundSetChunkCacheCenterPacket(update.center().x(), update.center().z()));
        connection.player.sendPacket(new ClientBoundSetChunkCacheRadiusPacket(connection.playerChunkTracker.radius()));
        sendChunkBatch(update.missingChunks());
        return update.missingChunks().size();
    }

    private void sendChunkBatch(List<ChunkPos> chunks) {
        if (!chunks.isEmpty()) {
            connection.player.sendPacket(new ClientBoundChunkBatchStartPacket());
            for (ChunkPos chunk : chunks) {
                connection.player.sendPacket(new ClientBoundEmptyLevelChunkWithLightPacket(chunk.x(), chunk.z(), emptyChunk));
            }
            connection.player.sendPacket(new ClientBoundChunkBatchFinishedPacket(chunks.size()));
        }
    }
}
