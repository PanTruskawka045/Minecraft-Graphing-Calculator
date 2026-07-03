package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;

public final class ServerBoundFinishConfigurationPacket implements ServerBoundPacket {
    public static ServerBoundFinishConfigurationPacket deserialize(ByteBuf in) {
        ServerBoundPacket.ensureFullyRead(in, "finish-configuration");
        return new ServerBoundFinishConfigurationPacket();
    }
}
