package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ServerBoundIntentionPacket(int protocol, String host, int port,
                                         int nextState) implements ServerBoundPacket {
    public static ServerBoundIntentionPacket deserialize(ByteBuf in) {
        ServerBoundIntentionPacket packet = new ServerBoundIntentionPacket(
                VarIntCodec.read(in),
                PacketCodec.readString(in, 255),
                in.readUnsignedShort(),
                VarIntCodec.read(in)
        );
        ServerBoundPacket.ensureFullyRead(in, "intention");
        return packet;
    }
}
