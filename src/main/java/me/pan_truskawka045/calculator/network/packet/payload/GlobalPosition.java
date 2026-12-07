package me.pan_truskawka045.calculator.network.packet.payload;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.packet.Packet;

public record GlobalPosition(String dimension, int x, int y, int z) implements Packet {
    @Override
    public void serialize(ByteBuf out) {
        PacketCodec.writeResourceKey(out, dimension);
        PacketCodec.writeBlockPos(out, x, y, z);
    }
}
