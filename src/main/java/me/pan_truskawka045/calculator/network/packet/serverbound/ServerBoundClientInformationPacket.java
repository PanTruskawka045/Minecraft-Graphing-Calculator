package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;

public final class ServerBoundClientInformationPacket implements ServerBoundPacket {
    public static ServerBoundClientInformationPacket deserialize(ByteBuf in) {
        in.skipBytes(in.readableBytes());
        return new ServerBoundClientInformationPacket();
    }
}
