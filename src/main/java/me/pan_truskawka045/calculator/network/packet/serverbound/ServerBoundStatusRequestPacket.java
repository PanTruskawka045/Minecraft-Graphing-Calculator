package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;

public final class ServerBoundStatusRequestPacket implements ServerBoundPacket {
    public static ServerBoundStatusRequestPacket deserialize(ByteBuf in) {
        ServerBoundPacket.ensureFullyRead(in, "status-request");
        return new ServerBoundStatusRequestPacket();
    }
}
