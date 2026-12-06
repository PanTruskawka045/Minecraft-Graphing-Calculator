package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

import java.util.Collection;
import java.util.List;

public record ClientBoundRemoveEntitiesPacket(List<Integer> entityIds) implements ClientBoundPacket {
    public ClientBoundRemoveEntitiesPacket(Collection<Integer> entityIds) {
        this(List.copyOf(entityIds));
    }

    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_REMOVE_ENTITIES;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, entityIds.size());
        for (Integer entityId : entityIds) {
            VarIntCodec.write(out, entityId);
        }
    }
}
