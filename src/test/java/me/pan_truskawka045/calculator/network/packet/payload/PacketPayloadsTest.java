package me.pan_truskawka045.calculator.network.packet.payload;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PacketPayloadsTest {
    @Test
    void lpVectorEncodesZeroWithOneByteAndNonzeroAxesWithTheirScale() {
        ByteBuf out = Unpooled.buffer();
        try {
            PacketPayloads.writeLpVec3(out, 0, 0, 0);
            assertEquals(0, out.readByte());
            assertEquals(0, out.readableBytes());

            PacketPayloads.writeLpVec3(out, 1, 0, -1);
            assertEquals(6, out.readableBytes());
            long packed = out.readUnsignedShortLE() | (out.readUnsignedInt() << 16);
            assertEquals(1, packed & 7);
            assertEquals(32766, (packed >>> 3) & 0x7FFF);
            assertEquals(16383, (packed >>> 18) & 0x7FFF);
            assertEquals(0, (packed >>> 33) & 0x7FFF);

            PacketPayloads.writeLpVec3(out, 10, -5, 0);
            assertEquals(7, out.readableBytes());
            packed = out.readUnsignedShortLE() | (out.readUnsignedInt() << 16);
            assertEquals(6, packed & 7);
            assertEquals(32766, (packed >>> 3) & 0x7FFF);
            assertEquals(8192, (packed >>> 18) & 0x7FFF);
            assertEquals(16383, (packed >>> 33) & 0x7FFF);
            assertEquals(2, VarIntCodec.read(out));
            assertEquals(0, out.readableBytes());
        } finally {
            out.release();
        }
    }

    @Test
    void lpVectorRejectsNonFiniteAndOutOfRangeVelocities() {
        ByteBuf out = Unpooled.buffer();
        try {
            assertThrows(IllegalArgumentException.class, () -> PacketPayloads.writeLpVec3(out, Double.NaN, 0, 0));
            assertThrows(IllegalArgumentException.class, () -> PacketPayloads.writeLpVec3(out, Double.POSITIVE_INFINITY, 0, 0));
            assertThrows(IllegalArgumentException.class, () -> PacketPayloads.writeLpVec3(out, 2e10, 0, 0));
            assertEquals(0, out.readableBytes());
        } finally {
            out.release();
        }
    }
}
