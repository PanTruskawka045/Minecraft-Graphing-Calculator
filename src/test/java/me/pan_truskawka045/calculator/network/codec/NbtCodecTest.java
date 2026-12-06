package me.pan_truskawka045.calculator.network.codec;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertThrows;

class NbtCodecTest {
    @Test
    void rejectsOversizedListLengthBeforeAllocatingElements() {
        ByteBuf payload = Unpooled.buffer();
        payload.writeByte(10);
        payload.writeByte(9);
        writeUtf(payload, "items");
        payload.writeByte(1);
        payload.writeInt(16_385);

        assertThrows(IllegalArgumentException.class, () -> NbtCodec.readOptionalRootCompound(payload));
    }

    @Test
    void rejectsExcessiveCompoundNesting() {
        ByteBuf payload = Unpooled.buffer();
        payload.writeByte(10);
        for (int i = 0; i < 34; i++) {
            payload.writeByte(10);
            writeUtf(payload, "child");
        }
        for (int i = 0; i < 34; i++) {
            payload.writeByte(0);
        }

        assertThrows(IllegalArgumentException.class, () -> NbtCodec.readOptionalRootCompound(payload));
    }

    private static void writeUtf(ByteBuf out, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        out.writeShort(bytes.length);
        out.writeBytes(bytes);
    }
}
