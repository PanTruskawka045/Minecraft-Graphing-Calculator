package me.pan_truskawka045.calculator.network.codec;

import io.netty.buffer.ByteBuf;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class NbtCodec {
    private static final int TAG_END = 0;
    private static final int TAG_BYTE = 1;
    private static final int TAG_DOUBLE = 6;
    private static final int TAG_INT = 3;
    private static final int TAG_FLOAT = 5;
    private static final int TAG_STRING = 8;
    private static final int TAG_LIST = 9;
    private static final int TAG_COMPOUND = 10;
    private static final int MAX_NESTING_DEPTH = 32;
    private static final int MAX_LIST_ELEMENTS = 16_384;
    private static final int MAX_COMPOUND_ENTRIES = 4_096;

    private NbtCodec() {
    }

    public static void writeRootCompound(ByteBuf out, Compound compound) {
        out.writeByte(TAG_COMPOUND);
        writeCompoundPayload(out, compound);
    }

    public static Compound readOptionalRootCompound(ByteBuf in) {
        int type = in.readUnsignedByte();
        if (type == TAG_END) {
            return new Compound(Map.of());
        }
        if (type != TAG_COMPOUND) {
            throw new IllegalArgumentException("Expected root compound tag, got " + type);
        }
        return readCompoundPayload(in, 0);
    }

    public static Compound compound(Map<String, Tag> values) {
        return new Compound(values);
    }

    public static Tag string(String value) {
        return new StringTag(value);
    }

    public static Tag byteValue(boolean value) {
        return new ByteTag((byte) (value ? 1 : 0));
    }

    public static Tag intValue(int value) {
        return new IntTag(value);
    }

    public static Tag floatValue(float value) {
        return new FloatTag(value);
    }

    public static Tag doubleValue(double value) {
        return new DoubleTag(value);
    }

    public static Tag listOfCompounds(List<Compound> values) {
        return new ListTag(TAG_COMPOUND, List.copyOf(values));
    }

    public static String stringValue(Compound compound, String key) {
        Tag tag = compound.values().get(key);
        return tag instanceof StringTag stringTag ? stringTag.value() : null;
    }

    public static Integer intLikeValue(Compound compound, String key) {
        Tag tag = compound.values().get(key);
        if (tag == null) {
            return null;
        }
        return switch (tag) {
            case ByteTag byteTag -> (int) byteTag.value();
            case IntTag intTag -> intTag.value();
            case FloatTag floatTag -> Math.round(floatTag.value());
            case StringTag stringTag -> parseInt(stringTag.value());
            default -> null;
        };
    }

    private static Integer parseInt(String value) {
        try {
            return Math.round(Float.parseFloat(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void writeNamedTag(ByteBuf out, String name, Tag tag) {
        out.writeByte(tag.type());
        writeUtf(out, name);
        tag.writePayload(out);
    }

    private static void writeCompoundPayload(ByteBuf out, Compound compound) {
        for (Map.Entry<String, Tag> entry : compound.values().entrySet()) {
            writeNamedTag(out, entry.getKey(), entry.getValue());
        }
        out.writeByte(TAG_END);
    }

    private static Compound readCompoundPayload(ByteBuf in, int depth) {
        ensureDepth(depth);
        Map<String, Tag> values = new LinkedHashMap<>();
        while (true) {
            int type = in.readUnsignedByte();
            if (type == TAG_END) {
                return new Compound(values);
            }
            if (values.size() >= MAX_COMPOUND_ENTRIES) {
                throw new IllegalArgumentException("NBT compound has too many entries");
            }
            String name = readUtf(in);
            values.put(name, readPayload(in, type, depth + 1));
        }
    }

    private static Tag readPayload(ByteBuf in, int type, int depth) {
        ensureDepth(depth);
        return switch (type) {
            case TAG_BYTE -> new ByteTag(in.readByte());
            case TAG_INT -> new IntTag(in.readInt());
            case TAG_FLOAT -> new FloatTag(in.readFloat());
            case TAG_DOUBLE -> new DoubleTag(in.readDouble());
            case TAG_STRING -> new StringTag(readUtf(in));
            case TAG_LIST -> readListPayload(in, depth);
            case TAG_COMPOUND -> readCompoundPayload(in, depth);
            default -> throw new IllegalArgumentException("Unsupported NBT tag type " + type);
        };
    }

    private static ListTag readListPayload(ByteBuf in, int depth) {
        ensureDepth(depth);
        int elementType = in.readUnsignedByte();
        int length = in.readInt();
        if (length < 0) {
            throw new IllegalArgumentException("Negative NBT list length " + length);
        }
        if (length > MAX_LIST_ELEMENTS) {
            throw new IllegalArgumentException("NBT list length exceeds limit: " + length);
        }
        java.util.ArrayList<Tag> values = new java.util.ArrayList<>(length);
        for (int i = 0; i < length; i++) {
            values.add(readPayload(in, elementType, depth + 1));
        }
        return new ListTag(elementType, values);
    }

    private static void ensureDepth(int depth) {
        if (depth > MAX_NESTING_DEPTH) {
            throw new IllegalArgumentException("NBT nesting depth exceeds limit: " + depth);
        }
    }

    private static void writeUtf(ByteBuf out, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > 65535) {
            throw new IllegalArgumentException("NBT string too long");
        }
        out.writeShort(bytes.length);
        out.writeBytes(bytes);
    }

    private static String readUtf(ByteBuf in) {
        int length = in.readUnsignedShort();
        return in.readCharSequence(length, StandardCharsets.UTF_8).toString();
    }

    public sealed interface Tag permits Compound, StringTag, ByteTag, IntTag, FloatTag, DoubleTag, ListTag {
        int type();

        void writePayload(ByteBuf out);
    }

    public record Compound(Map<String, Tag> values) implements Tag {
        @Override
        public int type() {
            return TAG_COMPOUND;
        }

        @Override
        public void writePayload(ByteBuf out) {
            writeCompoundPayload(out, this);
        }
    }

    private record StringTag(String value) implements Tag {
        @Override
        public int type() {
            return TAG_STRING;
        }

        @Override
        public void writePayload(ByteBuf out) {
            writeUtf(out, value);
        }
    }

    private record ByteTag(byte value) implements Tag {
        @Override
        public int type() {
            return TAG_BYTE;
        }

        @Override
        public void writePayload(ByteBuf out) {
            out.writeByte(value);
        }
    }

    private record IntTag(int value) implements Tag {
        @Override
        public int type() {
            return TAG_INT;
        }

        @Override
        public void writePayload(ByteBuf out) {
            out.writeInt(value);
        }
    }

    private record FloatTag(float value) implements Tag {
        @Override
        public int type() {
            return TAG_FLOAT;
        }

        @Override
        public void writePayload(ByteBuf out) {
            out.writeFloat(value);
        }
    }

    private record DoubleTag(double value) implements Tag {
        @Override
        public int type() {
            return TAG_DOUBLE;
        }

        @Override
        public void writePayload(ByteBuf out) {
            out.writeDouble(value);
        }
    }

    private record ListTag(int elementType, List<? extends Tag> values) implements Tag {
        @Override
        public int type() {
            return TAG_LIST;
        }

        @Override
        public void writePayload(ByteBuf out) {
            out.writeByte(elementType);
            out.writeInt(values.size());
            for (Tag value : values) {
                value.writePayload(out);
            }
        }
    }
}
