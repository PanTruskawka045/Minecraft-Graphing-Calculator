package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;

public record ClientBoundDefaultSpawnPositionPacket(int x, int y, int z, float yaw,
                                                    float pitch) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_SET_DEFAULT_SPAWN_POSITION;
    }

    @Override
    public void serialize(ByteBuf out) {
        PacketCodec.writeResourceKey(out, "minecraft:overworld");
        PacketCodec.writeBlockPos(out, x, y, z);
        out.writeFloat(yaw);
        out.writeFloat(pitch);
    }
}
