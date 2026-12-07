package me.pan_truskawka045.calculator.network.connection;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.flush.FlushConsolidationHandler;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.Packet;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundPlayKeepAlivePacket;
import me.pan_truskawka045.calculator.network.registry.KnownPack;
import me.pan_truskawka045.calculator.network.registry.MinimalRegistryData;
import me.pan_truskawka045.calculator.network.registry.RegistryDataEntry;
import me.pan_truskawka045.calculator.server.GraphRuntime;
import me.pan_truskawka045.calculator.server.ServerConfig;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.util.BitSet;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinecraftConnectionLoginTest {
    @TempDir
    Path tempDir;

    @Test
    void loginHelloReturnsLoginFinishedPacket() {
        EmbeddedChannel channel = newChannel();

        channel.writeInbound(frame(packet(ProtocolRegistry.Handshake.SERVERBOUND_INTENTION, out -> {
            VarIntCodec.write(out, 774);
            PacketCodec.writeString(out, "localhost");
            out.writeShort(25565);
            VarIntCodec.write(out, 2);
        })));
        channel.writeInbound(frame(packet(ProtocolRegistry.Login.SERVERBOUND_HELLO, out -> {
            PacketCodec.writeString(out, "Steve");
            PacketCodec.writeUuid(out, LoginProfile.offline("Steve").uuid());
        })));

        ByteBuf framed = channel.readOutbound();
        assertNotNull(framed);
        ByteBuf payload = readFramePayload(framed);
        assertEquals(ProtocolRegistry.Login.CLIENTBOUND_LOGIN_FINISHED, VarIntCodec.read(payload));
        assertEquals(LoginProfile.offline("Steve").uuid(), PacketCodec.readUuid(payload));
        assertEquals("Steve", PacketCodec.readString(payload, 16));
        assertEquals(0, VarIntCodec.read(payload));
        channel.finishAndReleaseAll();
    }

    @Test
    void loginAckEntersConfigurationAndSelectsKnownPacksBeforeFinishConfiguration() {
        EmbeddedChannel channel = newChannel();
        login(channel);
        ByteBuf loginFinishedFrame = channel.readOutbound();
        loginFinishedFrame.release();

        channel.writeInbound(frame(packet(ProtocolRegistry.Login.SERVERBOUND_LOGIN_ACKNOWLEDGED, out -> {
        })));

        ByteBuf knownPacksFrame = channel.readOutbound();
        assertNotNull(knownPacksFrame);
        ByteBuf knownPacksPayload = readFramePayload(knownPacksFrame);
        assertEquals(ProtocolRegistry.Configuration.CLIENTBOUND_SELECT_KNOWN_PACKS, VarIntCodec.read(knownPacksPayload));
        assertEquals(1, VarIntCodec.read(knownPacksPayload));
        assertEquals(new KnownPack("minecraft", "core", ServerConfig.MINECRAFT_VERSION), PacketCodec.readKnownPack(knownPacksPayload));
        assertEquals(0, knownPacksPayload.readableBytes());
        channel.finishAndReleaseAll();
    }

    @Test
    void selectedKnownPacksResponseTriggersRegistryDataThenFinishConfiguration() {
        EmbeddedChannel channel = newChannel();
        login(channel);
        releaseOutbound(channel);
        channel.writeInbound(frame(packet(ProtocolRegistry.Login.SERVERBOUND_LOGIN_ACKNOWLEDGED, out -> {
        })));
        releaseOutbound(channel);

        channel.writeInbound(frame(packet(ProtocolRegistry.Configuration.SERVERBOUND_SELECT_KNOWN_PACKS, out -> {
            VarIntCodec.write(out, 1);
            PacketCodec.writeKnownPack(out, KnownPack.vanillaCore(ServerConfig.MINECRAFT_VERSION));
        })));

        assertMinimalRegistryData(channel);
        assertOutboundPacketId(channel, ProtocolRegistry.Configuration.CLIENTBOUND_UPDATE_TAGS);
        assertOutboundPacketId(channel, ProtocolRegistry.Configuration.CLIENTBOUND_FINISH_CONFIGURATION);
        channel.finishAndReleaseAll();
    }

    @Test
    void finishConfigurationSendsPlayBootstrapPackets() {
        EmbeddedChannel channel = newChannel();
        login(channel);
        releaseOutbound(channel);
        channel.writeInbound(frame(packet(ProtocolRegistry.Login.SERVERBOUND_LOGIN_ACKNOWLEDGED, out -> {
        })));
        releaseOutbound(channel);
        channel.writeInbound(frame(packet(ProtocolRegistry.Configuration.SERVERBOUND_SELECT_KNOWN_PACKS, out -> {
            VarIntCodec.write(out, 1);
            PacketCodec.writeKnownPack(out, KnownPack.vanillaCore(ServerConfig.MINECRAFT_VERSION));
        })));
        assertMinimalRegistryData(channel);
        assertOutboundPacketId(channel, ProtocolRegistry.Configuration.CLIENTBOUND_UPDATE_TAGS);
        assertOutboundPacketId(channel, ProtocolRegistry.Configuration.CLIENTBOUND_FINISH_CONFIGURATION);

        channel.writeInbound(frame(packet(ProtocolRegistry.Configuration.SERVERBOUND_FINISH_CONFIGURATION, out -> {
        })));

        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_LOGIN);
        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_PLAYER_ABILITIES);
        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_PLAYER_POSITION);
        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_SET_DEFAULT_SPAWN_POSITION);
        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_PLAYER_INFO_UPDATE);
        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_COMMANDS);
        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_GAME_EVENT);
        assertChunkCacheCenter(channel, 0, 0);
        int expectedChunkRadius = ServerConfig.defaults().getViewDistance();
        assertChunkCacheRadius(channel, expectedChunkRadius);
        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_CHUNK_BATCH_START);
        int chunkDiameter = expectedChunkRadius * 2 + 1;
        int expectedChunks = chunkDiameter * chunkDiameter;
        for (int i = 0; i < expectedChunks; i++) {
            assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_LEVEL_CHUNK_WITH_LIGHT);
        }
        assertChunkBatchFinished(channel, expectedChunks);
        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_KEEP_ALIVE);
        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT);
        assertNoOutbound(channel);

        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_ACCEPT_TELEPORTATION, out -> {
            VarIntCodec.write(out, 1);
        })));
        while (channel.readOutbound() instanceof ByteBuf frame) {
            frame.release();
        }
        assertNoOutbound(channel);
        channel.finishAndReleaseAll();
    }

    @Test
    void statusPingFollowsHandshakeStatusResponsePingPongSequence() {
        EmbeddedChannel channel = newChannel();

        channel.writeInbound(frame(packet(ProtocolRegistry.Handshake.SERVERBOUND_INTENTION, out -> {
            VarIntCodec.write(out, 774);
            PacketCodec.writeString(out, "localhost");
            out.writeShort(25565);
            VarIntCodec.write(out, 1);
        })));
        channel.writeInbound(frame(packet(ProtocolRegistry.Status.SERVERBOUND_STATUS_REQUEST, out -> {
        })));

        ByteBuf statusFrame = channel.readOutbound();
        assertNotNull(statusFrame);
        ByteBuf statusPayload = readFramePayload(statusFrame);
        assertEquals(ProtocolRegistry.Status.CLIENTBOUND_STATUS_RESPONSE, VarIntCodec.read(statusPayload));
        String json = PacketCodec.readString(statusPayload, 32767);
        assertTrue(json.contains("\"version\""));
        assertTrue(json.contains("\"players\""));
        assertTrue(json.contains("\"description\""));
        assertEquals(0, statusPayload.readableBytes());
        statusFrame.release();

        long pingPayload = 0x0102030405060708L;
        channel.writeInbound(frame(packet(ProtocolRegistry.Status.SERVERBOUND_PING_REQUEST, out -> out.writeLong(pingPayload))));

        ByteBuf pongFrame = channel.readOutbound();
        assertNotNull(pongFrame);
        ByteBuf pongPayload = readFramePayload(pongFrame);
        assertEquals(ProtocolRegistry.Status.CLIENTBOUND_PONG_RESPONSE, VarIntCodec.read(pongPayload));
        assertEquals(pingPayload, pongPayload.readLong());
        assertEquals(0, pongPayload.readableBytes());
        pongFrame.release();
        channel.finishAndReleaseAll();
    }

    @Test
    void statusResponseReportsSharedOnlinePlayConnections() {
        ServerConfig config = ServerConfig.defaults();
        GraphRuntime runtime = new GraphRuntime(config, tempDir.resolve("shared-status-state.json"));
        EmbeddedChannel playChannel = new EmbeddedChannel(new MinecraftFrameDecoder(2 * 1024 * 1024), new MinecraftFrameEncoder(),
            new MinecraftConnection(config, runtime));
        enterPlayAndDrainBootstrap(playChannel);
        assertEquals(1, runtime.onlinePlayerCount());
        assertEquals(1, runtime.players().size());
        assertEquals("Steve", runtime.players().getFirst().name());
        assertTrue(runtime.players().getFirst() instanceof Entity);

        EmbeddedChannel statusChannel = new EmbeddedChannel(new MinecraftFrameDecoder(2 * 1024 * 1024), new MinecraftFrameEncoder(),
            new MinecraftConnection(config, runtime));
        statusChannel.writeInbound(frame(packet(ProtocolRegistry.Handshake.SERVERBOUND_INTENTION, out -> {
            VarIntCodec.write(out, 774);
            PacketCodec.writeString(out, "localhost");
            out.writeShort(25565);
            VarIntCodec.write(out, 1);
        })));
        statusChannel.writeInbound(frame(packet(ProtocolRegistry.Status.SERVERBOUND_STATUS_REQUEST, out -> {
        })));

        ByteBuf frame = statusChannel.readOutbound();
        assertNotNull(frame);
        ByteBuf payload = readFramePayload(frame);
        assertEquals(ProtocolRegistry.Status.CLIENTBOUND_STATUS_RESPONSE, VarIntCodec.read(payload));
        String json = PacketCodec.readString(payload, 32767);
        assertEquals(0, payload.readableBytes());
        assertTrue(json.contains("\"online\":1"));
        frame.release();

        playChannel.close().syncUninterruptibly();
        assertEquals(0, runtime.onlinePlayerCount());
        playChannel.finishAndReleaseAll();
        statusChannel.finishAndReleaseAll();
        runtime.close();
    }

    @Test
    void playerCanSendSystemChatMessage() {
        ServerConfig config = ServerConfig.defaults();
        GraphRuntime runtime = new GraphRuntime(config, tempDir.resolve("player-message-state.json"));
        EmbeddedChannel channel = new EmbeddedChannel(new MinecraftFrameDecoder(2 * 1024 * 1024), new MinecraftFrameEncoder(),
            new MinecraftConnection(config, runtime));
        enterPlayAndDrainBootstrap(channel);

        runtime.players().getFirst().sendMessage("hello from player api");
        channel.runPendingTasks();

        ByteBuf frame = channel.readOutbound();
        assertNotNull(frame);
        ByteBuf payload = readFramePayload(frame);
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT, VarIntCodec.read(payload));
        assertEquals("hello from player api", readLiteralStringComponent(payload));
        assertEquals(false, payload.readBoolean());
        assertEquals(0, payload.readableBytes());
        frame.release();

        channel.finishAndReleaseAll();
        runtime.close();
    }

    @Test
    void playerCanSendClientBoundPacket() {
        EmbeddedChannel channel = newChannel();
        MinecraftConnection connection = channel.pipeline().get(MinecraftConnection.class);
        try {
            enterPlayAndDrainBootstrap(channel);

            connection.player.sendPacket(new ClientBoundPlayKeepAlivePacket(1234L));
            channel.runPendingTasks();

            ByteBuf frame = channel.readOutbound();
            assertNotNull(frame);
            try {
                ByteBuf payload = readFramePayload(frame);
                assertEquals(ProtocolRegistry.Play.CLIENTBOUND_KEEP_ALIVE, VarIntCodec.read(payload));
                assertEquals(1234L, payload.readLong());
                assertEquals(0, payload.readableBytes());
            } finally {
                frame.release();
            }
        } finally {
            channel.finishAndReleaseAll();
            connection.runtime.close();
        }
    }

    @Test
    void playerPacketsKeepTheirOrderAndConsolidateFlushes() {
        EmbeddedChannel channel = newChannel();
        MinecraftConnection connection = channel.pipeline().get(MinecraftConnection.class);
        AtomicInteger flushes = new AtomicInteger();
        channel.pipeline().addFirst(new ChannelOutboundHandlerAdapter() {
            @Override
            public void flush(ChannelHandlerContext ctx) {
                flushes.incrementAndGet();
                ctx.flush();
            }
        });
        try {
            channel.pipeline().fireChannelRead(Unpooled.EMPTY_BUFFER);
            for (long id = 0; id < 129; id++) {
                connection.player.sendPacket(new ClientBoundPlayKeepAlivePacket(id));
            }
            assertEquals(1, flushes.get());
            channel.pipeline().fireChannelReadComplete();
            assertEquals(2, flushes.get());
            assertEquals(129, connection.outboundPacketsSent);

            for (long id = 0; id < 129; id++) {
                ByteBuf frame = channel.readOutbound();
                assertNotNull(frame);
                try {
                    ByteBuf payload = readFramePayload(frame);
                    assertEquals(ProtocolRegistry.Play.CLIENTBOUND_KEEP_ALIVE, VarIntCodec.read(payload));
                    assertEquals(id, payload.readLong());
                    assertEquals(0, payload.readableBytes());
                } finally {
                    frame.release();
                }
            }
            assertNoOutbound(channel);
        } finally {
            channel.finishAndReleaseAll();
            connection.runtime.close();
        }
    }

    @Test
    void loginDisconnectFlushesPendingPacketsBeforeClosing() {
        EmbeddedChannel channel = newChannel();
        MinecraftConnection connection = channel.pipeline().get(MinecraftConnection.class);
        try {
            connection.player.sendPacket(new ClientBoundPlayKeepAlivePacket(1234L));
            connection.loginDisconnect(channel.pipeline().context(connection), "test \"message\"");

            assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_KEEP_ALIVE);
            ByteBuf frame = channel.readOutbound();
            assertNotNull(frame);
            try {
                ByteBuf payload = readFramePayload(frame);
                assertEquals(ProtocolRegistry.Login.CLIENTBOUND_LOGIN_DISCONNECT, VarIntCodec.read(payload));
                assertEquals("{\"text\":\"test \\\"message\\\"\"}", PacketCodec.readString(payload, 32767));
                assertEquals(0, payload.readableBytes());
            } finally {
                frame.release();
            }
            assertEquals(2, connection.outboundPacketsSent);
            assertEquals(false, channel.isActive());
            assertNoOutbound(channel);
        } finally {
            channel.finishAndReleaseAll();
            connection.runtime.close();
        }
    }

    @Test
    void graphCommandOpensNativeDialogInPlayState() {
        EmbeddedChannel channel = newChannel();
        enterPlayAndDrainBootstrap(channel);

        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_CHAT_COMMAND, out -> PacketCodec.writeString(out, "graph"))));

        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT);
        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_SHOW_DIALOG);
        channel.finishAndReleaseAll();
    }

    @Test
    void graphClearDoesNotSendUntrackedRemoveEntitiesInPlayState() {
        EmbeddedChannel channel = newChannel();
        enterPlayAndDrainBootstrap(channel);

        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_CHAT_COMMAND, out -> PacketCodec.writeString(out, "graph clear"))));
        channel.runPendingTasks();

        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT);
        assertEventuallyOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_REMOVE_ENTITIES);
        assertNoOutbound(channel);
        channel.finishAndReleaseAll();
    }

    @Test
    void badGraphSetCommandReturnsSystemChatWithoutDisconnecting() {
        EmbeddedChannel channel = newChannel();
        enterPlayAndDrainBootstrap(channel);

        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_CHAT_COMMAND, out -> PacketCodec.writeString(out, "graph set high x + z"))));

        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT);
        assertTrue(channel.isActive());
        channel.finishAndReleaseAll();
    }

    @Test
    void graphSetBroadcastsColoredMessageAndRefreshesSceneForAllPlayers() {
        ServerConfig config = ServerConfig.defaults();
        GraphRuntime runtime = new GraphRuntime(config, tempDir.resolve("shared-graph-refresh-state.json"));
        EmbeddedChannel first = new EmbeddedChannel(new MinecraftFrameDecoder(2 * 1024 * 1024), new MinecraftFrameEncoder(),
            new MinecraftConnection(config, runtime));
        EmbeddedChannel second = new EmbeddedChannel(new MinecraftFrameDecoder(2 * 1024 * 1024), new MinecraftFrameEncoder(),
            new MinecraftConnection(config, runtime));
        enterPlayAndDrainBootstrap(first);
        enterPlayAndDrainBootstrap(second);
        releaseAllPendingOutbound(first);
        releaseAllPendingOutbound(second);

        second.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_CHAT_COMMAND, out -> PacketCodec.writeString(out, "graph set 4 x + z"))));
        releaseAllPendingTasks(first);
        releaseAllPendingTasks(second);

        assertOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT);
        assertEventuallyOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_REMOVE_ENTITIES);
        assertEventuallyOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_ADD_ENTITY);
        assertOutboundPacketId(second, ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT);
        assertEventuallyOutboundPacketId(second, ProtocolRegistry.Play.CLIENTBOUND_REMOVE_ENTITIES);
        assertEventuallyOutboundPacketId(second, ProtocolRegistry.Play.CLIENTBOUND_ADD_ENTITY);

        first.finishAndReleaseAll();
        second.finishAndReleaseAll();
        runtime.close();
    }

    @Test
    void graphDebugPacketsReportsConnectionCounters() {
        EmbeddedChannel channel = newChannel();
        enterPlayAndDrainBootstrap(channel);

        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_CHAT_COMMAND, out -> PacketCodec.writeString(out, "graph debug packets"))));

        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT);
        ByteBuf frame = channel.readOutbound();
        assertNotNull(frame);
        ByteBuf payload = readFramePayload(frame);
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT, VarIntCodec.read(payload));
        String message = readLiteralStringComponent(payload);
        assertTrue(message.startsWith("Packet debug: inbound="));
        assertTrue(message.contains(", outbound="));
        assertTrue(message.contains(", scenePackets="));
        assertTrue(message.contains(", visibleEntities="));
        assertEquals(false, payload.readBoolean());
        assertEquals(0, payload.readableBytes());
        frame.release();
        channel.finishAndReleaseAll();
    }

    @Test
    void chatMessageIsDecodedAndAcknowledgedWithoutDisconnecting() {
        EmbeddedChannel channel = newChannel();
        enterPlayAndDrainBootstrap(channel);

        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_CHAT, out -> {
            PacketCodec.writeString(out, "hello graph");
            PacketCodec.writeInstant(out, Instant.ofEpochMilli(123456789L));
            out.writeLong(42L);
            out.writeBoolean(false);
            VarIntCodec.write(out, 0);
            PacketCodec.writeFixedBitSet(out, new BitSet(), 20);
            out.writeByte(0);
        })));

        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT);
        assertTrue(channel.isActive());
        channel.finishAndReleaseAll();
    }

    @Test
    void malformedDialogActionReopensDialogWithoutDisconnecting() {
        EmbeddedChannel channel = newChannel();
        enterPlayAndDrainBootstrap(channel);

        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_CUSTOM_CLICK_ACTION, out -> {
            PacketCodec.writeString(out, "minecraft:unexpected_action");
            VarIntCodec.write(out, 1);
            out.writeByte(0);
        })));

        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT);
        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_SHOW_DIALOG);
        assertTrue(channel.isActive());
        channel.finishAndReleaseAll();
    }

    @Test
    void movePlayerPacketsAreDecodedWithoutDisconnecting() {
        ServerConfig config = ServerConfig.defaults();
        GraphRuntime runtime = new GraphRuntime(config, tempDir.resolve("move-player-state.json"));
        EmbeddedChannel channel = new EmbeddedChannel(new MinecraftFrameDecoder(2 * 1024 * 1024), new MinecraftFrameEncoder(),
            new MinecraftConnection(config, runtime));
        enterPlayAndDrainBootstrap(channel);

        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_POS, out -> {
            out.writeDouble(1.0);
            out.writeDouble(81.0);
            out.writeDouble(19.0);
            out.writeByte(1);
        })));
        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_POS_ROT, out -> {
            out.writeDouble(2.0);
            out.writeDouble(82.0);
            out.writeDouble(20.0);
            out.writeFloat(90.0F);
            out.writeFloat(15.0F);
            out.writeByte(3);
        })));
        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_ROT, out -> {
            out.writeFloat(180.0F);
            out.writeFloat(20.0F);
            out.writeByte(0);
        })));
        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_STATUS_ONLY, out -> out.writeByte(1))));

        Player player = runtime.players().getFirst();
        assertEquals(new Vector3d(2.0, 82.0, 20.0), player.position());
        assertEquals(180.0F, player.yaw());
        assertEquals(20.0F, player.pitch());
        assertTrue(channel.isActive());
        channel.finishAndReleaseAll();
        runtime.close();
    }

    @Test
    void playersSeeEachOtherJoinMoveAndLeave() {
        ServerConfig config = ServerConfig.defaults();
        GraphRuntime runtime = new GraphRuntime(config, tempDir.resolve("shared-player-visibility-state.json"));
        EmbeddedChannel first = new EmbeddedChannel(new MinecraftFrameDecoder(2 * 1024 * 1024), new MinecraftFrameEncoder(),
            new MinecraftConnection(config, runtime));
        EmbeddedChannel second = new EmbeddedChannel(new MinecraftFrameDecoder(2 * 1024 * 1024), new MinecraftFrameEncoder(),
            new MinecraftConnection(config, runtime));
        enterPlayAndDrainBootstrap(first);
        enterPlayAndDrainBootstrap(second);
        releaseAllPendingTasks(first);

        assertOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_PLAYER_INFO_UPDATE);
        assertOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_ADD_ENTITY);
        assertOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_SET_ENTITY_DATA);
        assertOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_ENTITY_POSITION_SYNC);
        assertOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_ROTATE_HEAD);
        assertOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT);
        assertNoOutbound(first);
        releaseAllOutbound(second);

        second.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_POS_ROT, out -> {
            out.writeDouble(2.0);
            out.writeDouble(82.0);
            out.writeDouble(20.0);
            out.writeFloat(90.0F);
            out.writeFloat(15.0F);
            out.writeByte(1);
        })));
        releaseAllPendingTasks(first);
        assertOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_ENTITY_POSITION_SYNC);
        assertOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_ROTATE_HEAD);
        assertNoOutbound(first);

        second.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_SWING, out -> VarIntCodec.write(out, 0))));
        releaseAllPendingTasks(first);
        releaseAllPendingTasks(second);
        assertAnimatePacket(first, runtime.players().get(1).entityId(), 0);
        assertNoOutbound(first);
        releaseAllOutbound(second);

        second.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_SWING, out -> VarIntCodec.write(out, 1))));
        releaseAllPendingTasks(first);
        assertAnimatePacket(first, runtime.players().get(1).entityId(), 3);
        assertNoOutbound(first);
        releaseAllOutbound(second);

        second.close().syncUninterruptibly();
        releaseAllPendingTasks(first);
        assertOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_REMOVE_ENTITIES);
        assertOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_PLAYER_INFO_REMOVE);
        assertOutboundPacketId(first, ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT);

        first.finishAndReleaseAll();
        second.finishAndReleaseAll();
        runtime.close();
    }

    @Test
    void movingIntoNewChunkSendsMissingChunksAroundPlayer() {
        EmbeddedChannel channel = newChannel();
        enterPlayAndDrainBootstrap(channel);

        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_POS, out -> {
            out.writeDouble(16.0);
            out.writeDouble(81.0);
            out.writeDouble(18.0);
            out.writeByte(1);
        })));

        assertChunkCacheCenter(channel, 1, 1);
        assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_CHUNK_BATCH_START);
        int expectedChunkRadius = ServerConfig.defaults().getViewDistance();
        int expectedMissingChunks = 4 * expectedChunkRadius + 1;
        for (int i = 0; i < expectedMissingChunks; i++) {
            assertOutboundPacketId(channel, ProtocolRegistry.Play.CLIENTBOUND_LEVEL_CHUNK_WITH_LIGHT);
        }
        assertChunkBatchFinished(channel, expectedMissingChunks);
        assertNoOutbound(channel);
        assertTrue(channel.isActive());
        channel.finishAndReleaseAll();
    }

    @Test
    void invalidMovePlayerPacketDisconnectsConnection() {
        EmbeddedChannel channel = newChannel();
        enterPlayAndDrainBootstrap(channel);

        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_POS, out -> {
            out.writeDouble(Double.NaN);
            out.writeDouble(81.0);
            out.writeDouble(19.0);
            out.writeByte(1);
        })));

        assertEquals(false, channel.isActive());
        channel.finishAndReleaseAll();
    }

    @Test
    void ownedRuntimeIsClosedWhenConnectionCloses() {
        ServerConfig config = ServerConfig.defaults();
        GraphRuntime runtime = new GraphRuntime(config, tempDir.resolve("owned-runtime-state.json"));
        EmbeddedChannel channel = new EmbeddedChannel(new MinecraftFrameDecoder(2 * 1024 * 1024), new MinecraftFrameEncoder(),
            new MinecraftConnection(config, runtime, true));

        channel.close().syncUninterruptibly();

        assertTrue(runtime.isClosed());
        channel.finishAndReleaseAll();
    }

    @Test
    void sharedRuntimeIsNotClosedWhenConnectionCloses() {
        ServerConfig config = ServerConfig.defaults();
        GraphRuntime runtime = new GraphRuntime(config, tempDir.resolve("shared-runtime-state.json"));
        EmbeddedChannel channel = new EmbeddedChannel(new MinecraftFrameDecoder(2 * 1024 * 1024), new MinecraftFrameEncoder(),
            new MinecraftConnection(config, runtime));

        channel.close().syncUninterruptibly();

        assertEquals(false, runtime.isClosed());
        runtime.close();
        channel.finishAndReleaseAll();
    }

    private EmbeddedChannel newChannel() {
        ServerConfig config = ServerConfig.defaults();
        GraphRuntime runtime = new GraphRuntime(config, tempDir.resolve("connection-state-" + System.nanoTime() + ".json"));
        return new EmbeddedChannel(new FlushConsolidationHandler(128, true),
            new MinecraftFrameDecoder(2 * 1024 * 1024), new MinecraftFrameEncoder(),
            new MinecraftConnection(config, runtime));
    }

    private static void login(EmbeddedChannel channel) {
        channel.writeInbound(frame(packet(ProtocolRegistry.Handshake.SERVERBOUND_INTENTION, out -> {
            VarIntCodec.write(out, 774);
            PacketCodec.writeString(out, "localhost");
            out.writeShort(25565);
            VarIntCodec.write(out, 2);
        })));
        channel.writeInbound(frame(packet(ProtocolRegistry.Login.SERVERBOUND_HELLO, out -> {
            PacketCodec.writeString(out, "Steve");
            PacketCodec.writeUuid(out, LoginProfile.offline("Steve").uuid());
        })));
    }

    private static ByteBuf packet(int id, Packet writer) {
        ByteBuf out = Unpooled.buffer();
        VarIntCodec.write(out, id);
        writer.write(out);
        return out;
    }

    private static ByteBuf frame(ByteBuf payload) {
        ByteBuf out = Unpooled.buffer();
        VarIntCodec.write(out, payload.readableBytes());
        out.writeBytes(payload);
        return out;
    }

    private static ByteBuf readFramePayload(ByteBuf framed) {
        int length = VarIntCodec.read(framed);
        return framed.readSlice(length);
    }

    private static String readLiteralStringComponent(ByteBuf payload) {
        assertEquals(8, payload.readUnsignedByte());
        int length = payload.readUnsignedShort();
        return payload.readCharSequence(length, StandardCharsets.UTF_8).toString();
    }

    private static void assertOutboundPacketId(EmbeddedChannel channel, int packetId) {
        ByteBuf frame = channel.readOutbound();
        assertNotNull(frame);
        ByteBuf payload = readFramePayload(frame);
        assertEquals(packetId, VarIntCodec.read(payload));
        frame.release();
    }

    private static void assertEventuallyOutboundPacketId(EmbeddedChannel channel, int packetId) {
        for (int i = 0; i < 8; i++) {
            ByteBuf frame = channel.readOutbound();
            assertNotNull(frame);
            ByteBuf payload = readFramePayload(frame);
            int actualPacketId = VarIntCodec.read(payload);
            frame.release();
            if (actualPacketId == packetId) {
                return;
            }
        }
        throw new AssertionError("Did not find outbound packet id " + packetId);
    }

    private static void assertNoOutbound(EmbeddedChannel channel) {
        ByteBuf frame = channel.readOutbound();
        if (frame != null) {
            frame.release();
        }
        assertEquals(null, frame);
    }

    private static void assertChunkBatchFinished(EmbeddedChannel channel, int batchSize) {
        ByteBuf frame = channel.readOutbound();
        assertNotNull(frame);
        ByteBuf payload = readFramePayload(frame);
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_CHUNK_BATCH_FINISHED, VarIntCodec.read(payload));
        assertEquals(batchSize, VarIntCodec.read(payload));
        assertEquals(0, payload.readableBytes());
        frame.release();
    }

    private static void assertChunkCacheCenter(EmbeddedChannel channel, int chunkX, int chunkZ) {
        ByteBuf frame = channel.readOutbound();
        assertNotNull(frame);
        ByteBuf payload = readFramePayload(frame);
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_CHUNK_CACHE_CENTER, VarIntCodec.read(payload));
        assertEquals(chunkX, VarIntCodec.read(payload));
        assertEquals(chunkZ, VarIntCodec.read(payload));
        assertEquals(0, payload.readableBytes());
        frame.release();
    }

    private static void assertChunkCacheRadius(EmbeddedChannel channel, int radius) {
        ByteBuf frame = channel.readOutbound();
        assertNotNull(frame);
        ByteBuf payload = readFramePayload(frame);
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_CHUNK_CACHE_RADIUS, VarIntCodec.read(payload));
        assertEquals(radius, VarIntCodec.read(payload));
        assertEquals(0, payload.readableBytes());
        frame.release();
    }

    private static void assertAnimatePacket(EmbeddedChannel channel, int entityId, int action) {
        ByteBuf frame = channel.readOutbound();
        assertNotNull(frame);
        ByteBuf payload = readFramePayload(frame);
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_ANIMATE, VarIntCodec.read(payload));
        assertEquals(entityId, VarIntCodec.read(payload));
        assertEquals(action, payload.readUnsignedByte());
        assertEquals(0, payload.readableBytes());
        frame.release();
    }

    private static void assertChunkPacket(EmbeddedChannel channel, int chunkX, int chunkZ) {
        ByteBuf frame = channel.readOutbound();
        assertNotNull(frame);
        ByteBuf payload = readFramePayload(frame);
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_LEVEL_CHUNK_WITH_LIGHT, VarIntCodec.read(payload));
        assertEquals(chunkX, payload.readInt());
        assertEquals(chunkZ, payload.readInt());
        frame.release();
    }

    private static void assertMinimalRegistryData(EmbeddedChannel channel) {
        for (MinimalRegistryData.RegistryPacket expected : MinimalRegistryData.packets()) {
            ByteBuf frame = channel.readOutbound();
            assertNotNull(frame);
            ByteBuf payload = readFramePayload(frame);
            assertEquals(ProtocolRegistry.Configuration.CLIENTBOUND_REGISTRY_DATA, VarIntCodec.read(payload));
            assertEquals(expected.registry(), PacketCodec.readString(payload, 32767));
            assertEquals(expected.entries().size(), VarIntCodec.read(payload));
            for (RegistryDataEntry entry : expected.entries()) {
                assertEquals(entry.id(), PacketCodec.readString(payload, 32767));
                boolean hasData = payload.readBoolean();
                assertEquals(entry.hasData(), hasData);
                if (hasData) {
                    NbtCodec.readOptionalRootCompound(payload);
                }
            }
            assertEquals(0, payload.readableBytes());
            frame.release();
        }
    }

    private static void releaseOutbound(EmbeddedChannel channel) {
        ByteBuf frame = channel.readOutbound();
        assertNotNull(frame);
        frame.release();
    }

    private static void enterPlayAndDrainBootstrap(EmbeddedChannel channel) {
        login(channel);
        releaseOutbound(channel);
        channel.writeInbound(frame(packet(ProtocolRegistry.Login.SERVERBOUND_LOGIN_ACKNOWLEDGED, out -> {
        })));
        releaseOutbound(channel);
        channel.writeInbound(frame(packet(ProtocolRegistry.Configuration.SERVERBOUND_SELECT_KNOWN_PACKS, out -> {
            VarIntCodec.write(out, 1);
            PacketCodec.writeKnownPack(out, KnownPack.vanillaCore(ServerConfig.MINECRAFT_VERSION));
        })));
        assertMinimalRegistryData(channel);
        assertOutboundPacketId(channel, ProtocolRegistry.Configuration.CLIENTBOUND_UPDATE_TAGS);
        assertOutboundPacketId(channel, ProtocolRegistry.Configuration.CLIENTBOUND_FINISH_CONFIGURATION);
        channel.writeInbound(frame(packet(ProtocolRegistry.Configuration.SERVERBOUND_FINISH_CONFIGURATION, out -> {
        })));
        while (channel.readOutbound() instanceof ByteBuf frame) {
            frame.release();
        }
        channel.writeInbound(frame(packet(ProtocolRegistry.Play.SERVERBOUND_ACCEPT_TELEPORTATION, out -> {
            VarIntCodec.write(out, 1);
        })));
        releaseAllPendingOutbound(channel);
    }

    private static void releaseAllOutbound(EmbeddedChannel channel) {
        while (channel.readOutbound() instanceof ByteBuf frame) {
            frame.release();
        }
    }

    private static void releaseAllPendingTasks(EmbeddedChannel channel) {
        for (int i = 0; i < 4; i++) {
            channel.runPendingTasks();
        }
    }

    private static void releaseAllPendingOutbound(EmbeddedChannel channel) {
        for (int i = 0; i < 4; i++) {
            channel.runPendingTasks();
            releaseAllOutbound(channel);
        }
    }
}
