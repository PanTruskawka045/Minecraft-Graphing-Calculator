package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;

public abstract class AbstractClientBoundPacket implements ClientBoundPacket {
    @Override
    public final ByteBuf toByteBuf() {
        return ClientBoundPacket.super.toByteBuf();
    }
}
