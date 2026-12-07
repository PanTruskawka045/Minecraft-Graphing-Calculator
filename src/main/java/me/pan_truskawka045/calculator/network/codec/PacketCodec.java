package me.pan_truskawka045.calculator.network.codec;

import io.netty.buffer.ByteBuf;
import me.pan_truskawka045.calculator.network.connection.LoginProfile;
import me.pan_truskawka045.calculator.network.registry.KnownPack;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.BitSet;
import java.util.UUID;
import java.util.List;

public final class PacketCodec {
    private static final int MAX_STRING_BYTES = 32767 * 4;

    private PacketCodec() {
    }

    public static String readString(ByteBuf in, int maxChars) {
        int length = VarIntCodec.read(in);
        if (length < 0 || length > MAX_STRING_BYTES || length > maxChars * 4) {
            throw new IllegalArgumentException("String byte length out of range: " + length);
        }
        String value = in.readCharSequence(length, StandardCharsets.UTF_8).toString();
        if (value.length() > maxChars) {
            throw new IllegalArgumentException("String char length out of range: " + value.length());
        }
        return value;
    }

    public static KnownPack readKnownPack(ByteBuf in) {
        return new KnownPack(readString(in, 32767), readString(in, 32767), readString(in, 32767));
    }

    public static void writeString(ByteBuf out, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        VarIntCodec.write(out, bytes.length);
        out.writeBytes(bytes);
    }

    public static void writeIdentifier(ByteBuf out, String identifier) {
        writeString(out, identifier);
    }

    public static void writeResourceKey(ByteBuf out, String identifier) {
        writeIdentifier(out, identifier);
    }

    public static void writeKnownPack(ByteBuf out, KnownPack knownPack) {
        writeString(out, knownPack.namespace());
        writeString(out, knownPack.id());
        writeString(out, knownPack.version());
    }

    public static UUID readUuid(ByteBuf in) {
        return new UUID(in.readLong(), in.readLong());
    }

    public static void writeUuid(ByteBuf out, UUID uuid) {
        out.writeLong(uuid.getMostSignificantBits());
        out.writeLong(uuid.getLeastSignificantBits());
    }

    public static Instant readInstant(ByteBuf in) {
        return Instant.ofEpochMilli(in.readLong());
    }

    public static void writeInstant(ByteBuf out, Instant instant) {
        out.writeLong(instant.toEpochMilli());
    }

    public static void writeGameProfile(ByteBuf out, LoginProfile profile) {
        writeUuid(out, profile.uuid());
        writeString(out, profile.name());
        writeProfileProperties(out, profile.properties());
    }

    public static void writeProfileProperties(ByteBuf out, List<LoginProfile.Property> properties) {
        VarIntCodec.write(out, properties.size());
        for (LoginProfile.Property property : properties) {
            writeString(out, property.name());
            writeString(out, property.value());
            out.writeBoolean(property.signature() != null);
            if (property.signature() != null) {
                writeString(out, property.signature());
            }
        }
    }

    public static void writeLiteralComponent(ByteBuf out, String text) {
        writeNbtStringTag(out, text);
    }

    public static void writeColoredLiteralComponent(ByteBuf out, String text, int rgb) {
        NbtCodec.writeRootCompound(out, NbtCodec.compound(java.util.Map.of(
                "text", NbtCodec.string(text),
                "color", NbtCodec.string("#%06x".formatted(rgb & 0xFFFFFF))
        )));
    }

    static void writeNbtStringTag(ByteBuf out, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > 65535) {
            throw new IllegalArgumentException("NBT string is too long");
        }
        out.writeByte(8);
        out.writeShort(bytes.length);
        out.writeBytes(bytes);
    }

    public static void writeBlockPos(ByteBuf out, int x, int y, int z) {
        long packed = ((x & 67108863L) << 38) | (y & 4095L) | ((z & 67108863L) << 12);
        out.writeLong(packed);
    }

    public static void writeLongArray(ByteBuf out, long[] values) {
        VarIntCodec.write(out, values.length);
        for (long value : values) {
            out.writeLong(value);
        }
    }

    public static void writeBitSet(ByteBuf out, BitSet bitSet) {
        writeLongArray(out, bitSet.toLongArray());
    }

    public static BitSet readFixedBitSet(ByteBuf in, int size) {
        byte[] bytes = new byte[(size + 7) / 8];
        in.readBytes(bytes);
        BitSet bitSet = BitSet.valueOf(bytes);
        if (bitSet.length() > size) {
            throw new IllegalArgumentException("Fixed bit set has bits outside size " + size);
        }
        return bitSet;
    }

    public static void writeFixedBitSet(ByteBuf out, BitSet bitSet, int size) {
        if (bitSet.length() > size) {
            throw new IllegalArgumentException("Fixed bit set has bits outside size " + size);
        }
        byte[] source = bitSet.toByteArray();
        byte[] bytes = new byte[(size + 7) / 8];
        System.arraycopy(source, 0, bytes, 0, Math.min(source.length, bytes.length));
        out.writeBytes(bytes);
    }
}
