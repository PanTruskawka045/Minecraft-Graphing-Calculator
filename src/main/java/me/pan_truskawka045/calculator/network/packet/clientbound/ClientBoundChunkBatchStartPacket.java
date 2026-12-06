package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public final class ClientBoundChunkBatchStartPacket extends AbstractClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_CHUNK_BATCH_START;
    }

    @Override
    public void serialize(ByteBuf out) {
    }
}
