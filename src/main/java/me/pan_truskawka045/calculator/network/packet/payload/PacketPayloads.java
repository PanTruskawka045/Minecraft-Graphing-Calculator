package me.pan_truskawka045.calculator.network.packet.payload;

import io.netty.buffer.ByteBuf;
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

    public static void writeVec3(ByteBuf out, double x, double y, double z) {
        out.writeDouble(x);
        out.writeDouble(y);
        out.writeDouble(z);
    }

    public static void writeLpVec3(ByteBuf out, double x, double y, double z) {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
            throw new IllegalArgumentException("Velocity must be finite");
        }
        double maximum = Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z)));
        if (maximum < 1.0 / 32766.0) {
            out.writeByte(0);
            return;
        }
        if (maximum > 17179869183.0) {
            throw new IllegalArgumentException("Velocity is out of range");
        }
        long scale = (long) Math.ceil(maximum);
        long packed = scale & 3;
        if (scale > 3) {
            packed |= 4;
        }
        packed |= Math.round((x / scale + 1.0) * 16383.0) << 3;
        packed |= Math.round((y / scale + 1.0) * 16383.0) << 18;
        packed |= Math.round((z / scale + 1.0) * 16383.0) << 33;
        // LpVec3 uses mixed byte order: https://minecraft.wiki/w/Java_Edition_protocol/Data_types#LpVec3
        out.writeShortLE((int) packed);
        out.writeInt((int) (packed >>> 16));
        if (scale > 3) {
            VarIntCodec.write(out, (int) (scale >>> 2));
        }
    }

    public static void writeEmptyItemStack(ByteBuf out) {
        VarIntCodec.write(out, 0);
    }

    public static byte packDegrees(float degrees) {
        return (byte) Math.floor(degrees * 256.0f / 360.0f);
    }
}
