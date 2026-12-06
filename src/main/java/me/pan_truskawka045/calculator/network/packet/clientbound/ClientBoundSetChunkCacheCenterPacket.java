package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ClientBoundSetChunkCacheCenterPacket(int chunkX, int chunkZ) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_SET_CHUNK_CACHE_CENTER;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, chunkX);
        VarIntCodec.write(out, chunkZ);
    }
}
