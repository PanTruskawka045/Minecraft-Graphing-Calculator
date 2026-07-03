package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;

public interface ServerBoundPacket {
    static void ensureFullyRead(ByteBuf in, String packetName) {
        if (in.readableBytes() != 0) {
            throw new IllegalArgumentException("Unexpected trailing " + packetName + " bytes: " + in.readableBytes());
        }
    }
}
