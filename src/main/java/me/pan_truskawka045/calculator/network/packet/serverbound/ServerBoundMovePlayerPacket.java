package me.pan_truskawka045.calculator.network.packet.serverbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public record ServerBoundMovePlayerPacket(
        double x,
        double y,
        double z,
        float yaw,
        float pitch,
        boolean onGround,
        boolean horizontalCollision
) implements ServerBoundPacket {
    public static ServerBoundMovePlayerPacket deserialize(
            int packetId,
            ByteBuf in,
            double currentX,
            double currentY,
            double currentZ,
            float currentYaw,
            float currentPitch
    ) {
        double x = currentX;
        double y = currentY;
        double z = currentZ;
        float yaw = currentYaw;
        float pitch = currentPitch;

        if (packetId == ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_POS
            || packetId == ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_POS_ROT) {
            x = in.readDouble();
            y = in.readDouble();
            z = in.readDouble();
        }
        if (packetId == ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_POS_ROT
            || packetId == ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_ROT) {
            yaw = in.readFloat();
            pitch = in.readFloat();
        }
        int flags = in.readUnsignedByte();
        ServerBoundPacket.ensureFullyRead(in, "move-player");
        return new ServerBoundMovePlayerPacket(x, y, z, yaw, pitch, (flags & 0x01) != 0, (flags & 0x02) != 0);
    }

    public static boolean isMovePlayerPacket(int packetId) {
        return packetId == ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_POS
               || packetId == ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_POS_ROT
               || packetId == ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_ROT
               || packetId == ProtocolRegistry.Play.SERVERBOUND_MOVE_PLAYER_STATUS_ONLY;
    }
}
