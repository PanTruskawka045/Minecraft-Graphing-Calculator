package me.pan_truskawka045.calculator.network.codec;

import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VarIntCodecTest {
    @Test
    void roundTripsCommonValues() {
        int[] values = {0, 1, 2, 127, 128, 255, 25565, 2_147_483_647};
        for (int value : values) {
            var buf = Unpooled.buffer();
            VarIntCodec.write(buf, value);
            assertEquals(value, VarIntCodec.read(buf));
        }
    }
}
