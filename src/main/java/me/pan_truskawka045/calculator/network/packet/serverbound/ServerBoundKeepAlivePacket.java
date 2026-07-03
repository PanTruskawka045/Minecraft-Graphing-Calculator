package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;

public record ServerBoundKeepAlivePacket(long id) implements ServerBoundPacket {
    public static ServerBoundKeepAlivePacket deserialize(ByteBuf in) {
        ServerBoundKeepAlivePacket packet = new ServerBoundKeepAlivePacket(in.readLong());
        ServerBoundPacket.ensureFullyRead(in, "keep-alive");
        return packet;
    }
}
