package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ClientBoundSetChunkCacheRadiusPacket(int radius) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_SET_CHUNK_CACHE_RADIUS;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, radius);
    }
}
