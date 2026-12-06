package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public record ClientBoundPlayerInfoRemovePacket(List<UUID> profileIds) implements ClientBoundPacket {
    public ClientBoundPlayerInfoRemovePacket(Collection<UUID> profileIds) {
        this(List.copyOf(profileIds));
    }

    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_PLAYER_INFO_REMOVE;
    }

    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, profileIds.size());
        for (UUID profileId : profileIds) {
            PacketCodec.writeUuid(out, profileId);
        }
    }
}
