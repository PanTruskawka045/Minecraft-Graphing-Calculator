package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.VarIntCodec;

public record ClientBoundAnimatePacket(int entityId, int action) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_ANIMATE;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, entityId);
        out.writeByte(action);
    }
}
