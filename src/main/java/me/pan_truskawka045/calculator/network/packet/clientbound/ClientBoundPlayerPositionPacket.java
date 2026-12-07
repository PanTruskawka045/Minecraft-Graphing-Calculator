package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.payload.PacketPayloads;

public record ClientBoundPlayerPositionPacket(int teleportId, double x, double y, double z,
                                              double velocityX, double velocityY, double velocityZ,
                                              float yaw, float pitch, int relativeFlags) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_PLAYER_POSITION;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, teleportId);
        PacketPayloads.writeVec3(out, x, y, z);
        PacketPayloads.writeVec3(out, velocityX, velocityY, velocityZ);
        out.writeFloat(yaw);
        out.writeFloat(pitch);
        out.writeInt(relativeFlags);
    }
}
