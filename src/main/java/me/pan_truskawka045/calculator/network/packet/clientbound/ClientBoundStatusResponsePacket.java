package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public record ClientBoundStatusResponsePacket(String json) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Status.CLIENTBOUND_STATUS_RESPONSE;
    }

    @Override
    public void serialize(ByteBuf out) {
        PacketCodec.writeString(out, json);
    }
}
