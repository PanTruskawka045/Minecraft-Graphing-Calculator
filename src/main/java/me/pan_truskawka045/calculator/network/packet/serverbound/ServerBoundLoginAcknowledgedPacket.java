package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;

public final class ServerBoundLoginAcknowledgedPacket implements ServerBoundPacket {
    public static ServerBoundLoginAcknowledgedPacket deserialize(ByteBuf in) {
        ServerBoundPacket.ensureFullyRead(in, "login-acknowledged");
        return new ServerBoundLoginAcknowledgedPacket();
    }
}
