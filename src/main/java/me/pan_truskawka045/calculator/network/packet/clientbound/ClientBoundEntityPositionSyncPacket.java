package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.payload.PacketPayloads;
import org.joml.Vector3d;

public record ClientBoundEntityPositionSyncPacket(Entity entity, double velocityX, double velocityY,
                                                 double velocityZ, boolean onGround) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_ENTITY_POSITION_SYNC;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, entity.entityId());
        Vector3d position = entity.position();
        PacketPayloads.writeVec3(out, position.x, position.y, position.z);
        PacketPayloads.writeVec3(out, velocityX, velocityY, velocityZ);
        out.writeFloat(entity.yaw());
        out.writeFloat(entity.pitch());
        out.writeBoolean(onGround);
    }
}
