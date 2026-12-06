package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.payload.PacketPayloads;

public record ClientBoundRotateHeadPacket(Entity entity) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_ROTATE_HEAD;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, entity.entityId());
        out.writeByte(PacketPayloads.packDegrees(entity.yaw()));
    }
}
