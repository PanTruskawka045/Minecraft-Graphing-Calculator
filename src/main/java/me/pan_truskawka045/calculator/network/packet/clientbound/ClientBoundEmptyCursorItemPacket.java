package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public final class ClientBoundEmptyCursorItemPacket extends AbstractClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_SET_CURSOR_ITEM;
    }

    @Override
    public void serialize(ByteBuf out) {
        me.pan_truskawka045.calculator.network.packet.payload.PacketPayloads.writeEmptyItemStack(out);
    }
}
