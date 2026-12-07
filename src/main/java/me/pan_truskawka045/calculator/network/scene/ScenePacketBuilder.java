package me.pan_truskawka045.calculator.network.scene;

import me.pan_truskawka045.calculator.entity.Entity;
import me.pan_truskawka045.calculator.entity.TextDisplayEntity;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundAddEntityPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundEntityDataPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundPacket;
import me.pan_truskawka045.calculator.network.packet.clientbound.ClientBoundRemoveEntitiesPacket;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class ScenePacketBuilder {
    public List<ClientBoundPacket> spawnPackets(Collection<? extends Entity> entities) {
        List<ClientBoundPacket> packets = new ArrayList<>();
        for (Entity entity : entities) {
            packets.add(new ClientBoundAddEntityPacket(entity, 0.0, 0.0, 0.0, entity.yaw(), 0));
            int billboard = entity instanceof TextDisplayEntity display ? display.billboard() : TextDisplayEntity.BILLBOARD_FIXED;
            packets.add(new ClientBoundEntityDataPacket(entity, billboard, -1, 1.0f, 200, 0.1f));
        }
        return List.copyOf(packets);
    }

    public ClientBoundPacket removePacket(Collection<Integer> entityIds) {
        return new ClientBoundRemoveEntitiesPacket(entityIds);
    }
}
