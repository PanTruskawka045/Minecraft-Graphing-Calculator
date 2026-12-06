package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public record ClientBoundSetTimePacket(long gameTime, long dayTime, boolean tickDayTime) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_SET_TIME;
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeLong(gameTime);
        out.writeLong(dayTime);
        out.writeBoolean(tickDayTime);
    }
}
