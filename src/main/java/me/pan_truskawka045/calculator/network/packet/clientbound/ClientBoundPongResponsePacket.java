package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public record ClientBoundPongResponsePacket(long payload) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Status.CLIENTBOUND_PONG_RESPONSE;
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeLong(payload);
    }
}
