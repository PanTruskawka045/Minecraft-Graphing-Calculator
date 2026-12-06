package me.pan_truskawka045.calculator.network.scene;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScenePacketBatcherTest {
    @Test
    void partitionsPacketsByConfiguredBatchSize() {
        List<ByteBuf> packets = List.of(Unpooled.buffer(), Unpooled.buffer(), Unpooled.buffer(), Unpooled.buffer(), Unpooled.buffer());

        List<List<ByteBuf>> batches = new ScenePacketBatcher(2).batches(packets);

        assertEquals(3, batches.size());
        assertEquals(2, batches.get(0).size());
        assertEquals(2, batches.get(1).size());
        assertEquals(1, batches.get(2).size());
    }

    @Test
    void rejectsInvalidBatchSize() {
        assertThrows(IllegalArgumentException.class, () -> new ScenePacketBatcher(0));
    }
}
