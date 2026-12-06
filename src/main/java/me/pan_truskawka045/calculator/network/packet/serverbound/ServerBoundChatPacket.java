package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

import java.time.Instant;

public record ServerBoundChatPacket(String message, Instant timestamp, long salt,
                                    boolean hasSignature) implements ServerBoundPacket {
    public static ServerBoundChatPacket deserialize(ByteBuf in) {
        String message = PacketCodec.readString(in, 256);
        Instant timestamp = PacketCodec.readInstant(in);
        long salt = in.readLong();
        boolean hasSignature = in.readBoolean();
        if (hasSignature) {
            in.skipBytes(256);
        }
        VarIntCodec.read(in);
        PacketCodec.readFixedBitSet(in, 20);
        in.readByte();
        ServerBoundPacket.ensureFullyRead(in, "chat");
        return new ServerBoundChatPacket(message, timestamp, salt, hasSignature);
    }
}
