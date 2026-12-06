package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.packet.payload.EmptyChunkPayload;

public record ClientBoundEmptyLevelChunkWithLightPacket(int chunkX, int chunkZ) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_LEVEL_CHUNK_WITH_LIGHT;
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeInt(chunkX);
        out.writeInt(chunkZ);
        EmptyChunkPayload.writeChunkData(out);
        EmptyChunkPayload.writeLightData(out);
    }
}
