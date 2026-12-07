package me.pan_truskawka045.calculator.network.packet.clientbound;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.ProtocolRegistry;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.payload.CommonPlayerSpawnInfo;

import java.util.List;

public record ClientBoundLoginPacket(int playerEntityId, boolean hardcore, List<String> dimensions,
                                    int maxPlayers, int viewDistance, int simulationDistance,
                                    boolean reducedDebugInfo, boolean showDeathScreen, boolean limitedCrafting,
                                    CommonPlayerSpawnInfo spawnInfo, boolean enforcesSecureChat) implements ClientBoundPacket {
    public ClientBoundLoginPacket {
        dimensions = List.copyOf(dimensions);
    }

    @Override
    public int packetId() {
        return ProtocolRegistry.Play.CLIENTBOUND_LOGIN;
    }

    @Override
    public void serialize(ByteBuf out) {
        out.writeInt(playerEntityId);
        out.writeBoolean(hardcore);
        VarIntCodec.write(out, dimensions.size());
        for (String dimension : dimensions) {
            PacketCodec.writeResourceKey(out, dimension);
        }
        VarIntCodec.write(out, maxPlayers);
        VarIntCodec.write(out, viewDistance);
        VarIntCodec.write(out, simulationDistance);
        out.writeBoolean(reducedDebugInfo);
        out.writeBoolean(showDeathScreen);
        out.writeBoolean(limitedCrafting);
        spawnInfo.serialize(out);
        out.writeBoolean(enforcesSecureChat);
    }
}
