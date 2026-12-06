package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.payload.PacketPayloads;
import me.pan_truskawka045.calculator.server.ServerConfig;

public record ClientBoundLoginPacket(ServerConfig config, int playerEntityId) implements ClientBoundPacket {
    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_LOGIN;
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeInt(playerEntityId);
        out.writeBoolean(false);
        VarIntCodec.write(out, 1);
        PacketCodec.writeResourceKey(out, "minecraft:overworld");
        VarIntCodec.write(out, 8);
        VarIntCodec.write(out, Math.max(1, config.getViewDistance()));
        VarIntCodec.write(out, Math.max(1, config.getSimulationDistance()));
        out.writeBoolean(false);
        out.writeBoolean(true);
        out.writeBoolean(false);
        PacketPayloads.writeCommonPlayerSpawnInfo(out);
        out.writeBoolean(false);
    }
}
