package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import me.pan_truskawka045.calculator.network.codec.NbtCodec;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.connection.LoginProfile;
import me.pan_truskawka045.calculator.network.packet.payload.CommonPlayerSpawnInfo;
import me.pan_truskawka045.calculator.network.packet.payload.EmptyChunkPayload;
import me.pan_truskawka045.calculator.network.packet.payload.GlobalPosition;
import org.junit.jupiter.api.Test;

import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClientBoundPacketDataTest {
    @Test
    void spawnInfoUsesProvidedWorldAndOptionalDeathPosition() {
        ByteBuf out = Unpooled.buffer();
        try {
            new CommonPlayerSpawnInfo(3, "custom:world", 42L, 2, 0, true, false,
                    new GlobalPosition("custom:death", 1, 2, 3), 9, 80).serialize(out);

            assertEquals(3, VarIntCodec.read(out));
            assertEquals("custom:world", PacketCodec.readString(out, 32767));
            assertEquals(42L, out.readLong());
            assertEquals(2, out.readByte());
            assertEquals(0, out.readByte());
            assertEquals(true, out.readBoolean());
            assertEquals(false, out.readBoolean());
            assertEquals(true, out.readBoolean());
            assertEquals("custom:death", PacketCodec.readString(out, 32767));
            assertEquals((1L << 38) | (3L << 12) | 2L, out.readLong());
            assertEquals(9, VarIntCodec.read(out));
            assertEquals(80, VarIntCodec.read(out));
            assertEquals(0, out.readableBytes());
        } finally {
            out.release();
        }
    }

    @Test
    void playerInfoWritesOnlySelectedActionsForEachEntry() {
        LoginProfile first = LoginProfile.offline("First");
        LoginProfile second = LoginProfile.offline("Second");
        ByteBuf out = new ClientBoundPlayerInfoUpdatePacket(0x10, List.of(
                new ClientBoundPlayerInfoUpdatePacket.Entry(first, null, 2, false, 17, null, 4, false),
                new ClientBoundPlayerInfoUpdatePacket.Entry(second, null, 3, true, 29, null, 8, true))).toByteBuf();
        try {
            VarIntCodec.read(out);
            assertEquals(0x10, out.readUnsignedByte());
            assertEquals(2, VarIntCodec.read(out));
            assertEquals(first.uuid(), PacketCodec.readUuid(out));
            assertEquals(17, VarIntCodec.read(out));
            assertEquals(second.uuid(), PacketCodec.readUuid(out));
            assertEquals(29, VarIntCodec.read(out));
            assertEquals(0, out.readableBytes());
        } finally {
            out.release();
        }
    }

    @Test
    void playerInfoEncodesProvidedPropertiesChatSessionAndDisplayName() {
        LoginProfile profile = new LoginProfile("Player", UUID.randomUUID(),
                List.of(new LoginProfile.Property("textures", "value", "signature")));
        UUID sessionId = UUID.randomUUID();
        ByteBuf out = new ClientBoundPlayerInfoUpdatePacket(0x23, List.of(
                new ClientBoundPlayerInfoUpdatePacket.Entry(profile,
                        new ClientBoundPlayerInfoUpdatePacket.ChatSession(sessionId, 123L, new byte[]{7}, new byte[]{9}),
                        0, false, 0, NbtCodec.compound(Map.of("text", NbtCodec.string("Display"))), 0, false))).toByteBuf();
        try {
            VarIntCodec.read(out);
            assertEquals(0x23, out.readUnsignedByte());
            assertEquals(1, VarIntCodec.read(out));
            assertEquals(profile.uuid(), PacketCodec.readUuid(out));
            assertEquals("Player", PacketCodec.readString(out, 16));
            assertEquals(1, VarIntCodec.read(out));
            assertEquals("textures", PacketCodec.readString(out, 32767));
            assertEquals("value", PacketCodec.readString(out, 32767));
            assertEquals(true, out.readBoolean());
            assertEquals("signature", PacketCodec.readString(out, 32767));
            assertEquals(true, out.readBoolean());
            assertEquals(sessionId, PacketCodec.readUuid(out));
            assertEquals(123L, out.readLong());
            assertEquals(1, VarIntCodec.read(out));
            assertEquals(7, out.readByte());
            assertEquals(1, VarIntCodec.read(out));
            assertEquals(9, out.readByte());
            assertEquals(true, out.readBoolean());
            assertEquals("Display", NbtCodec.stringValue(NbtCodec.readOptionalRootCompound(out), "text"));
            assertEquals(0, out.readableBytes());
        } finally {
            out.release();
        }
    }

    @Test
    void emptyChunkUsesProvidedSectionsHeightmapBiomeAndLightMask() {
        ByteBuf out = new ClientBoundEmptyLevelChunkWithLightPacket(3, 4,
                new EmptyChunkPayload(1, Map.of(2, new long[]{7}), 0, 3, BitSet.valueOf(new long[]{1}))).toByteBuf();
        try {
            VarIntCodec.read(out);
            assertEquals(3, out.readInt());
            assertEquals(4, out.readInt());
            assertEquals(1, VarIntCodec.read(out));
            assertEquals(2, VarIntCodec.read(out));
            assertEquals(1, VarIntCodec.read(out));
            assertEquals(7L, out.readLong());
            assertEquals(6, VarIntCodec.read(out));
            assertEquals(0, out.readShort());
            assertEquals(0, out.readByte());
            assertEquals(0, VarIntCodec.read(out));
            assertEquals(0, out.readByte());
            assertEquals(3, VarIntCodec.read(out));
            assertEquals(0, VarIntCodec.read(out));
            assertEquals(0, VarIntCodec.read(out));
            assertEquals(0, VarIntCodec.read(out));
            assertEquals(0, VarIntCodec.read(out));
            assertEquals(1, VarIntCodec.read(out));
            assertEquals(1L, out.readLong());
            assertEquals(0, VarIntCodec.read(out));
            assertEquals(0, VarIntCodec.read(out));
            assertEquals(0, out.readableBytes());
        } finally {
            out.release();
        }
    }

    @Test
    void serverDataIncludesTheProvidedIcon() {
        ByteBuf out = new ClientBoundServerDataPacket("M", new byte[]{7, 9}).toByteBuf();
        try {
            VarIntCodec.read(out);
            assertEquals(8, out.readUnsignedByte());
            assertEquals(1, out.readUnsignedShort());
            assertEquals('M', out.readByte());
            assertEquals(true, out.readBoolean());
            assertEquals(2, VarIntCodec.read(out));
            assertEquals(7, out.readByte());
            assertEquals(9, out.readByte());
            assertEquals(0, out.readableBytes());
        } finally {
            out.release();
        }
    }

    @Test
    void inventoryAndFeatureCountsComeFromTheProvidedData() {
        ByteBuf inventory = new ClientBoundEmptyPlayerInventoryMenuPacket(5, 7, 2).toByteBuf();
        ByteBuf features = new ClientBoundUpdateEnabledFeaturesPacket(List.of("custom:first", "custom:second")).toByteBuf();
        try {
            VarIntCodec.read(inventory);
            assertEquals(5, VarIntCodec.read(inventory));
            assertEquals(7, VarIntCodec.read(inventory));
            assertEquals(2, VarIntCodec.read(inventory));
            assertEquals(0, VarIntCodec.read(inventory));
            assertEquals(0, VarIntCodec.read(inventory));
            assertEquals(0, VarIntCodec.read(inventory));
            assertEquals(0, inventory.readableBytes());

            VarIntCodec.read(features);
            assertEquals(2, VarIntCodec.read(features));
            assertEquals("custom:first", PacketCodec.readString(features, 32767));
            assertEquals("custom:second", PacketCodec.readString(features, 32767));
            assertEquals(0, features.readableBytes());
        } finally {
            inventory.release();
            features.release();
        }
    }

    @Test
    void failedSerializationReleasesTheAllocatedBuffer() {
        AtomicReference<ByteBuf> buffer = new AtomicReference<>();
        ClientBoundPacket packet = new AbstractClientBoundPacket() {
            @Override
            public int packetId() {
                return 0;
            }

            @Override
            public void serialize(ByteBuf out) {
                buffer.set(out);
                throw new IllegalArgumentException("invalid packet data");
            }
        };

        assertThrows(IllegalArgumentException.class, packet::toByteBuf);
        assertEquals(0, buffer.get().refCnt());
    }
}
