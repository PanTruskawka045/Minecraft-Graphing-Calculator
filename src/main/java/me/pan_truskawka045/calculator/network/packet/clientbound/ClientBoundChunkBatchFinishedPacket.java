package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ClientBoundChunkBatchFinishedPacket(int batchSize) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_CHUNK_BATCH_FINISHED;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, batchSize);
    }
}
