package me.pan_truskawka045.calculator.network.codec;

import io.netty.buffer.Unpooled;
import me.pan_truskawka045.calculator.network.connection.LoginProfile;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.BitSet;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PacketCodecTest {
    @Test
    void roundTripsStringAndUuid() {
        var buf = Unpooled.buffer();
        UUID uuid = UUID.randomUUID();
        PacketCodec.writeString(buf, "graph");
        PacketCodec.writeUuid(buf, uuid);

        assertEquals("graph", PacketCodec.readString(buf, 32));
        assertEquals(uuid, PacketCodec.readUuid(buf));
    }

    @Test
    void writesOfflineGameProfileWithEmptyProperties() {
        var buf = Unpooled.buffer();
        LoginProfile profile = LoginProfile.offline("Steve");

        PacketCodec.writeGameProfile(buf, profile);

        assertEquals(profile.uuid(), PacketCodec.readUuid(buf));
        assertEquals("Steve", PacketCodec.readString(buf, 16));
        assertEquals(0, VarIntCodec.read(buf));
    }

    @Test
    void roundTripsInstantAndFixedBitSet() {
        var buf = Unpooled.buffer();
        Instant instant = Instant.ofEpochMilli(123456789L);
        BitSet bitSet = new BitSet();
        bitSet.set(0);
        bitSet.set(19);

        PacketCodec.writeInstant(buf, instant);
        PacketCodec.writeFixedBitSet(buf, bitSet, 20);

        assertEquals(instant, PacketCodec.readInstant(buf));
        assertEquals(bitSet, PacketCodec.readFixedBitSet(buf, 20));
        assertEquals(0, buf.readableBytes());
    }
}
