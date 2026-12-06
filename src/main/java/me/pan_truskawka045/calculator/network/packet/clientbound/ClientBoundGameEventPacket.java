package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public record ClientBoundGameEventPacket(int typeId, float param) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_GAME_EVENT;
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeByte(typeId);
        out.writeFloat(param);
    }
}
