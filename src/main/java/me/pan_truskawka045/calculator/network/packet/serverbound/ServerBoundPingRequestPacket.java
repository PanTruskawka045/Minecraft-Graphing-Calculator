package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;

public record ServerBoundPingRequestPacket(long payload) implements ServerBoundPacket {
    public static ServerBoundPingRequestPacket deserialize(ByteBuf in) {
        ServerBoundPingRequestPacket packet = new ServerBoundPingRequestPacket(in.readLong());
        ServerBoundPacket.ensureFullyRead(in, "ping-request");
        return packet;
    }
}
