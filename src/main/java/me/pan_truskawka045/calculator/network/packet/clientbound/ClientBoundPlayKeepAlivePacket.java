package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public record ClientBoundPlayKeepAlivePacket(long id) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_KEEP_ALIVE;
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeLong(id);
    }
}
