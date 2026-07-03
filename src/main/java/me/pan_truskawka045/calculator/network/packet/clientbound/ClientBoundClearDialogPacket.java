package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;

public record ClientBoundClearDialogPacket(int packetId) implements ClientBoundPacket {
    @Override
    public void serialize(ByteBuf out) {
    }
}
