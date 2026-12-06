package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;

import java.util.UUID;

public record ServerBoundHelloPacket(String name, UUID uuid) implements ServerBoundPacket {
    public static ServerBoundHelloPacket deserialize(ByteBuf in) {
        String name = PacketCodec.readString(in, 16);
        UUID uuid = in.readableBytes() >= 16 ? PacketCodec.readUuid(in) : null;
        ServerBoundHelloPacket packet = new ServerBoundHelloPacket(name, uuid);
        ServerBoundPacket.ensureFullyRead(in, "hello");
        return packet;
    }
}
