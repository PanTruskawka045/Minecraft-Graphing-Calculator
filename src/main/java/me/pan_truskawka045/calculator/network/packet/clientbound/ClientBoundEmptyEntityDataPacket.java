package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ClientBoundEmptyEntityDataPacket(int entityId) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_SET_ENTITY_DATA;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, entityId);
        out.writeByte(255);
    }
}
