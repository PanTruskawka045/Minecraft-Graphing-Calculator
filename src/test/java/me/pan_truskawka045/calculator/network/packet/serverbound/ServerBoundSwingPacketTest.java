package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServerBoundSwingPacketTest {
    @Test
    void decodesHandsAndRejectsUnknownValues() {
        ByteBuf in = Unpooled.buffer();
        try {
            VarIntCodec.write(in, 0);
            assertEquals(0, ServerBoundSwingPacket.deserialize(in).hand());
            VarIntCodec.write(in, 1);
            assertEquals(1, ServerBoundSwingPacket.deserialize(in).hand());
            VarIntCodec.write(in, 2);
            assertThrows(IllegalArgumentException.class, () -> ServerBoundSwingPacket.deserialize(in));
        } finally {
            in.release();
        }
    }
}
