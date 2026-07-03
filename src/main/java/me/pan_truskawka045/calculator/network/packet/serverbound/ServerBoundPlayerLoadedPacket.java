package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;

public final class ServerBoundPlayerLoadedPacket implements ServerBoundPacket {
    public static ServerBoundPlayerLoadedPacket deserialize(ByteBuf in) {
        ServerBoundPacket.ensureFullyRead(in, "player-loaded");
        return new ServerBoundPlayerLoadedPacket();
    }
}
