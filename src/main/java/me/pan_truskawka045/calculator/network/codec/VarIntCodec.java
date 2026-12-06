package me.pan_truskawka045.calculator.network.codec;

import io.netty.buffer.ByteBuf;

public final class VarIntCodec {
    public static final int MAX_BYTES = 5;
    public static final int MAX_LONG_BYTES = 10;

    private VarIntCodec() {
    }

    public static int read(ByteBuf in) {
        int result = 0;
        int shift = 0;
        for (int i = 0; i < MAX_BYTES; i++) {
            if (!in.isReadable()) {
                throw new IllegalArgumentException("Incomplete VarInt");
            }
            byte current = in.readByte();
            result |= (current & 0x7F) << shift;
            if ((current & 0x80) == 0) {
                return result;
            }
            shift += 7;
        }
        throw new IllegalArgumentException("VarInt is too large");
    }

    public static void write(ByteBuf out, int value) {
        int current = value;
        do {
            byte temp = (byte) (current & 0x7F);
            current >>>= 7;
            if (current != 0) {
                temp |= (byte) 0x80;
            }
            out.writeByte(temp);
        } while (current != 0);
    }

    public static void writeLong(ByteBuf out, long value) {
        long current = value;
        do {
            byte temp = (byte) (current & 0x7F);
            current >>>= 7;
            if (current != 0) {
                temp |= (byte) 0x80;
            }
            out.writeByte(temp);
        } while (current != 0);
    }

    public static int size(int value) {
        for (int i = 1; i < MAX_BYTES; i++) {
            if ((value & -1 << (i * 7)) == 0) {
                return i;
            }
        }
        return MAX_BYTES;
    }
}
