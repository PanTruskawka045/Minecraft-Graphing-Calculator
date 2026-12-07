package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.entity.TextDisplayEntity;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.connection.LoginProfile;
import me.pan_truskawka045.calculator.network.metadata.EntityMetadataIds;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.packet.payload.CommonPlayerSpawnInfo;
import me.pan_truskawka045.calculator.network.packet.payload.EmptyChunkPayload;
import me.pan_truskawka045.calculator.network.packet.payload.GlobalPosition;
import me.pan_truskawka045.calculator.network.registry.BlockStateIds;
import me.pan_truskawka045.calculator.network.registry.EntityTypeIds;
import me.pan_truskawka045.calculator.server.ServerConfig;
import org.joml.Matrix4d;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.BitSet;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static me.pan_truskawka045.calculator.network.packet.CommandNode.greedyStringArgument;
import static me.pan_truskawka045.calculator.network.packet.CommandNode.integerArgument;
import static me.pan_truskawka045.calculator.network.packet.CommandNode.literal;
import static me.pan_truskawka045.calculator.network.packet.CommandNode.root;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientboundPlayPacketsTest {
    @Test
    void addEntitySerializesTextDisplaySpawnInPaper12111Order() {
        UUID uuid = UUID.fromString("00000000-0000-0000-0000-000000000123");
        TextDisplayEntity entity = new TextDisplayEntity(42, uuid, new Vector3d(1.25, 2.5, -3.75), "x", 0, new Matrix4d());

        ByteBuf packet = new ClientBoundAddEntityPacket(entity, 0.0, 0.0, 0.0, entity.yaw(), 0).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_ADD_ENTITY, VarIntCodec.read(packet));
        assertEquals(42, VarIntCodec.read(packet));
        assertEquals(uuid, PacketCodec.readUuid(packet));
        assertEquals(EntityTypeIds.TEXT_DISPLAY, VarIntCodec.read(packet));
        assertEquals(1.25, packet.readDouble());
        assertEquals(2.5, packet.readDouble());
        assertEquals(-3.75, packet.readDouble());
        assertEquals(0, packet.readUnsignedByte());
        assertEquals(0, packet.readByte());
        assertEquals(0, packet.readByte());
        assertEquals(0, packet.readByte());
        assertEquals(0, VarIntCodec.read(packet));
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void animateSerializesEntityIdAndAction() {
        ByteBuf packet = new ClientBoundAnimatePacket(42, 3).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_ANIMATE, VarIntCodec.read(packet));
        assertEquals(42, VarIntCodec.read(packet));
        assertEquals(3, packet.readUnsignedByte());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void removeEntitiesSerializesIntIdList() {
        ByteBuf packet = new ClientBoundRemoveEntitiesPacket(List.of(3, 4, 300)).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_REMOVE_ENTITIES, VarIntCodec.read(packet));
        assertEquals(3, VarIntCodec.read(packet));
        assertEquals(3, VarIntCodec.read(packet));
        assertEquals(4, VarIntCodec.read(packet));
        assertEquals(300, VarIntCodec.read(packet));
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void playerInfoRemoveSerializesUuidList() {
        UUID uuid = UUID.fromString("00000000-0000-0000-0000-000000000123");
        ByteBuf packet = new ClientBoundPlayerInfoRemovePacket(List.of(uuid)).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_PLAYER_INFO_REMOVE, VarIntCodec.read(packet));
        assertEquals(1, VarIntCodec.read(packet));
        assertEquals(uuid, PacketCodec.readUuid(packet));
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void entityPositionSyncSerializesAbsolutePositionAndRotation() {
        TextDisplayEntity entity = new TextDisplayEntity(42, UUID.randomUUID(), new Vector3d(1.25, 2.5, -3.75), "x", 0, new Matrix4d());
        entity.rotation(90.0F, 15.0F);

        ByteBuf packet = new ClientBoundEntityPositionSyncPacket(entity, 0.0, 0.0, 0.0, true).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_ENTITY_POSITION_SYNC, VarIntCodec.read(packet));
        assertEquals(42, VarIntCodec.read(packet));
        assertEquals(1.25, packet.readDouble());
        assertEquals(2.5, packet.readDouble());
        assertEquals(-3.75, packet.readDouble());
        assertEquals(0.0, packet.readDouble());
        assertEquals(0.0, packet.readDouble());
        assertEquals(0.0, packet.readDouble());
        assertEquals(90.0F, packet.readFloat());
        assertEquals(15.0F, packet.readFloat());
        assertEquals(true, packet.readBoolean());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void rotateHeadSerializesEntityIdAndPackedYaw() {
        TextDisplayEntity entity = new TextDisplayEntity(42, UUID.randomUUID(), new Vector3d(), "x", 0, new Matrix4d());
        entity.rotation(90.0F, 15.0F);

        ByteBuf packet = new ClientBoundRotateHeadPacket(entity).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_ROTATE_HEAD, VarIntCodec.read(packet));
        assertEquals(42, VarIntCodec.read(packet));
        assertEquals(64, packet.readUnsignedByte());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void emptyEntityDataWritesEofMarker() {
        ByteBuf packet = new ClientBoundEmptyEntityDataPacket(7).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_ENTITY_DATA, VarIntCodec.read(packet));
        assertEquals(7, VarIntCodec.read(packet));
        assertEquals(255, packet.readUnsignedByte());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void entityDataForTextDisplayContainsMetadataBeforeEof() {
        TextDisplayEntity entity = new TextDisplayEntity(7, UUID.randomUUID(), new Vector3d(), "A", 0, new Matrix4d());
        ByteBuf packet = new ClientBoundEntityDataPacket(entity, entity.billboard(), -1, 1.0f, 200, 0.1f).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_ENTITY_DATA, VarIntCodec.read(packet));
        assertEquals(7, VarIntCodec.read(packet));
        assertEquals(EntityMetadataIds.DISPLAY_TRANSLATION, packet.readUnsignedByte());
    }

    @Test
    void systemChatSerializesLiteralComponentAndOverlayFlag() {
        ByteBuf packet = new ClientBoundSystemChatPacket("Graph ready", null, false).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT, VarIntCodec.read(packet));
        assertEquals(8, packet.readUnsignedByte());
        assertEquals(11, packet.readUnsignedShort());
        byte[] bytes = new byte[11];
        packet.readBytes(bytes);
        assertEquals("Graph ready", new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
        assertEquals(false, packet.readBoolean());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void coloredSystemChatSerializesColoredComponentAndOverlayFlag() {
        ByteBuf packet = new ClientBoundSystemChatPacket("Steve changed the graph", 0x33D17A, false).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SYSTEM_CHAT, VarIntCodec.read(packet));
        NbtCodec.Compound component = NbtCodec.readOptionalRootCompound(packet);
        assertEquals("Steve changed the graph", NbtCodec.stringValue(component, "text"));
        assertEquals("#33d17a", NbtCodec.stringValue(component, "color"));
        assertEquals(false, packet.readBoolean());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void serverDataSerializesMotdAndAbsentIcon() {
        ByteBuf packet = new ClientBoundServerDataPacket("Minecraft Graph Server", null).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SERVER_DATA, VarIntCodec.read(packet));
        assertEquals(8, packet.readUnsignedByte());
        assertEquals(22, packet.readUnsignedShort());
        byte[] bytes = new byte[22];
        packet.readBytes(bytes);
        assertEquals("Minecraft Graph Server", new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
        assertEquals(false, packet.readBoolean());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void difficultyHeldSlotHealthAndCursorPacketsSerializePaper12111Payloads() {
        ByteBuf difficulty = new ClientBoundChangeDifficultyPacket(1, false).toByteBuf();
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_CHANGE_DIFFICULTY, VarIntCodec.read(difficulty));
        assertEquals(1, difficulty.readUnsignedByte());
        assertEquals(false, difficulty.readBoolean());
        assertEquals(0, difficulty.readableBytes());

        ByteBuf heldSlot = new ClientBoundSetHeldSlotPacket(2).toByteBuf();
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_HELD_SLOT, VarIntCodec.read(heldSlot));
        assertEquals(2, VarIntCodec.read(heldSlot));
        assertEquals(0, heldSlot.readableBytes());

        ByteBuf health = new ClientBoundSetHealthPacket(20.0F, 20, 5.0F).toByteBuf();
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_HEALTH, VarIntCodec.read(health));
        assertEquals(20.0F, health.readFloat());
        assertEquals(20, VarIntCodec.read(health));
        assertEquals(5.0F, health.readFloat());
        assertEquals(0, health.readableBytes());

        ByteBuf cursor = new ClientBoundEmptyCursorItemPacket().toByteBuf();
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_CURSOR_ITEM, VarIntCodec.read(cursor));
        assertEquals(0, VarIntCodec.read(cursor));
        assertEquals(0, cursor.readableBytes());
    }

    @Test
    void emptyPlayerInventoryMenuSerializesContainerZeroWithEmptySlots() {
        ByteBuf packet = new ClientBoundEmptyPlayerInventoryMenuPacket(0, 0, 46).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_CONTAINER_SET_CONTENT, VarIntCodec.read(packet));
        assertEquals(0, VarIntCodec.read(packet));
        assertEquals(0, VarIntCodec.read(packet));
        assertEquals(46, VarIntCodec.read(packet));
        for (int i = 0; i < 46; i++) {
            assertEquals(0, VarIntCodec.read(packet));
        }
        assertEquals(0, VarIntCodec.read(packet));
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void commandsSerializesGraphCommandTreeWithSetArguments() {
        ByteBuf packet = new ClientBoundCommandsPacket(new me.pan_truskawka045.calculator.network.packet.CommandNode[]{
                root(1),
                literal("graph", true, 2, 3, 4, 5, 8),
                literal("clear", true),
                literal("reset", true),
                literal("info", true),
                literal("set", false, 6),
                integerArgument("precision", false, 7),
                greedyStringArgument("equation", true),
                literal("debug", false, 9, 10, 11),
                literal("triangle", true),
                literal("axes", true),
                literal("packets", true)
        }, 0).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_COMMANDS, VarIntCodec.read(packet));
        int nodeCount = VarIntCodec.read(packet);
        assertEquals(12, nodeCount);
        List<CommandNode> nodes = java.util.stream.IntStream.range(0, nodeCount)
                .mapToObj(i -> readCommandNode(packet))
                .toList();
        assertEquals(0, VarIntCodec.read(packet));
        assertEquals(0, packet.readableBytes());

        assertEquals(0, nodes.get(0).flags() & 3);
        assertEquals(List.of(1), nodes.get(0).children());

        CommandNode graph = nodes.get(1);
        assertEquals(1, graph.flags() & 3);
        assertTrue((graph.flags() & 4) != 0);
        assertEquals("graph", graph.name());
        Map<String, Integer> graphChildren = graph.children().stream()
                .collect(Collectors.toMap(index -> nodes.get(index).name(), index -> index));
        assertTrue(graphChildren.keySet().containsAll(List.of("clear", "reset", "info", "set", "debug")));

        CommandNode precision = nodes.get(graphChildren.get("set")).onlyChild(nodes);
        assertEquals("precision", precision.name());
        assertEquals(2, precision.flags() & 3);
        assertEquals(3, precision.argumentType());
        assertEquals(0, precision.numberFlags());

        CommandNode equation = precision.onlyChild(nodes);
        assertEquals("equation", equation.name());
        assertEquals(2, equation.flags() & 3);
        assertTrue((equation.flags() & 4) != 0);
        assertEquals(5, equation.argumentType());
        assertEquals(2, equation.stringType());

        CommandNode debug = nodes.get(graphChildren.get("debug"));
        Map<String, Integer> debugChildren = debug.children().stream()
                .collect(Collectors.toMap(index -> nodes.get(index).name(), index -> index));
        assertTrue(debugChildren.keySet().containsAll(List.of("triangle", "axes", "packets")));
    }

    @Test
    void chunkBatchPacketsSerializePaper12111Payloads() {
        ByteBuf start = new ClientBoundChunkBatchStartPacket().toByteBuf();
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_CHUNK_BATCH_START, VarIntCodec.read(start));
        assertEquals(0, start.readableBytes());

        ByteBuf finished = new ClientBoundChunkBatchFinishedPacket(9).toByteBuf();
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_CHUNK_BATCH_FINISHED, VarIntCodec.read(finished));
        assertEquals(9, VarIntCodec.read(finished));
        assertEquals(0, finished.readableBytes());
    }

    @Test
    void playerInfoUpdateSerializesSingleOfflineCreativeProfile() {
        LoginProfile profile = LoginProfile.offline("Steve");
        ByteBuf packet = new ClientBoundPlayerInfoUpdatePacket(0xFF, List.of(
                new ClientBoundPlayerInfoUpdatePacket.Entry(profile, null, 1, true, 0, null, 0, true))).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_PLAYER_INFO_UPDATE, VarIntCodec.read(packet));
        assertEquals(0xFF, packet.readUnsignedByte());
        assertEquals(1, VarIntCodec.read(packet));
        assertEquals(profile.uuid(), PacketCodec.readUuid(packet));
        assertEquals("Steve", PacketCodec.readString(packet, 16));
        assertEquals(0, VarIntCodec.read(packet));
        assertEquals(false, packet.readBoolean());
        assertEquals(1, VarIntCodec.read(packet));
        assertEquals(true, packet.readBoolean());
        assertEquals(0, VarIntCodec.read(packet));
        assertEquals(false, packet.readBoolean());
        assertEquals(0, VarIntCodec.read(packet));
        assertEquals(true, packet.readBoolean());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void loginSerializesMinimalOverworldSpawnInfo() {
        ByteBuf packet = new ClientBoundLoginPacket(99, false, List.of("minecraft:overworld"), 8,
                ServerConfig.defaults().getViewDistance(), ServerConfig.defaults().getSimulationDistance(), false, true, false,
                new CommonPlayerSpawnInfo(0, "minecraft:overworld", 0L, 1, -1, false, true, null, 0, 63), false).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_LOGIN, VarIntCodec.read(packet));
        assertEquals(99, packet.readInt());
        assertEquals(false, packet.readBoolean());
        assertEquals(1, VarIntCodec.read(packet));
        assertEquals("minecraft:overworld", PacketCodec.readString(packet, 32767));
        assertEquals(8, VarIntCodec.read(packet));
        assertEquals(ServerConfig.defaults().getViewDistance(), VarIntCodec.read(packet));
        assertEquals(ServerConfig.defaults().getSimulationDistance(), VarIntCodec.read(packet));
        assertEquals(false, packet.readBoolean());
        assertEquals(true, packet.readBoolean());
        assertEquals(false, packet.readBoolean());
        assertEquals(0, VarIntCodec.read(packet));
        assertEquals("minecraft:overworld", PacketCodec.readString(packet, 32767));
        assertEquals(0L, packet.readLong());
        assertEquals(1, packet.readByte());
        assertEquals(-1, packet.readByte());
        assertEquals(false, packet.readBoolean());
        assertEquals(true, packet.readBoolean());
        assertEquals(false, packet.readBoolean());
        assertEquals(0, VarIntCodec.read(packet));
        assertEquals(63, VarIntCodec.read(packet));
        assertEquals(false, packet.readBoolean());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void playerAbilitiesSerializesCreativeFlyingFlagsAndSpeeds() {
        ByteBuf packet = new ClientBoundPlayerAbilitiesPacket(0x0F, 0.05F, 0.1F).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_PLAYER_ABILITIES, VarIntCodec.read(packet));
        assertEquals(0x0F, packet.readUnsignedByte());
        assertEquals(0.05F, packet.readFloat());
        assertEquals(0.1F, packet.readFloat());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void defaultSpawnPositionSerializesGlobalPosAndRotation() {
        ByteBuf packet = new ClientBoundDefaultSpawnPositionPacket(new GlobalPosition("minecraft:overworld", 1, 65, -2),
                90.0F, 15.0F).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_DEFAULT_SPAWN_POSITION, VarIntCodec.read(packet));
        assertEquals("minecraft:overworld", PacketCodec.readString(packet, 32767));
        long expectedBlockPos = ((1 & 67108863L) << 38) | (65 & 4095L) | ((-2 & 67108863L) << 12);
        assertEquals(expectedBlockPos, packet.readLong());
        assertEquals(90.0F, packet.readFloat());
        assertEquals(15.0F, packet.readFloat());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void playerPositionSerializesTeleportIdAbsolutePositionAndEmptyRelativeMask() {
        ByteBuf packet = new ClientBoundPlayerPositionPacket(5, 10.5, 80.0, -12.25, 0.0, 0.0, 0.0,
                180.0F, 30.0F, 0).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_PLAYER_POSITION, VarIntCodec.read(packet));
        assertEquals(5, VarIntCodec.read(packet));
        assertEquals(10.5, packet.readDouble());
        assertEquals(80.0, packet.readDouble());
        assertEquals(-12.25, packet.readDouble());
        assertEquals(0.0, packet.readDouble());
        assertEquals(0.0, packet.readDouble());
        assertEquals(0.0, packet.readDouble());
        assertEquals(180.0F, packet.readFloat());
        assertEquals(30.0F, packet.readFloat());
        assertEquals(0, packet.readInt());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void gameEventSerializesUnsignedByteTypeAndFloatParameter() {
        ByteBuf packet = new ClientBoundGameEventPacket(13, 0.25F).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_GAME_EVENT, VarIntCodec.read(packet));
        assertEquals(13, packet.readUnsignedByte());
        assertEquals(0.25F, packet.readFloat());
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void initializeBorderSerializesPaper12111Fields() {
        ByteBuf packet = new ClientBoundInitializeBorderPacket(1.5, -2.5, 10.0, 20.0, 300L, 29999984, 5, 15).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_INITIALIZE_BORDER, VarIntCodec.read(packet));
        assertEquals(1.5, packet.readDouble());
        assertEquals(-2.5, packet.readDouble());
        assertEquals(10.0, packet.readDouble());
        assertEquals(20.0, packet.readDouble());
        assertEquals(300L, readVarLong(packet));
        assertEquals(29999984, VarIntCodec.read(packet));
        assertEquals(5, VarIntCodec.read(packet));
        assertEquals(15, VarIntCodec.read(packet));
        assertEquals(0, packet.readableBytes());
    }

    @Test
    void chunkCacheAndTimePacketsSerializePrimitiveFields() {
        ByteBuf center = new ClientBoundSetChunkCacheCenterPacket(-2, 3).toByteBuf();
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_CHUNK_CACHE_CENTER, VarIntCodec.read(center));
        assertEquals(-2, VarIntCodec.read(center));
        assertEquals(3, VarIntCodec.read(center));
        assertEquals(0, center.readableBytes());

        ByteBuf radius = new ClientBoundSetChunkCacheRadiusPacket(8).toByteBuf();
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_CHUNK_CACHE_RADIUS, VarIntCodec.read(radius));
        assertEquals(8, VarIntCodec.read(radius));
        assertEquals(0, radius.readableBytes());

        ByteBuf simulation = new ClientBoundSetSimulationDistancePacket(6).toByteBuf();
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_SIMULATION_DISTANCE, VarIntCodec.read(simulation));
        assertEquals(6, VarIntCodec.read(simulation));
        assertEquals(0, simulation.readableBytes());

        ByteBuf time = new ClientBoundSetTimePacket(100L, 200L, false).toByteBuf();
        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_SET_TIME, VarIntCodec.read(time));
        assertEquals(100L, time.readLong());
        assertEquals(200L, time.readLong());
        assertEquals(false, time.readBoolean());
        assertEquals(0, time.readableBytes());
    }

    @Test
    void emptyLevelChunkWithLightSerializesAirSectionsAndEmptyLightData() {
        ByteBuf packet = new ClientBoundEmptyLevelChunkWithLightPacket(-1, 2,
                new EmptyChunkPayload(24, Map.of(4, new long[37]), BlockStateIds.AIR, 57,
                        BitSet.valueOf(new long[]{(1L << 26) - 1}))).toByteBuf();

        assertEquals(ProtocolRegistry.Play.CLIENTBOUND_LEVEL_CHUNK_WITH_LIGHT, VarIntCodec.read(packet));
        assertEquals(-1, packet.readInt());
        assertEquals(2, packet.readInt());
        assertEquals(1, VarIntCodec.read(packet));
        assertEmptyHeightmap(packet, 4);
        assertEquals(24 * 6, VarIntCodec.read(packet));
        for (int i = 0; i < 24; i++) {
            assertEquals(0, packet.readShort());
            assertEquals(0, packet.readUnsignedByte());
            assertEquals(BlockStateIds.AIR, VarIntCodec.read(packet));
            assertEquals(0, packet.readUnsignedByte());
            assertEquals(57, VarIntCodec.read(packet));
        }
        assertEquals(0, VarIntCodec.read(packet));
        assertEquals(0L, readSingleLongBitSet(packet));
        assertEquals(0L, readSingleLongBitSet(packet));
        assertEquals(0L, readSingleLongBitSet(packet));
        assertEquals((1L << 26) - 1L, readSingleLongBitSet(packet));
        assertEquals(0, VarIntCodec.read(packet));
        assertEquals(0, VarIntCodec.read(packet));
        assertEquals(0, packet.readableBytes());
    }

    private static void assertEmptyHeightmap(ByteBuf packet, int expectedTypeId) {
        assertEquals(expectedTypeId, VarIntCodec.read(packet));
        assertEquals(37, VarIntCodec.read(packet));
        for (int i = 0; i < 37; i++) {
            assertEquals(0L, packet.readLong());
        }
    }

    private static long readSingleLongBitSet(ByteBuf packet) {
        int length = VarIntCodec.read(packet);
        if (length == 0) {
            return 0L;
        }
        assertEquals(1, length);
        return packet.readLong();
    }

    private static long readVarLong(ByteBuf packet) {
        long result = 0;
        int shift = 0;
        for (int i = 0; i < VarIntCodec.MAX_LONG_BYTES; i++) {
            byte current = packet.readByte();
            result |= (long) (current & 0x7F) << shift;
            if ((current & 0x80) == 0) {
                return result;
            }
            shift += 7;
        }
        throw new AssertionError("VarLong is too large");
    }

    private static CommandNode readCommandNode(ByteBuf packet) {
        int flags = packet.readUnsignedByte();
        int childCount = VarIntCodec.read(packet);
        java.util.ArrayList<Integer> children = new java.util.ArrayList<>(childCount);
        for (int i = 0; i < childCount; i++) {
            children.add(VarIntCodec.read(packet));
        }
        int type = flags & 3;
        String name = null;
        int argumentType = -1;
        int numberFlags = -1;
        int stringType = -1;
        if (type == 1) {
            name = PacketCodec.readString(packet, 32767);
        } else if (type == 2) {
            name = PacketCodec.readString(packet, 32767);
            argumentType = VarIntCodec.read(packet);
            if (argumentType == 3) {
                numberFlags = packet.readUnsignedByte();
            } else if (argumentType == 5) {
                stringType = VarIntCodec.read(packet);
            }
        }
        return new CommandNode(flags, children, name, argumentType, numberFlags, stringType);
    }

    private record CommandNode(int flags, List<Integer> children, String name, int argumentType, int numberFlags, int stringType) {
        private CommandNode onlyChild(List<CommandNode> nodes) {
            assertEquals(1, children.size());
            return nodes.get(children.getFirst());
        }
    }
}
