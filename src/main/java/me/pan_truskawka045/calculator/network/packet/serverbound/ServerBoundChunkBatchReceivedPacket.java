package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;

public record ServerBoundChunkBatchReceivedPacket(float desiredChunksPerTick) implements ServerBoundPacket {
    public static ServerBoundChunkBatchReceivedPacket deserialize(ByteBuf in) {
        ServerBoundChunkBatchReceivedPacket packet = new ServerBoundChunkBatchReceivedPacket(in.readFloat());
        ServerBoundPacket.ensureFullyRead(in, "chunk-batch-received");
        return packet;
    }
}
