package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.packet.payload.GlobalPosition;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public record ClientBoundDefaultSpawnPositionPacket(GlobalPosition position, float yaw,
                                                    float pitch) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_SET_DEFAULT_SPAWN_POSITION;
    }

    @Override
    public void serialize(ByteBuf out) {
        position.serialize(out);
        out.writeFloat(yaw);
        out.writeFloat(pitch);
    }
}
