package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;

public record ServerBoundChatCommandPacket(String command) implements ServerBoundPacket {
    public static ServerBoundChatCommandPacket deserialize(ByteBuf in) {
        ServerBoundChatCommandPacket packet = new ServerBoundChatCommandPacket(PacketCodec.readString(in, 32767));
        ServerBoundPacket.ensureFullyRead(in, "chat-command");
        return packet;
    }
}
