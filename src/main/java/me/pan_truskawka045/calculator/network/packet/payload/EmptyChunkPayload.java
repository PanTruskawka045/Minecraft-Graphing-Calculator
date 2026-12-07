package me.pan_truskawka045.calculator.network.packet.payload;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import me.pan_truskawka045.calculator.network.codec.PacketCodec;
import me.pan_truskawka045.calculator.network.codec.VarIntCodec;
import me.pan_truskawka045.calculator.network.packet.Packet;

import java.util.BitSet;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public record EmptyChunkPayload(int sectionCount, Map<Integer, long[]> heightmaps,
                                int blockStateId, int biomeId, BitSet emptyBlockLightSections) implements Packet {
    public EmptyChunkPayload {
        Map<Integer, long[]> copy = new LinkedHashMap<>();
        heightmaps.forEach((type, heights) -> copy.put(type, heights.clone()));
        heightmaps = Collections.unmodifiableMap(copy);
        emptyBlockLightSections = (BitSet) emptyBlockLightSections.clone();
    }

    @Override
    public void serialize(ByteBuf out) {
        writeChunkData(out);
        writeLightData(out);
    }

    private void writeChunkData(ByteBuf out) {
        writeEmptyHeightmaps(out);

        ByteBuf emptySection = Unpooled.buffer();
        try {
            writeEmptySection(emptySection);
            int sectionBytes = emptySection.readableBytes();

            VarIntCodec.write(out, sectionCount * sectionBytes);
            for (int i = 0; i < sectionCount; i++) {
                out.writeBytes(emptySection, emptySection.readerIndex(), sectionBytes);
            }
        } finally {
            emptySection.release();
        }

        VarIntCodec.write(out, 0);
    }

    private void writeLightData(ByteBuf out) {
        BitSet empty = new BitSet();

        PacketCodec.writeBitSet(out, empty);
        PacketCodec.writeBitSet(out, empty);
        PacketCodec.writeBitSet(out, empty);
        PacketCodec.writeBitSet(out, emptyBlockLightSections);

        VarIntCodec.write(out, 0);
        VarIntCodec.write(out, 0);
    }

    private void writeEmptyHeightmaps(ByteBuf out) {
        VarIntCodec.write(out, heightmaps.size());
        heightmaps.forEach((type, heights) -> {
            VarIntCodec.write(out, type);
            PacketCodec.writeLongArray(out, heights);
        });
    }

    private void writeEmptySection(ByteBuf out) {
        out.writeShort(0);
        writeSingleValuePalettedContainer(out, blockStateId);
        writeSingleValuePalettedContainer(out, biomeId);
    }

    private static void writeSingleValuePalettedContainer(ByteBuf out, int globalPaletteId) {
        out.writeByte(0);
        VarIntCodec.write(out, globalPaletteId);
    }
}
