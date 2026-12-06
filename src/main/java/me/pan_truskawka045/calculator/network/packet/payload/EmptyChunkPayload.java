package me.pan_truskawka045.calculator.network.packet.payload;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import me.pan_truskawka045.calculator.network.registry.BlockStateIds;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;

import java.util.BitSet;

public class EmptyChunkPayload {
    private static final int OVERWORLD_SECTION_COUNT = 24;
    private static final int OVERWORLD_LIGHT_SECTION_COUNT = OVERWORLD_SECTION_COUNT + 2;
    private static final int EMPTY_HEIGHTMAP_LONGS = 37;
    private static final int HEIGHTMAP_TYPE_MOTION_BLOCKING = 4;
    private static final int THE_VOID_BIOME_ID = 57;

    private EmptyChunkPayload() {
    }

    public static void writeChunkData(ByteBuf out) {
        writeEmptyHeightmaps(out);

        ByteBuf emptySection = Unpooled.buffer();
        try {
            writeEmptySection(emptySection);
            int sectionBytes = emptySection.readableBytes();

            VarIntCodec.write(out, OVERWORLD_SECTION_COUNT * sectionBytes);
            for (int i = 0; i < OVERWORLD_SECTION_COUNT; i++) {
                out.writeBytes(emptySection, emptySection.readerIndex(), sectionBytes);
            }
        } finally {
            emptySection.release();
        }

        VarIntCodec.write(out, 0);
    }

    public static void writeLightData(ByteBuf out) {
        BitSet empty = new BitSet();
        BitSet emptyBlockLightSections = new BitSet();
        emptyBlockLightSections.set(0, OVERWORLD_LIGHT_SECTION_COUNT);

        PacketCodec.writeBitSet(out, empty);
        PacketCodec.writeBitSet(out, empty);
        PacketCodec.writeBitSet(out, empty);
        PacketCodec.writeBitSet(out, emptyBlockLightSections);

        VarIntCodec.write(out, 0);
        VarIntCodec.write(out, 0);
    }

    private static void writeEmptyHeightmaps(ByteBuf out) {
        VarIntCodec.write(out, 1);
        writeEmptyHeightmap(out, HEIGHTMAP_TYPE_MOTION_BLOCKING);
    }

    private static void writeEmptyHeightmap(ByteBuf out, int heightmapTypeId) {
        VarIntCodec.write(out, heightmapTypeId);
        PacketCodec.writeLongArray(out, new long[EMPTY_HEIGHTMAP_LONGS]);
    }

    private static void writeEmptySection(ByteBuf out) {
        out.writeShort(0);
        writeSingleValuePalettedContainer(out, BlockStateIds.AIR);
        writeSingleValuePalettedContainer(out, THE_VOID_BIOME_ID);
    }

    private static void writeSingleValuePalettedContainer(ByteBuf out, int globalPaletteId) {
        out.writeByte(0);
        VarIntCodec.write(out, globalPaletteId);
    }
}
