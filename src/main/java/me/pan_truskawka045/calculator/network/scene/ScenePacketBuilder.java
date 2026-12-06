package me.pan_truskawka045.calculator.network.scene;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientboundPlayPackets;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class ScenePacketBuilder {
    public List<ByteBuf> spawnPackets(Collection<? extends Entity> entities) {
        List<ByteBuf> packets = new ArrayList<>();
        for (Entity entity : entities) {
            packets.add(ClientboundPlayPackets.addEntity(entity));
            packets.add(ClientboundPlayPackets.entityData(entity));
        }
        return List.copyOf(packets);
    }

    public ByteBuf removePacket(Collection<Integer> entityIds) {
        return ClientboundPlayPackets.removeEntities(entityIds);
    }
}
