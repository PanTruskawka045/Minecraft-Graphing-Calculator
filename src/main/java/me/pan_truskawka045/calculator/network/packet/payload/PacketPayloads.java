package me.pan_truskawka045.calculator.network.packet.payload;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

public final class PacketPayloads {
    private PacketPayloads() {
    }

    public static void writeVarIntArray(ByteBuf out, int... values) {
        VarIntCodec.write(out, values.length);
        for (int value : values) {
            VarIntCodec.write(out, value);
        }
    }

    public static void writeFixedBitSet(ByteBuf out, int mask, int size) {
        int byteCount = (size + 7) / 8;
        for (int i = 0; i < byteCount; i++) {
            out.writeByte((mask >>> (i * 8)) & 0xFF);
        }
    }

    public static void writeCommonPlayerSpawnInfo(ByteBuf out) {
        VarIntCodec.write(out, 0);
        PacketCodec.writeResourceKey(out, "minecraft:overworld");
        out.writeLong(0L);
        out.writeByte(1);
        out.writeByte(-1);
        out.writeBoolean(false);
        out.writeBoolean(true);
        out.writeBoolean(false);
        VarIntCodec.write(out, 0);
        VarIntCodec.write(out, 63);
    }

    public static void writeVec3(ByteBuf out, double x, double y, double z) {
        out.writeDouble(x);
        out.writeDouble(y);
        out.writeDouble(z);
    }

    public static void writeZeroLpVec3(ByteBuf out) {
        out.writeByte(0);
    }

    public static void writeEmptyItemStack(ByteBuf out) {
        VarIntCodec.write(out, 0);
    }

    public static byte packDegrees(float degrees) {
        return (byte) Math.floor(degrees * 256.0f / 360.0f);
    }
}
