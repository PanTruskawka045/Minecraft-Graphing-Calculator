package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.network.registry.EntityTypeIds;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.payload.PacketPayloads;
import org.joml.Vector3d;

public record ClientBoundAddEntityPacket(Entity entity, double velocityX, double velocityY, double velocityZ,
                                        float headYaw, int data) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_ADD_ENTITY;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, entity.entityId());
        PacketCodec.writeUuid(out, entity.uuid());
        VarIntCodec.write(out, EntityTypeIds.idFor(entity.type()));
        Vector3d position = entity.position();
        out.writeDouble(position.x);
        out.writeDouble(position.y);
        out.writeDouble(position.z);
        PacketPayloads.writeLpVec3(out, velocityX, velocityY, velocityZ);
        out.writeByte(PacketPayloads.packDegrees(entity.pitch()));
        out.writeByte(PacketPayloads.packDegrees(entity.yaw()));
        out.writeByte(PacketPayloads.packDegrees(headYaw));
        VarIntCodec.write(out, data);
    }
}
