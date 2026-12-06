package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public record ServerBoundAcceptTeleportationPacket(int teleportId) implements ServerBoundPacket {
    public static ServerBoundAcceptTeleportationPacket deserialize(ByteBuf in) {
        ServerBoundAcceptTeleportationPacket packet = new ServerBoundAcceptTeleportationPacket(VarIntCodec.read(in));
        ServerBoundPacket.ensureFullyRead(in, "accept-teleportation");
        return packet;
    }
}
