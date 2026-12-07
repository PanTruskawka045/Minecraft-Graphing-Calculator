package me.pan_truskawka045.calculator.network.packet.payload;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.Packet;

public record CommonPlayerSpawnInfo(int dimensionType, String dimension, long seed, int gameMode,
                                    int previousGameMode, boolean debug, boolean flat,
                                    GlobalPosition lastDeathPosition, int portalCooldown, int seaLevel) implements Packet {
    @Override
    public void serialize(ByteBuf out) {
        VarIntCodec.write(out, dimensionType);
        PacketCodec.writeResourceKey(out, dimension);
        out.writeLong(seed);
        out.writeByte(gameMode);
        out.writeByte(previousGameMode);
        out.writeBoolean(debug);
        out.writeBoolean(flat);
        out.writeBoolean(lastDeathPosition != null);
        if (lastDeathPosition != null) {
            lastDeathPosition.serialize(out);
        }
        VarIntCodec.write(out, portalCooldown);
        VarIntCodec.write(out, seaLevel);
    }
}
