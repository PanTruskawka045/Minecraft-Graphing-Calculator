package me.pan_truskawka045.calculator.network.connection;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import lombok.RequiredArgsConstructor;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientboundPlayPackets;
import me.pan_truskawka045.calculator.network.scene.ChunkPos;
import me.pan_truskawka045.calculator.network.scene.PlayerChunkTracker;
import me.pan_truskawka045.calculator.server.SceneUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
final class MinecraftWorldSender {
    private static final Logger LOGGER = LoggerFactory.getLogger(MinecraftWorldSender.class);

    private final MinecraftConnection connection;

    public void sendPlayBootstrap(ChannelHandlerContext ctx) {
        connection.queueRawPacket(ctx, ClientboundPlayPackets.login(connection.config, connection.playerEntityId));
        connection.queueRawPacket(ctx, ClientboundPlayPackets.playerAbilitiesCreativeFlying());
        connection.queueRawPacket(ctx, ClientboundPlayPackets.playerPosition(1,
                MinecraftConnection.INITIAL_PLAYER_X, MinecraftConnection.INITIAL_PLAYER_Y, MinecraftConnection.INITIAL_PLAYER_Z,
                MinecraftConnection.INITIAL_PLAYER_YAW, MinecraftConnection.INITIAL_PLAYER_PITCH));
        connection.queueRawPacket(ctx, ClientboundPlayPackets.defaultSpawnPosition(
                (int) MinecraftConnection.INITIAL_PLAYER_X,
                (int) MinecraftConnection.INITIAL_PLAYER_Y,
                (int) MinecraftConnection.INITIAL_PLAYER_Z,
                MinecraftConnection.INITIAL_PLAYER_YAW,
                MinecraftConnection.INITIAL_PLAYER_PITCH)
        );

        if (connection.profile != null) {
            connection.queueRawPacket(ctx, ClientboundPlayPackets.playerInfoUpdate(connection.profile));
        }
        connection.queueRawPacket(ctx, ClientboundPlayPackets.commands());
        sendInitialWorld(ctx);
        connection.sendKeepAlive(ctx);
        LOGGER.info("Queued play bootstrap and initial world");
    }

    public void sendInitialScene(ChannelHandlerContext ctx) {
        if (!connection.initialWorldSent || connection.initialSceneSent) {
            return;
        }
        connection.player.sendMessage("Graph scene loaded");
        int sent = sendTrackedScene(ctx, connection.runtime.currentSceneEntities());
        connection.initialSceneSent = true;
        LOGGER.info("Sent initial scene, {} scene packets", sent);
    }

    public int sendTrackedScene(ChannelHandlerContext ctx, Collection<? extends Entity> entities) {
        List<Entity> toSpawn = connection.playerSceneTracker.untracked(entities);
        int sent = connection.sceneSender.send(ctx, connection.scenePacketBuilder.spawnPackets(toSpawn));
        connection.outboundPacketsSent += sent;
        connection.scenePacketsSent += sent;
        connection.playerSceneTracker.markSpawned(toSpawn);
        return sent;
    }

    public int sendTrackedSceneUpdate(ChannelHandlerContext ctx, SceneUpdate update) {
        List<ByteBuf> packets = new ArrayList<>();
        List<Integer> removed = connection.playerSceneTracker.visibleRemoved(update.removedEntityIds());
        if (!removed.isEmpty()) {
            packets.add(connection.scenePacketBuilder.removePacket(removed));
        }
        List<Entity> toSpawn = connection.playerSceneTracker.untracked(update.addedEntities());
        packets.addAll(connection.scenePacketBuilder.spawnPackets(toSpawn));
        int sent = connection.sceneSender.send(ctx, packets);
        connection.outboundPacketsSent += sent;
        connection.scenePacketsSent += sent;
        connection.playerSceneTracker.markRemoved(removed);
        connection.playerSceneTracker.markSpawned(toSpawn);
        return sent;
    }

    public void sendSharedSceneUpdate(ChannelHandlerContext ctx, SceneUpdate update) {
        int sent = sendTrackedSceneUpdate(ctx, update);
        LOGGER.debug("Sent {} shared scene update packets to {}", sent, connection.player.name());
    }

    public void sendSharedCurrentScene(ChannelHandlerContext ctx) {
        int sent = sendTrackedScene(ctx, connection.runtime.currentSceneEntities());
        LOGGER.debug("Sent {} shared current scene packets to {}", sent, connection.player.name());
    }

    public void sendChunksAroundPlayer(ChannelHandlerContext ctx) {
        if (!connection.initialWorldSent) {
            return;
        }
        PlayerChunkTracker.ChunkUpdate update = connection.playerChunkTracker.moveCenterToBlock(connection.playerX, connection.playerZ);
        if (update.isEmpty()) {
            return;
        }
        int packets = writeChunkUpdate(ctx, update);
        connection.outboundPacketsSent += packets;
        LOGGER.debug("Sent {} new empty chunks around player chunk {},{}",
                update.missingChunks().size(), update.center().x(), update.center().z());
    }

    private void sendInitialWorld(ChannelHandlerContext ctx) {
        connection.queueRawPacket(ctx, ClientboundPlayPackets.gameEvent(MinecraftConnection.GAME_EVENT_LEVEL_CHUNKS_LOAD_START, 0.0F));
        int chunks = queueChunksAroundPlayer(ctx);
        connection.initialWorldSent = true;
        LOGGER.info("Queued initial world, {} empty chunks", chunks);
    }

    private int queueChunksAroundPlayer(ChannelHandlerContext ctx) {
        PlayerChunkTracker.ChunkUpdate update = connection.playerChunkTracker.moveCenterToBlock(connection.playerX, connection.playerZ);
        if (update.isEmpty()) {
            return 0;
        }
        queueChunkUpdate(ctx, update);
        return update.missingChunks().size();
    }

    private void queueChunkUpdate(ChannelHandlerContext ctx, PlayerChunkTracker.ChunkUpdate update) {
        connection.queueRawPacket(ctx, ClientboundPlayPackets.setChunkCacheCenter(update.center().x(), update.center().z()));
        connection.queueRawPacket(ctx, ClientboundPlayPackets.setChunkCacheRadius(connection.playerChunkTracker.radius()));
        connection.queueRawPacket(ctx, ClientboundPlayPackets.chunkBatchStart());
        for (ChunkPos chunk : update.missingChunks()) {
            connection.queueRawPacket(ctx, ClientboundPlayPackets.emptyLevelChunkWithLight(chunk.x(), chunk.z()));
        }
        connection.queueRawPacket(ctx, ClientboundPlayPackets.chunkBatchFinished(update.missingChunks().size()));
    }

    private int writeChunkUpdate(ChannelHandlerContext ctx, PlayerChunkTracker.ChunkUpdate update) {
        int packets = 0;
        if (update.centerChanged()) {
            ctx.write(ClientboundPlayPackets.setChunkCacheCenter(update.center().x(), update.center().z()));
            packets++;
        }
        if (!update.missingChunks().isEmpty()) {
            ctx.write(ClientboundPlayPackets.chunkBatchStart());
            packets++;
            for (ChunkPos chunk : update.missingChunks()) {
                ctx.write(ClientboundPlayPackets.emptyLevelChunkWithLight(chunk.x(), chunk.z()));
                packets++;
            }
            ctx.write(ClientboundPlayPackets.chunkBatchFinished(update.missingChunks().size()));
            packets++;
        }
        ctx.flush();
        return packets;
    }
}
